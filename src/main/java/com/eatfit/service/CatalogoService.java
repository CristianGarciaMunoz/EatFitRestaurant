package com.eatfit.service;

import com.eatfit.dao.AlergenoDAO;
import com.eatfit.dao.AlergenoDAOImpl;
import com.eatfit.dao.IngredienteDAO;
import com.eatfit.dao.IngredienteDAOImpl;
import com.eatfit.dao.PlatoFijoDAO;
import com.eatfit.dao.PlatoFijoDAOImpl;
import com.eatfit.model.Alergeno;
import com.eatfit.model.Ingrediente;
import com.eatfit.model.PlatoFijo;

import java.util.List;

/**
 * Servicio encargado de la gestión del catálogo de alimentos (ingredientes, platos fijos y alérgenos),
 * validaciones de administración (CL-02, E-02 de CU-07) y control de operatividad del creador de boles (CL-08).
 */
public class CatalogoService {

    /** Máximo de ingredientes agotados a la vez antes de desactivar el creador de boles (CL-08). */
    public static final int MAX_INGREDIENTES_AGOTADOS_PERMITIDOS = 10;

    private final IngredienteDAO ingredienteDAO;
    private final PlatoFijoDAO platoFijoDAO;
    private final AlergenoDAO alergenoDAO;

    /** Crea el servicio con los DAO reales. */
    public CatalogoService() {
        this.ingredienteDAO = new IngredienteDAOImpl();
        this.platoFijoDAO = new PlatoFijoDAOImpl();
        this.alergenoDAO = new AlergenoDAOImpl();
    }

    /**
     * Crea el servicio recibiendo sus DAO (inyección de dependencias, útil en pruebas).
     *
     * @param ingredienteDAO DAO de ingredientes
     * @param platoFijoDAO   DAO de platos fijos
     * @param alergenoDAO    DAO de alérgenos
     */
    public CatalogoService(IngredienteDAO ingredienteDAO, PlatoFijoDAO platoFijoDAO, AlergenoDAO alergenoDAO) {
        this.ingredienteDAO = (ingredienteDAO != null) ? ingredienteDAO : new IngredienteDAOImpl();
        this.platoFijoDAO = (platoFijoDAO != null) ? platoFijoDAO : new PlatoFijoDAOImpl();
        this.alergenoDAO = (alergenoDAO != null) ? alergenoDAO : new AlergenoDAOImpl();
    }

    // ==========================================
    // Consultas para Modo Cliente y Administración
    // ==========================================

    /** @return todos los ingredientes, activos e inactivos (vista de administración) */
    public List<Ingrediente> obtenerTodosIngredientes() {
        return ingredienteDAO.findAll();
    }

    /** @return ingredientes activos, que son los que puede elegir el cliente */
    public List<Ingrediente> obtenerIngredientesActivos() {
        return ingredienteDAO.findAllActivos();
    }

    /**
     * @param id identificador del ingrediente
     * @return el ingrediente, o {@code null} si no existe
     */
    public Ingrediente obtenerIngredientePorId(int id) {
        return ingredienteDAO.findById(id);
    }

    /** @return todos los platos fijos, incluidos los desactivados (vista de administración) */
    public List<PlatoFijo> obtenerTodosPlatosFijos() {
        return platoFijoDAO.findAll();
    }

    /**
     * Platos con el interruptor manual activo. Los que no tienen stock de algún ingrediente
     * se marcan como agotados en la vista con {@link PlatoFijo#isDisponibleParaPedir()}.
     *
     * @return platos activos en carta
     */
    public List<PlatoFijo> obtenerPlatosFijosDisponibles() {
        return platoFijoDAO.findAllDisponibles();
    }

    /**
     * @param id identificador del plato
     * @return el plato con su receta, o {@code null} si no existe
     */
    public PlatoFijo obtenerPlatoFijoPorId(int id) {
        return platoFijoDAO.findById(id);
    }

    /** @return alérgenos registrados en la base de datos */
    public List<Alergeno> obtenerTodosAlergenos() {
        return alergenoDAO.findAll();
    }

    /**
     * Valida la precondición de CU-02 y la regla CL-08:
     * Si hay más de 10 ingredientes activos agotados simultáneamente en almacén,
     * el diseñador de boles se inhabilita para mantenimiento de stock.
     *
     * @return {@code true} si el creador de boles puede operar con normalidad; {@code false} si supera los 10 agotados.
     */
    public boolean isCreadorBolesOperativo() {
        int agotados = ingredienteDAO.countAgotados();
        return agotados <= MAX_INGREDIENTES_AGOTADOS_PERMITIDOS;
    }

    // ==========================================
    // Mantenimiento y Validaciones (CL-02, E-02)
    // ==========================================

    /**
     * Guarda un nuevo ingrediente validando que los campos requeridos no estén vacíos y
     * los valores nutricionales sean positivos (CL-02).
     */
    public boolean guardarIngrediente(Ingrediente ing) {
        validarDatosIngrediente(ing);
        return ingredienteDAO.save(ing);
    }

