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

    /** Registro de mensajes (java.util.logging) de esta clase. */
    private static final Logger LOGGER = Logger.getLogger(AdminController.class.getName());

    private final AuthService authService;
    private final CatalogoService catalogoService;
    private final ComandaService comandaService;

    private boolean sesionAdminActiva;

    /** Crea el controlador con los servicios reales. */
    public AdminController() {
        this(new AuthService(), new CatalogoService(), new ComandaService());
    }

    /**
     * Crea el controlador recibiendo sus servicios (inyección de dependencias).
     *
     * @param authService     servicio de login
     * @param catalogoService servicio de ingredientes y platos
     * @param comandaService  servicio de comandas
     */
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

    /** @return {@code true} si hay un administrador con la sesión iniciada */
    public boolean isSesionAdminActiva() {
        return sesionAdminActiva;
    }

    /** @return {@code true} si el login está bloqueado por demasiados intentos fallidos (CL-13) */
    public boolean estaBloqueado() {
        return authService.estaBloqueado();
    }

    /** @return segundos que faltan para poder volver a intentar el login */
    public long getSegundosBloqueoRestantes() {
        return authService.getSegundosBloqueoRestantes();
    }

    /**
     * Valida que la sesión administrativa esté activa antes de permitir operaciones protegidas (RN-07).
     */
    private void validarAccesoProtegido() {
        if (!sesionAdminActiva) {
            throw new SecurityException("Acceso denegado: debes iniciar sesión en el panel de administración.");
        }
    }

    // ==========================================
    // Gestión de Ingredientes y Stock (CU-07, CU-09)
    // ==========================================

    /**
     * Lista todos los ingredientes para la tabla de inventario. Requiere sesión iniciada.
     *
     * @return ingredientes activos e inactivos
     * @throws SecurityException si no hay sesión de administrador
     */
    public List<Ingrediente> listarTodosIngredientes() {
        validarAccesoProtegido();
        return catalogoService.obtenerTodosIngredientes();
    }

    /**
     * Crea un ingrediente nuevo. Requiere sesión iniciada.
     *
     * @param ing ingrediente nuevo
     * @return {@code true} si se guardó
     * @throws SecurityException si no hay sesión de administrador
     * @throws IllegalArgumentException si los datos no son válidos
     */
    public boolean guardarIngrediente(Ingrediente ing) {
        validarAccesoProtegido();
        return catalogoService.guardarIngrediente(ing);
    }

    /**
     * Guarda los cambios de un ingrediente existente (botón "Editar" del inventario). Requiere sesión iniciada.
     *
     * @param ing ingrediente con su id y los datos nuevos
     * @return {@code true} si se actualizó
     * @throws SecurityException si no hay sesión de administrador
     * @throws IllegalArgumentException si los datos no son válidos
     */
    public boolean actualizarIngrediente(Ingrediente ing) {
        validarAccesoProtegido();
        return catalogoService.actualizarIngrediente(ing);
    }

    /**
     * Cambia el stock de un ingrediente (botón "Stock"). Requiere sesión iniciada.
     *
     * @param idIngrediente identificador
     * @param nuevoStockG   stock nuevo en gramos (mayor o igual que 0)
     * @return {@code true} si se actualizó
     * @throws SecurityException si no hay sesión de administrador
     */
    public boolean actualizarStock(int idIngrediente, int nuevoStockG) {
        validarAccesoProtegido();
        return catalogoService.actualizarStock(idIngrediente, nuevoStockG);
    }

    /**
     * Borra el ingrediente o, si tiene historial, lo desactiva. Requiere sesión iniciada.
     *
     * @param idIngrediente identificador
     * @return {@code true} si se borró o desactivó
     * @throws SecurityException si no hay sesión de administrador
     */
    public boolean eliminarODesactivarIngrediente(int idIngrediente) {
        validarAccesoProtegido();
        return catalogoService.eliminarODesactivarIngrediente(idIngrediente);
    }

    /**
     * @return todos los alérgenos registrados
     * @throws SecurityException si no hay sesión de administrador
     */
    public List<Alergeno> listarTodosAlergenos() {
        validarAccesoProtegido();
        return catalogoService.obtenerTodosAlergenos();
    }

    // ==========================================
    // Gestión de Platos Fijos (CU-08)
    // ==========================================

    /**
     * Lista todos los platos fijos para la tabla del admin. Requiere sesión iniciada.
     *
     * @return platos fijos con su receta
     * @throws SecurityException si no hay sesión de administrador
     */
    public List<PlatoFijo> listarTodosPlatosFijos() {
        validarAccesoProtegido();
        return catalogoService.obtenerTodosPlatosFijos();
    }

    /**
     * Crea un plato fijo nuevo con su receta. Requiere sesión iniciada.
     *
     * @param plato plato nuevo
     * @return {@code true} si se guardó
     * @throws SecurityException si no hay sesión de administrador
     */
    public boolean guardarPlatoFijo(PlatoFijo plato) {
        validarAccesoProtegido();
        return catalogoService.guardarPlatoFijo(plato);
    }

    /**
     * Guarda los cambios de un plato fijo y su receta. Requiere sesión iniciada.
     *
     * @param plato plato con su id y los datos nuevos
     * @return {@code true} si se actualizó
     * @throws SecurityException si no hay sesión de administrador
     */
    public boolean actualizarPlatoFijo(PlatoFijo plato) {
        validarAccesoProtegido();
        return catalogoService.actualizarPlatoFijo(plato);
    }

    /**
     * Activa o desactiva manualmente un plato en la carta. Requiere sesión iniciada.
     *
     * @param idPlatoFijo identificador
     * @param disponible  nuevo valor del interruptor
     * @return {@code true} si se actualizó
     * @throws SecurityException si no hay sesión de administrador
     */
    public boolean cambiarDisponibilidadPlato(int idPlatoFijo, boolean disponible) {
        validarAccesoProtegido();
        return catalogoService.cambiarDisponibilidadPlato(idPlatoFijo, disponible);
    }

    /**
     * Borra el plato o, si ya se ha pedido, lo oculta de la carta. Requiere sesión iniciada.
     *
     * @param idPlatoFijo identificador
     * @return {@code true} si se borró u ocultó
     * @throws SecurityException si no hay sesión de administrador
     */
    public boolean eliminarODesactivarPlatoFijo(int idPlatoFijo) {
        validarAccesoProtegido();
        return catalogoService.eliminarODesactivarPlatoFijo(idPlatoFijo);
    }

    // ==========================================
    // Supervisión de Comandas
    // ==========================================

    /**
     * Lista las comandas para el tablero de cocina. Requiere sesión iniciada.
     *
     * @return comandas no archivadas
     * @throws SecurityException si no hay sesión de administrador
     */
    public List<Comanda> listarComandas() {
        validarAccesoProtegido();
        return comandaService.obtenerHistorialComandas();
    }

    /**
     * Mueve una comanda de columna en el tablero de cocina. Requiere sesión iniciada.
     *
     * @param idComanda   identificador
     * @param nuevoEstado EN_PREPARACION o SERVIDO
     * @return {@code true} si se actualizó
     * @throws SecurityException si no hay sesión de administrador
     */
    public boolean actualizarEstadoComanda(int idComanda, String nuevoEstado) {
        validarAccesoProtegido();
        return comandaService.actualizarEstadoComanda(idComanda, nuevoEstado);
    }

    // ==========================================
    // Resumen Diario y Caja (P11)
    // ==========================================

    /**
     * @return resumen de ventas de hoy para la pantalla P11
     * @throws SecurityException si no hay sesión de administrador
     */
    public Map<String, Object> obtenerResumenDiario() {
        validarAccesoProtegido();
        return comandaService.obtenerResumenDiario();
    }

    /**
     * @return comandas de hoy para la tabla del resumen diario
     * @throws SecurityException si no hay sesión de administrador
     */
    public List<Comanda> listarComandasDeHoy() {
        validarAccesoProtegido();
        return comandaService.obtenerComandasDeHoy();
    }
}
