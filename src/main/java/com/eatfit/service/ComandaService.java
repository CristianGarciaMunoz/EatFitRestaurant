package com.eatfit.service;

import java.util.List;
import java.util.Map;
import java.util.logging.Logger;

import com.eatfit.dao.ComandaDAO;
import com.eatfit.dao.ComandaDAOImpl;
import com.eatfit.dao.IngredienteDAO;
import com.eatfit.dao.IngredienteDAOImpl;
import com.eatfit.model.BolPersonalizado;
import com.eatfit.model.Comanda;
import com.eatfit.model.LineaBol;
import com.eatfit.model.PlatoFijo;

/**
 * Servicio encargado de orquestar la recepción de comandas de mesa,
 * validaciones de negocio
 * (RN-01 límite de ingredientes, RN-03 control previo de stock, CL-05 comanda
 * no vacía)
 * y delegación en la transacción atómica de persistencia (CL-10).
 */
public class ComandaService {

    /** Registro de mensajes (java.util.logging) de esta clase. */
    private static final Logger LOGGER = Logger.getLogger(ComandaService.class.getName());

    private final IngredienteDAO ingredienteDAO;
    private final ComandaDAO comandaDAO;

    /** Crea el servicio con los DAO reales. */
    public ComandaService() {
        this.ingredienteDAO = new IngredienteDAOImpl();
        this.comandaDAO = new ComandaDAOImpl();
    }

    /**
     * Crea el servicio recibiendo sus DAO (inyección de dependencias, útil en pruebas).
     *
     * @param ingredienteDAO DAO de ingredientes
     * @param comandaDAO     DAO de comandas
     */
    public ComandaService(IngredienteDAO ingredienteDAO, ComandaDAO comandaDAO) {
        this.ingredienteDAO = (ingredienteDAO != null) ? ingredienteDAO : new IngredienteDAOImpl();
        this.comandaDAO = (comandaDAO != null) ? comandaDAO : new ComandaDAOImpl();
    }

    /**
     * Valida que un bol personalizado no exceda el límite máximo de 8 ingredientes
     * (RN-01).
     */
    public boolean validarLimiteIngredientes(BolPersonalizado bol) {
        if (bol == null || bol.getLineasIngredientes() == null) {
            return true;
        }
        return bol.getLineasIngredientes().size() <= BolPersonalizado.MAX_INGREDIENTES;
    }

    /**
     * Comprueba en memoria si cada ingrediente del bol personalizado cuenta con
     * stock suficiente (RN-03).
     */
    public boolean validarStockDisponible(BolPersonalizado bol) {
        if (bol == null || bol.getLineasIngredientes() == null) {
            return true;
        }
        for (LineaBol lb : bol.getLineasIngredientes()) {
            if (lb.getIngrediente() == null || !lb.getIngrediente().tieneStockSuficiente(lb.getCantidadGramos())) {
                return false;
            }
        }
        return true;
    }

    /**
     * Comprueba si un plato fijo se puede servir: activo en carta y con stock suficiente
     * de todos los ingredientes de su receta (RN-03). Delega en
     * {@link PlatoFijo#isDisponibleParaPedir()} para usar el mismo criterio que la carta.
     *
     * @param plato plato fijo a validar
     * @return {@code true} si el plato puede añadirse a la comanda
     */
    public boolean validarStockDisponible(PlatoFijo plato) {
        return plato != null && plato.isDisponibleParaPedir();
    }

    /**
     * Procesa, valida y envía una comanda a cocina ejecutando la transacción
     * atómica con descuento de stock (CL-10).
     *
     * @param comanda Comanda a procesar
     * @return {@code true} si la comanda se procesó y guardó con éxito
     * @throws IllegalArgumentException Si la comanda está vacía (CL-05) o viola
     *                                  reglas de pesaje
     * @throws IllegalStateException    Si algún bol supera 8 ingredientes (RN-01) o
     *                                  falta stock en BD (E-01 / RN-03)
     */
    public boolean procesarYEnviarComanda(Comanda comanda) {
        if (comanda == null) {
            throw new IllegalArgumentException("La comanda no puede ser nula.");
        }

        boolean sinBoles = (comanda.getBoles() == null || comanda.getBoles().isEmpty());
        boolean sinPlatos = (comanda.getPlatosFijos() == null || comanda.getPlatosFijos().isEmpty());

        if (sinBoles && sinPlatos) {
            throw new IllegalArgumentException("No se puede enviar una comanda vacía a cocina (CL-05).");
        }

        // Validar límite de ingredientes por bol (RN-01)
        if (comanda.getBoles() != null) {
            for (BolPersonalizado bol : comanda.getBoles()) {
                if (!validarLimiteIngredientes(bol)) {
                    throw new IllegalStateException("Uno de los boles supera el límite de "
                            + BolPersonalizado.MAX_INGREDIENTES + " ingredientes (RN-01 / CL-04).");
                }
            }
        }

        // Delegar en la transacción atómica del DAO (CL-10)
        return comandaDAO.saveConDescuentoStock(comanda);
    }

    /** @return comandas no archivadas, de la más reciente a la más antigua */
    public List<Comanda> obtenerHistorialComandas() {
        return comandaDAO.findAll();
    }

    /**
     * @param idComanda identificador de la comanda
     * @return la comanda, o {@code null} si no existe
     */
    public Comanda obtenerComandaPorId(int idComanda) {
        return comandaDAO.findById(idComanda);
    }

    /**
     * Cambia el estado de una comanda (lo usa el tablero de cocina).
     *
     * @param idComanda   identificador
     * @param nuevoEstado PENDIENTE, EN_PREPARACION o SERVIDO
     * @return {@code true} si se actualizó; {@code false} si el id o el estado no son válidos
     */
    public boolean actualizarEstadoComanda(int idComanda, String nuevoEstado) {
        if (idComanda <= 0 || nuevoEstado == null || nuevoEstado.trim().isEmpty()) {
            return false;
        }
        return comandaDAO.updateEstado(idComanda, nuevoEstado.trim());
    }

    /**
     * Archiva las comandas de una mesa al cerrar su sesión (RN-10).
     *
     * @param numeroMesa número de mesa
     * @return {@code true} si se archivaron; {@code false} si el número de mesa no es válido
     */
    public boolean ocultarComandasPorMesa(int numeroMesa) {
        if (numeroMesa <= 0) {
            return false;
        }
        return comandaDAO.ocultarComandasPorMesa(numeroMesa);
    }

    /** @return resumen de ventas de hoy (comandas, facturación, ticket medio y plato más vendido) */
    public Map<String, Object> obtenerResumenDiario() {
        return comandaDAO.obtenerResumenDiario();
    }

    /** @return todas las comandas de hoy para el registro diario */
    public List<Comanda> obtenerComandasDeHoy() {
        return comandaDAO.listarComandasDeHoy();
    }

    /**
     * Cancela una comanda si sigue pendiente y devuelve su stock.
     *
     * @param idComanda identificador
     * @return {@code true} si se canceló
     */
    public boolean cancelarComandaSiPendiente(int idComanda) {
        if (idComanda <= 0) {
            return false;
        }
        return comandaDAO.cancelarComandaSiPendiente(idComanda);
    }
}
