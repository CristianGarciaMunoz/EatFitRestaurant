package com.eatfit.controller;

import com.eatfit.model.BolPersonalizado;
import com.eatfit.model.Comanda;
import com.eatfit.model.PlatoFijo;
import com.eatfit.service.AsistenteIAService;
import com.eatfit.service.CalculadoraNutricionalService;
import com.eatfit.service.CatalogoService;
import com.eatfit.service.ComandaService;
import com.eatfit.support.DatosPrueba;
import com.eatfit.support.FakeDAOs;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * Pruebas con Mockito del controlador del kiosco (flujo de pedido de una mesa).
 * <p>
 * <b>Por qué se usan mocks aquí:</b> el controlador delega el envío de la
 * comanda en {@link ComandaService}, que a su vez escribe en MySQL. Con un
 * mock se puede forzar que el envío salga bien, que la base de datos lo
 * rechace o que lance una excepción, y comprobar cómo reacciona el
 * controlador en cada caso. La IA y el catálogo también se simulan porque
 * estas pruebas no los usan.
 * <p>
 * <b>Cuándo NO se usan mocks:</b> los boles, platos y comandas son objetos
 * reales del modelo. En {@link #stockRealSinMock()} se usa un
 * {@code ComandaService} real, porque la comprobación de stock es lógica pura
 * y simularla no aportaría nada.
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("Mockito · Controlador del kiosco con el servicio de comandas simulado")
class KioscoControllerMockitoTest {

    @Mock
    private ComandaService comandaService;
    @Mock
    private CatalogoService catalogoService;
    @Mock
    private AsistenteIAService asistenteIAService;

    private KioscoController kiosco;

    @BeforeEach
    void preparar() {
        kiosco = new KioscoController(catalogoService, comandaService, asistenteIAService,
                new CalculadoraNutricionalService());
    }

    /** @return bol real con 200 g de pollo (precio 4,90 €) */
    private BolPersonalizado bol() {
        BolPersonalizado b = new BolPersonalizado();
        b.agregarIngrediente(DatosPrueba.pollo(), 200);
        return b;
    }

    @Test
    @DisplayName("MK10 Envío correcto: la comanda pasa a 'enviadas' y se abre una comanda nueva vacía")
    void envioCorrecto() {
        when(comandaService.procesarYEnviarComanda(any(Comanda.class))).thenReturn(true);
        kiosco.agregarBolAComanda(bol());
        Comanda enviada = kiosco.getComandaActual();

        assertTrue(kiosco.confirmarYEnviarPedido());

        verify(comandaService, times(1)).procesarYEnviarComanda(enviada);
        assertSame(enviada, kiosco.getUltimaComandaEnviada());
        assertEquals(0, kiosco.getCantidadTotalItems(), "La comanda nueva empieza vacía");
        assertEquals(4.90, kiosco.getTotalAcumuladoMesa(), 0.001);
    }

    @Test
    @DisplayName("MK11 La base de datos rechaza el pedido (rollback): la comanda se conserva para reintentar")
    void envioRechazado() {
        when(comandaService.procesarYEnviarComanda(any(Comanda.class))).thenReturn(false);
        kiosco.agregarBolAComanda(bol());

        assertFalse(kiosco.confirmarYEnviarPedido());

        assertEquals(1, kiosco.getCantidadTotalItems(), "El cliente no pierde lo que había pedido");
        assertTrue(kiosco.getComandasEnviadasMesa().isEmpty());
    }

    @Test
    @DisplayName("MK12 El servicio lanza una excepción (BD caída): se propaga y la comanda no se pierde")
    void envioConExcepcion() {
        when(comandaService.procesarYEnviarComanda(any(Comanda.class)))
                .thenThrow(new RuntimeException("Conexión MySQL perdida"));
        kiosco.agregarBolAComanda(bol());

        assertThrows(RuntimeException.class, () -> kiosco.confirmarYEnviarPedido());
        assertEquals(1, kiosco.getCantidadTotalItems());
        assertNull(kiosco.getUltimaComandaEnviada());
    }

    @Test
    @DisplayName("MK13 Comanda vacía: se rechaza sin llegar a llamar al servicio")
    void comandaVaciaNoLlamaAlServicio() {
        assertThrows(IllegalStateException.class, () -> kiosco.confirmarYEnviarPedido());
        verifyNoInteractions(comandaService);
    }

    @Test
    @DisplayName("MK14 Cancelar una comanda pendiente: queda CANCELADO y deja de sumar al total de la mesa")
    void cancelarComanda() {
        when(comandaService.procesarYEnviarComanda(any(Comanda.class))).thenReturn(true);
        kiosco.agregarBolAComanda(bol());
        kiosco.confirmarYEnviarPedido();
        Comanda enviada = kiosco.getUltimaComandaEnviada();
        enviada.setIdComanda(42); // id que asignaría la base de datos
        when(comandaService.cancelarComandaSiPendiente(42)).thenReturn(true);

        assertTrue(kiosco.cancelarComandaSiPendiente(42));

        assertEquals("CANCELADO", enviada.getEstado());
        assertEquals(0.0, kiosco.getTotalAcumuladoMesa(), 0.001);
        assertEquals(0, kiosco.getCantidadComandasActivasMesa());
    }

    @Test
    @DisplayName("MK15 Cocina ya empezó el pedido (no se puede cancelar): el estado no cambia")
    void cancelarNoPermitido() {
        when(comandaService.procesarYEnviarComanda(any(Comanda.class))).thenReturn(true);
        kiosco.agregarBolAComanda(bol());
        kiosco.confirmarYEnviarPedido();
        Comanda enviada = kiosco.getUltimaComandaEnviada();
        enviada.setIdComanda(43);
        when(comandaService.cancelarComandaSiPendiente(43)).thenReturn(false);

        assertFalse(kiosco.cancelarComandaSiPendiente(43));
        assertEquals("PENDIENTE", enviada.getEstado());
    }

    @Test
    @DisplayName("MK16 El estado de cocina se sincroniza desde la BD; si la BD no devuelve nada, se conserva")
    void sincronizarEstado() {
        when(comandaService.procesarYEnviarComanda(any(Comanda.class))).thenReturn(true);
        kiosco.agregarBolAComanda(bol());
        kiosco.confirmarYEnviarPedido();
        kiosco.agregarBolAComanda(bol());
        kiosco.confirmarYEnviarPedido();
        List<Comanda> enviadas = kiosco.getComandasEnviadasMesa();
        enviadas.get(0).setIdComanda(1);
        enviadas.get(1).setIdComanda(2);
        when(comandaService.obtenerComandaPorId(1)).thenReturn(new Comanda(1, 1, "LISTO", null));
        when(comandaService.obtenerComandaPorId(2)).thenReturn(null); // resultado vacío

        List<Comanda> actualizadas = kiosco.obtenerComandasMesaActualizadas();

        assertEquals("LISTO", actualizadas.get(0).getEstado());
        assertEquals("PENDIENTE", actualizadas.get(1).getEstado());
        assertThrows(UnsupportedOperationException.class, () -> actualizadas.clear(),
                "La vista recibe una lista de solo lectura");
    }

    @Test
    @DisplayName("MK17 Reiniciar la mesa archiva sus comandas en la BD y deja la sesión limpia")
    void reiniciarMesa() {
        when(comandaService.procesarYEnviarComanda(any(Comanda.class))).thenReturn(true);
        kiosco.setNumeroMesa(7);
        kiosco.agregarBolAComanda(bol());
        kiosco.confirmarYEnviarPedido();

        kiosco.reiniciarSesionMesa();

        verify(comandaService).ocultarComandasPorMesa(7);
        assertTrue(kiosco.getComandasEnviadasMesa().isEmpty());
        assertEquals(0.0, kiosco.getTotalGeneralMesa(), 0.001);
    }

    @Test
    @DisplayName("MK18 La pregunta al asistente se delega tal cual en el servicio de IA")
    void delegaEnIA() {
        when(asistenteIAService.consultarAsistente("¿Algo vegano?")).thenReturn("Prueba el bol de tofu.");
        assertEquals("Prueba el bol de tofu.", kiosco.consultarAsistenteIA("¿Algo vegano?"));
        verify(asistenteIAService).consultarAsistente("¿Algo vegano?");
    }

    /**
     * Interacción real entre componentes, SIN mock: la comprobación de stock
     * de {@link ComandaService} es lógica en memoria, así que se usa el
     * servicio real (con un DAO en memoria) en vez de simularlo.
     */
    @Test
    @DisplayName("MK19 Sin mock: un plato sin stock no se puede añadir y el mensaje dice qué falta")
    void stockRealSinMock() {
        ComandaService real = new ComandaService(new FakeDAOs.IngredienteDAOFalso(), new FakeDAOs.ComandaDAOFalso());
        KioscoController kioscoReal = new KioscoController(catalogoService, real, asistenteIAService,
                new CalculadoraNutricionalService());
        var pollo = DatosPrueba.pollo();
        PlatoFijo plato = DatosPrueba.platoPolloQuinoa(pollo, DatosPrueba.quinoa());
        pollo.setStockDisponibleG(0);

        IllegalStateException ex = assertThrows(IllegalStateException.class,
                () -> kioscoReal.agregarPlatoFijoAComanda(plato));
        assertTrue(ex.getMessage().contains("Pechuga de Pollo"));
        assertEquals(0, kioscoReal.getCantidadTotalItems());

        pollo.setStockDisponibleG(6000);
        kioscoReal.agregarPlatoFijoAComanda(plato);
        assertEquals(1, kioscoReal.getCantidadTotalItems());
    }
}
