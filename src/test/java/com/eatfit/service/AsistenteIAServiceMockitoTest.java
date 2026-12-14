package com.eatfit.service;

import com.eatfit.dao.IngredienteDAO;
import com.eatfit.dao.PlatoFijoDAO;
import com.eatfit.model.PlatoFijo;
import com.eatfit.support.DatosPrueba;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.net.http.HttpTimeoutException;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * Pruebas con Mockito del asistente nutricional con IA.
 * <p>
 * <b>Por qué se usan mocks aquí:</b> el servicio depende de una API externa
 * (Google Gemini), a la que se llama por internet con una clave privada, y de dos DAO que leen
 * MySQL. Llamar a la API real haría las pruebas lentas, de pago y no
 * repetibles, así que se simulan el {@link HttpClient} y los DAO para
 * controlar exactamente qué devuelven: una respuesta correcta, un error HTTP,
 * un timeout o un JSON inesperado.
 * <p>
 * La clave de API usada es ficticia (está en {@code src/test/resources/config.properties}).
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("Mockito · Asistente IA con la API de Gemini simulada")
class AsistenteIAServiceMockitoTest {

    @Mock
    private HttpClient httpClient;
    @Mock
    private HttpResponse<String> respuesta;
    @Mock
    private IngredienteDAO ingredienteDAO;
    @Mock
    private PlatoFijoDAO platoFijoDAO;

    private AsistenteIAService servicio;

    /** JSON con la misma forma que devuelve Gemini cuando todo va bien. */
    private static final String JSON_OK =
            "{\"candidates\":[{\"content\":{\"parts\":[{\"text\":\"  Te recomiendo el Bol Pollo Quinoa.  \"}]}}]}";

    @BeforeEach
    void preparar() {
        servicio = new AsistenteIAService(ingredienteDAO, platoFijoDAO, httpClient);
    }

    /** Hace que los DAO devuelvan un catálogo con un plato y un ingrediente. Las listas deben ser mutables, porque el servicio filtra con removeIf. */
    private void catalogoConUnPlato() {
        PlatoFijo plato = DatosPrueba.platoPolloQuinoa(DatosPrueba.pollo(), DatosPrueba.quinoa());
        when(platoFijoDAO.findAllDisponibles()).thenReturn(new ArrayList<>(List.of(plato)));
        when(ingredienteDAO.findAllActivos()).thenReturn(new ArrayList<>(List.of(DatosPrueba.pollo())));
    }

    @Test
    @DisplayName("MK01 Respuesta 200 de Gemini: devuelve el texto de la IA sin espacios sobrantes")
    @SuppressWarnings("unchecked")
    void respuestaCorrecta() throws Exception {
        catalogoConUnPlato();
        when(respuesta.statusCode()).thenReturn(200);
        when(respuesta.body()).thenReturn(JSON_OK);
        when(httpClient.send(any(HttpRequest.class), any(HttpResponse.BodyHandler.class))).thenReturn(respuesta);

        String texto = servicio.consultarAsistente("¿Qué plato tiene más proteína?");

        assertEquals("Te recomiendo el Bol Pollo Quinoa.", texto);
        verify(httpClient, times(1)).send(any(HttpRequest.class), any(HttpResponse.BodyHandler.class));
        verify(platoFijoDAO).findAllDisponibles(); // el prompt se construye con la carta real
    }

    @Test
    @DisplayName("MK02 La API responde con error HTTP 500: se activa el modo degradado, sin excepción")
    @SuppressWarnings("unchecked")
    void errorHttp() throws Exception {
        catalogoConUnPlato();
        when(respuesta.statusCode()).thenReturn(500);
        when(httpClient.send(any(HttpRequest.class), any(HttpResponse.BodyHandler.class))).thenReturn(respuesta);

        assertEquals(AsistenteIAService.MENSAJE_MODO_DEGRADADO, servicio.consultarAsistente("Hola"));
        // AUD-01: con error HTTP no se lee (ni se registra en el log) el cuerpo de la respuesta
        verify(respuesta, never()).body();
    }

    @Test
    @DisplayName("MK03 La API no contesta (timeout de red): modo degradado y la aplicación no se cae")
    @SuppressWarnings("unchecked")
    void timeout() throws Exception {
        catalogoConUnPlato();
        when(httpClient.send(any(HttpRequest.class), any(HttpResponse.BodyHandler.class)))
                .thenThrow(new HttpTimeoutException("request timed out"));

        String texto = assertDoesNotThrow(() -> servicio.consultarAsistente("Hola"));
        assertEquals(AsistenteIAService.MENSAJE_MODO_DEGRADADO, texto);
    }

