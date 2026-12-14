package com.eatfit.controller;

import com.eatfit.service.AuthService;
import com.eatfit.service.CatalogoService;
import com.eatfit.service.ComandaService;
import com.eatfit.support.DatosPrueba;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.function.Executable;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * Pruebas con Mockito del controlador de administración.
 * <p>
 * Se añadieron tras el análisis de JaCoCo, que mostraba un 0 % de cobertura en
 * esta clase aunque protege todo el panel de gestión.
 * <p>
 * <b>Por qué se usan mocks aquí:</b> la regla clave es que <b>sin sesión
 * iniciada no se puede tocar nada</b>. La única forma fiable de comprobar que
 * no se ha llegado a modificar la base de datos es verificar que los
 * servicios simulados no han recibido ninguna llamada.
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("Mockito · Controlador de administración (control de acceso)")
class AdminControllerMockitoTest {

    @Mock
    private AuthService authService;
    @Mock
    private CatalogoService catalogoService;
    @Mock
    private ComandaService comandaService;

    private AdminController admin;

    @BeforeEach
    void preparar() {
        admin = new AdminController(authService, catalogoService, comandaService);
    }

    @Test
    @DisplayName("MK29 Sin iniciar sesión, TODAS las operaciones de gestión se bloquean y no tocan la BD")
    void sinSesionTodoBloqueado() {
        List<Executable> operaciones = List.of(
                () -> admin.listarTodosIngredientes(),
                () -> admin.guardarIngrediente(DatosPrueba.pollo()),
                () -> admin.actualizarIngrediente(DatosPrueba.pollo()),
                () -> admin.actualizarStock(1, 100),
                () -> admin.eliminarODesactivarIngrediente(1),
                () -> admin.listarTodosAlergenos(),
                () -> admin.listarTodosPlatosFijos(),
                () -> admin.guardarPlatoFijo(DatosPrueba.platoPolloQuinoa(DatosPrueba.pollo(), DatosPrueba.quinoa())),
                () -> admin.actualizarPlatoFijo(DatosPrueba.platoPolloQuinoa(DatosPrueba.pollo(), DatosPrueba.quinoa())),
                () -> admin.cambiarDisponibilidadPlato(1, false),
                () -> admin.eliminarODesactivarPlatoFijo(1),
                () -> admin.listarComandas(),
                () -> admin.actualizarEstadoComanda(1, "LISTO"),
                () -> admin.obtenerResumenDiario(),
                () -> admin.listarComandasDeHoy());

        for (Executable op : operaciones) {
            assertThrows(SecurityException.class, op);
        }
        verifyNoInteractions(catalogoService, comandaService);
    }

    @Test
    @DisplayName("MK30 Login correcto: se abre la sesión y la operación llega al servicio")
    void loginCorrecto() {
        when(authService.autenticar("admin", "Admin1234")).thenReturn(true);
        when(catalogoService.actualizarStock(3, 500)).thenReturn(true);

        assertTrue(admin.iniciarSesion("admin", "Admin1234"));
        assertTrue(admin.isSesionAdminActiva());
        assertTrue(admin.actualizarStock(3, 500));
        verify(catalogoService).actualizarStock(3, 500);
    }

    @Test
    @DisplayName("MK31 Login fallido: la sesión sigue cerrada y no se puede gestionar nada")
    void loginFallido() {
        when(authService.autenticar("admin", "mal")).thenReturn(false);

        assertFalse(admin.iniciarSesion("admin", "mal"));
        assertFalse(admin.isSesionAdminActiva());
        assertThrows(SecurityException.class, () -> admin.listarComandas());
        verifyNoInteractions(comandaService);
    }

    @Test
    @DisplayName("MK32 Cerrar sesión: a partir de ese momento se vuelve a bloquear todo")
    void cerrarSesion() {
        when(authService.autenticar("admin", "Admin1234")).thenReturn(true);
        when(comandaService.obtenerResumenDiario()).thenReturn(Map.of("total", 120.5));
        admin.iniciarSesion("admin", "Admin1234");
        assertEquals(120.5, admin.obtenerResumenDiario().get("total"));

        admin.cerrarSesion();

        assertFalse(admin.isSesionAdminActiva());
        assertThrows(SecurityException.class, () -> admin.obtenerResumenDiario());
        verify(comandaService, times(1)).obtenerResumenDiario();
    }

    @Test
    @DisplayName("MK33 Una sesión abierta se cierra si el siguiente login falla (otro usuario en el kiosco)")
    void loginFallidoCierraSesionPrevia() {
        when(authService.autenticar("admin", "Admin1234")).thenReturn(true);
        when(authService.autenticar("admin", "otra")).thenReturn(false);
        admin.iniciarSesion("admin", "Admin1234");

        admin.iniciarSesion("admin", "otra");

        assertFalse(admin.isSesionAdminActiva());
    }

    @Test
    @DisplayName("MK34 El bloqueo por intentos fallidos se consulta al servicio de autenticación")
    void bloqueoDelegado() {
        when(authService.estaBloqueado()).thenReturn(true);
        when(authService.getSegundosBloqueoRestantes()).thenReturn(42L);

        assertTrue(admin.estaBloqueado());
        assertEquals(42L, admin.getSegundosBloqueoRestantes());
    }

    @Test
    @DisplayName("MK35 Datos inválidos con sesión abierta: la excepción del servicio llega a la vista")
    void errorDeValidacionSePropaga() {
        when(authService.autenticar("admin", "Admin1234")).thenReturn(true);
        when(catalogoService.actualizarStock(3, -10))
                .thenThrow(new IllegalArgumentException("El stock no puede ser un valor negativo."));
        admin.iniciarSesion("admin", "Admin1234");

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> admin.actualizarStock(3, -10));
        assertTrue(ex.getMessage().contains("negativo"));
    }
}
