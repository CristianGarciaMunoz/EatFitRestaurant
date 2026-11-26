package com.eatfit.controller;

import com.eatfit.model.Alergeno;
import com.eatfit.model.Comanda;
import com.eatfit.model.Ingrediente;
import com.eatfit.model.PlatoFijo;
import com.eatfit.service.AuthService;
import com.eatfit.service.CatalogoService;
import com.eatfit.service.ComandaService;

import java.util.List;
import java.util.Map;
import java.util.logging.Logger;

/**
 * Controlador para la autenticación administrativa y el panel de administración (P08 / CU-06, CU-07, CU-08, CU-09).
 * Protege todas las operaciones de modificación de datos contra accesos no autenticados (RN-07)
 * y delega en los servicios especializados sin importar componentes gráficos (RNF-07).
 */
public class AdminController {

    private static final Logger LOGGER = Logger.getLogger(AdminController.class.getName());

    private final AuthService authService;
    private final CatalogoService catalogoService;
    private final ComandaService comandaService;

    private boolean sesionAdminActiva;

    public AdminController() {
        this(new AuthService(), new CatalogoService(), new ComandaService());
    }

    public AdminController(AuthService authService, CatalogoService catalogoService, ComandaService comandaService) {
        this.authService = (authService != null) ? authService : new AuthService();
        this.catalogoService = (catalogoService != null) ? catalogoService : new CatalogoService();
        this.comandaService = (comandaService != null) ? comandaService : new ComandaService();
        this.sesionAdminActiva = false;
    }

    // ==========================================
    // Control de Sesión y Autenticación (CU-06)
    // ==========================================

    /**
     * Inicia sesión con usuario y contraseña/PIN validando contra BCrypt (RNF-05) y bloqueo temporal (CL-13).
     *
     * @param usuario Nombre de usuario
     * @param password Contraseña o PIN en texto claro
     * @return {@code true} si la autenticación fue correcta
     * @throws IllegalStateException Si el acceso está bloqueado por intentos fallidos (CL-13)
     */
    public boolean iniciarSesion(String usuario, String password) {
        boolean exito = authService.autenticar(usuario, password);
        this.sesionAdminActiva = exito;
        return exito;
    }

    /**
     * Cierra la sesión administrativa actual.
     */
    public void cerrarSesion() {
        this.sesionAdminActiva = false;
        LOGGER.info("Sesión administrativa cerrada.");
    }

    public boolean isSesionAdminActiva() {
        return sesionAdminActiva;
    }

    public boolean estaBloqueado() {
        return authService.estaBloqueado();
    }

    public long getSegundosBloqueoRestantes() {
        return authService.getSegundosBloqueoRestantes();
    }

    /**
     * Valida que la sesión administrativa esté activa antes de permitir operaciones protegidas (RN-07).
     */
    private void validarAccesoProtegido() {
        if (!sesionAdminActiva) {
            throw new SecurityException("Acceso denegado: debes iniciar sesión en el panel de administración (RN-07).");
        }
    }

    // ==========================================
    // Gestión de Ingredientes y Stock (CU-07, CU-09)
    // ==========================================

    public List<Ingrediente> listarTodosIngredientes() {
        validarAccesoProtegido();
        return catalogoService.obtenerTodosIngredientes();
    }

    public boolean guardarIngrediente(Ingrediente ing) {
        validarAccesoProtegido();
        return catalogoService.guardarIngrediente(ing);
    }

    public boolean actualizarIngrediente(Ingrediente ing) {
        validarAccesoProtegido();
        return catalogoService.actualizarIngrediente(ing);
    }

    public boolean actualizarStock(int idIngrediente, int nuevoStockG) {
        validarAccesoProtegido();
        return catalogoService.actualizarStock(idIngrediente, nuevoStockG);
    }

    public boolean eliminarODesactivarIngrediente(int idIngrediente) {
        validarAccesoProtegido();
        return catalogoService.eliminarODesactivarIngrediente(idIngrediente);
    }

    public List<Alergeno> listarTodosAlergenos() {
        validarAccesoProtegido();
        return catalogoService.obtenerTodosAlergenos();
    }

    // ==========================================
    // Gestión de Platos Fijos (CU-08)
    // ==========================================

    public List<PlatoFijo> listarTodosPlatosFijos() {
        validarAccesoProtegido();
        return catalogoService.obtenerTodosPlatosFijos();
    }

    public boolean guardarPlatoFijo(PlatoFijo plato) {
        validarAccesoProtegido();
        return catalogoService.guardarPlatoFijo(plato);
    }

    public boolean actualizarPlatoFijo(PlatoFijo plato) {
        validarAccesoProtegido();
        return catalogoService.actualizarPlatoFijo(plato);
    }

    public boolean cambiarDisponibilidadPlato(int idPlatoFijo, boolean disponible) {
        validarAccesoProtegido();
        return catalogoService.cambiarDisponibilidadPlato(idPlatoFijo, disponible);
    }

    public boolean eliminarODesactivarPlatoFijo(int idPlatoFijo) {
        validarAccesoProtegido();
        return catalogoService.eliminarODesactivarPlatoFijo(idPlatoFijo);
    }

    // ==========================================
    // Supervisión de Comandas
    // ==========================================

    public List<Comanda> listarComandas() {
        validarAccesoProtegido();
        return comandaService.obtenerHistorialComandas();
    }

    public boolean actualizarEstadoComanda(int idComanda, String nuevoEstado) {
        validarAccesoProtegido();
        return comandaService.actualizarEstadoComanda(idComanda, nuevoEstado);
    }

    // ==========================================
    // Resumen Diario y Caja (P11)
    // ==========================================

    public Map<String, Object> obtenerResumenDiario() {
        validarAccesoProtegido();
        return comandaService.obtenerResumenDiario();
    }

    public List<Comanda> listarComandasDeHoy() {
        validarAccesoProtegido();
        return comandaService.obtenerComandasDeHoy();
    }
}