    @Test
    @DisplayName("MK04 Gemini devuelve un JSON sin candidatos (resultado vacío): modo degradado")
    @SuppressWarnings("unchecked")
    void jsonVacio() throws Exception {
        catalogoConUnPlato();
        when(respuesta.statusCode()).thenReturn(200);
        when(respuesta.body()).thenReturn("{\"candidates\":[]}");
        when(httpClient.send(any(HttpRequest.class), any(HttpResponse.BodyHandler.class))).thenReturn(respuesta);

        assertEquals(AsistenteIAService.MENSAJE_MODO_DEGRADADO, servicio.consultarAsistente("Hola"));
    }

    @Test
    @DisplayName("MK05 Gemini devuelve un texto que no es JSON: modo degradado")
    @SuppressWarnings("unchecked")
    void jsonMalformado() throws Exception {
        catalogoConUnPlato();
        when(respuesta.statusCode()).thenReturn(200);
        when(respuesta.body()).thenReturn("<html>Servicio no disponible</html>");
        when(httpClient.send(any(HttpRequest.class), any(HttpResponse.BodyHandler.class))).thenReturn(respuesta);

        assertEquals(AsistenteIAService.MENSAJE_MODO_DEGRADADO, servicio.consultarAsistente("Hola"));
    }

    @Test
    @DisplayName("MK06 Pregunta vacía: no se llama ni a la API ni a la base de datos")
    void preguntaVacia() {
        String texto = servicio.consultarAsistente("   ");

        assertTrue(texto.startsWith("Por favor"));
        verifyNoInteractions(httpClient, platoFijoDAO, ingredienteDAO);
    }

    @Test
    @DisplayName("MK07 Carta vacía en la base de datos: se sigue consultando a la IA y se devuelve su respuesta")
    @SuppressWarnings("unchecked")
    void cartaVacia() throws Exception {
        when(platoFijoDAO.findAllDisponibles()).thenReturn(new ArrayList<>());
        when(ingredienteDAO.findAllActivos()).thenReturn(new ArrayList<>());
        when(respuesta.statusCode()).thenReturn(200);
        when(respuesta.body()).thenReturn(JSON_OK);
        when(httpClient.send(any(HttpRequest.class), any(HttpResponse.BodyHandler.class))).thenReturn(respuesta);

        assertEquals("Te recomiendo el Bol Pollo Quinoa.", servicio.consultarAsistente("¿Qué hay hoy?"));
    }

    @Test
    @DisplayName("MK08 La base de datos falla al leer la carta: modo degradado y no se llama a la API")
    void falloBaseDeDatos() {
        when(platoFijoDAO.findAllDisponibles()).thenThrow(new RuntimeException("Conexión MySQL perdida"));

        assertEquals(AsistenteIAService.MENSAJE_MODO_DEGRADADO, servicio.consultarAsistente("Hola"));
        verifyNoInteractions(httpClient);
    }

    @Test
    @DisplayName("MK09 Pregunta nula: mensaje de ayuda, sin llamar a la API")
    void preguntaNula() {
        assertTrue(servicio.consultarAsistente(null).startsWith("Por favor"));
        verifyNoInteractions(httpClient);
    }

    @Test
    @DisplayName("MK36 Seguridad: la clave de API viaja en la cabecera x-goog-api-key, nunca en la URL")
    @SuppressWarnings("unchecked")
    void claveEnCabeceraYNoEnUrl() throws Exception {
        catalogoConUnPlato();
        when(respuesta.statusCode()).thenReturn(200);
        when(respuesta.body()).thenReturn(JSON_OK);
        ArgumentCaptor<HttpRequest> peticion = ArgumentCaptor.forClass(HttpRequest.class);
        when(httpClient.send(peticion.capture(), any(HttpResponse.BodyHandler.class))).thenReturn(respuesta);

        servicio.consultarAsistente("¿Qué plato me recomiendas?");

        HttpRequest enviada = peticion.getValue();
        // La URL acaba en logs de proxies y servidores: no debe llevar la clave
        assertFalse(enviada.uri().toString().contains("key="), "La URL no debe contener la clave");
        assertFalse(enviada.uri().toString().contains("clave-ficticia-solo-para-pruebas"));
        // La clave (ficticia en pruebas) se envía en su cabecera
        assertEquals("clave-ficticia-solo-para-pruebas",
                enviada.headers().firstValue("x-goog-api-key").orElse(null));
    }
}