    /**
     * Actualiza los datos de un ingrediente previa validación de campos (CL-02).
     */
    public boolean actualizarIngrediente(Ingrediente ing) {
        validarDatosIngrediente(ing);
        if (ing.getIdIngrediente() <= 0) {
            throw new IllegalArgumentException("El identificador del ingrediente debe ser válido.");
        }
        return ingredienteDAO.update(ing);
    }

    /**
     * Actualiza directamente el stock disponible en gramos de un ingrediente.
     */
    public boolean actualizarStock(int idIngrediente, int nuevoStockG) {
        if (idIngrediente <= 0) {
            throw new IllegalArgumentException("Identificador de ingrediente no válido.");
        }
        if (nuevoStockG < 0) {
            throw new IllegalArgumentException("El stock no puede ser un valor negativo (CL-02).");
        }
        return ingredienteDAO.updateStock(idIngrediente, nuevoStockG);
    }

    /**
     * Aplica borrado inteligente o desactivación de un ingrediente (FA-01 de CU-07).
     */
    public boolean eliminarODesactivarIngrediente(int idIngrediente) {
        if (idIngrediente <= 0) {
            throw new IllegalArgumentException("Identificador de ingrediente no válido.");
        }
        return ingredienteDAO.deleteOrDeactivate(idIngrediente);
    }

    /**
     * Guarda un nuevo plato fijo validando nombre, precio y receta base (CL-02).
     */
    public boolean guardarPlatoFijo(PlatoFijo plato) {
        validarDatosPlatoFijo(plato);
        return platoFijoDAO.save(plato);
    }

    /**
     * Actualiza un plato fijo existente validando sus datos (CL-02).
     */
    public boolean actualizarPlatoFijo(PlatoFijo plato) {
        validarDatosPlatoFijo(plato);
        if (plato.getIdPlatoFijo() <= 0) {
            throw new IllegalArgumentException("El identificador del plato fijo debe ser válido.");
        }
        return platoFijoDAO.update(plato);
    }

    /**
     * Habilita o deshabilita la disponibilidad en carta de un plato fijo (RN-03).
     */
    public boolean cambiarDisponibilidadPlato(int idPlatoFijo, boolean disponible) {
        if (idPlatoFijo <= 0) {
            throw new IllegalArgumentException("Identificador de plato fijo no válido.");
        }
        return platoFijoDAO.updateDisponibilidad(idPlatoFijo, disponible);
    }

    /**
     * Elimina un plato fijo si no tiene pedidos históricos, o lo desactiva (disponible = FALSE).
     */
    public boolean eliminarODesactivarPlatoFijo(int idPlatoFijo) {
        if (idPlatoFijo <= 0) {
            throw new IllegalArgumentException("Identificador de plato fijo no válido.");
        }
        return platoFijoDAO.deleteOrDeactivate(idPlatoFijo);
    }

    /**
     * Valida un ingrediente antes de guardarlo (CL-02): nombre y categoría obligatorios
     * y valores nutricionales, precio y stock no negativos.
     *
     * @param ing ingrediente a validar
     * @throws IllegalArgumentException si algún dato no es válido
     */
    private void validarDatosIngrediente(Ingrediente ing) {
        if (ing == null) {
            throw new IllegalArgumentException("El ingrediente no puede ser nulo.");
        }
        if (ing.getNombre() == null || ing.getNombre().trim().isEmpty()) {
            throw new IllegalArgumentException("El nombre del ingrediente es obligatorio (CL-02).");
        }
        if (ing.getCategoria() == null || ing.getCategoria().trim().isEmpty()) {
            throw new IllegalArgumentException("La categoría del ingrediente es obligatoria (CL-02).");
        }
        if (ing.getCalorias100g() < 0 || ing.getProteinas100g() < 0 ||
            ing.getCarbohidratos100g() < 0 || ing.getGrasas100g() < 0 ||
            ing.getPrecio100g() < 0 || ing.getStockDisponibleG() < 0) {
            throw new IllegalArgumentException("Los valores nutricionales, precio y stock deben ser mayores o iguales a 0 (CL-02).");
        }
    }

    /**
     * Valida un plato fijo antes de guardarlo (CL-02): nombre obligatorio y precio mayor que 0.
     *
     * @param plato plato a validar
     * @throws IllegalArgumentException si algún dato no es válido
     */
    private void validarDatosPlatoFijo(PlatoFijo plato) {
        if (plato == null) {
            throw new IllegalArgumentException("El plato fijo no puede ser nulo.");
        }
        if (plato.getNombre() == null || plato.getNombre().trim().isEmpty()) {
            throw new IllegalArgumentException("El nombre del plato fijo es obligatorio (CL-02).");
        }
        if (plato.getPrecioBase() <= 0) {
            throw new IllegalArgumentException("El precio base del plato fijo debe ser mayor que 0 (CL-02).");
        }
    }
}
