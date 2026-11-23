package com.eatfit.controller;

import com.eatfit.model.BolPersonalizado;
import com.eatfit.model.Comanda;
import com.eatfit.model.PlatoFijo;
import com.eatfit.service.AsistenteIAService;
import com.eatfit.service.CalculadoraNutricionalService;
import com.eatfit.service.CatalogoService;
import com.eatfit.service.ComandaService;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.logging.Logger;

/**
 * Controlador principal para el modo cliente / tablet kiosco de mesa.
 * Orquesta la navegación de las pantallas P01 a P03 y P05 a P07, la gestión del carrito
 * de la comanda de mesa (CU-01, CU-04, CU-05) y el restablecimiento automático de sesión (RN-10).
 * No contiene dependencias de Swing ni sentencias SQL (RNF-07).
 */
public class KioscoController {

    private static final Logger LOGGER = Logger.getLogger(KioscoController.class.getName());

    private final CatalogoService catalogoService;
    private final ComandaService comandaService;
    private final AsistenteIAService asistenteIAService;
    private final CalculadoraNutricionalService calculadoraNutricionalService;

    private int numeroMesa;
    private Comanda comandaActual;
    private final List<Comanda> comandasEnviadasMesa = new ArrayList<>();

    public KioscoController() {
        this(new CatalogoService(), new ComandaService(), new AsistenteIAService(), new CalculadoraNutricionalService());
    }

    public KioscoController(CatalogoService catalogoService, ComandaService comandaService,
                            AsistenteIAService asistenteIAService, CalculadoraNutricionalService calculadoraNutricionalService) {
        this.catalogoService = (catalogoService != null) ? catalogoService : new CatalogoService();
        this.comandaService = (comandaService != null) ? comandaService : new ComandaService();
        this.asistenteIAService = (asistenteIAService != null) ? asistenteIAService : new AsistenteIAService();
        this.calculadoraNutricionalService = (calculadoraNutricionalService != null) ? calculadoraNutricionalService : new CalculadoraNutricionalService();
        this.numeroMesa = 1;
        this.comandaActual = new Comanda(this.numeroMesa);
    }

    /**
     * Obtiene los platos fijos de la carta disponibles para pedido en mesa (P03 / CU-01).
     */
    public List<PlatoFijo> obtenerCartaPlatosFijos() {
        return catalogoService.obtenerPlatosFijosDisponibles();
    }

    /**
     * Añade un plato fijo a la comanda actual previa comprobación de disponibilidad y stock (RN-03).
     *
     * @param plato Plato fijo seleccionado por el cliente
     * @throws IllegalStateException Si el plato no está disponible o falta stock
     */
    public void agregarPlatoFijoAComanda(PlatoFijo plato) {
        if (plato == null) {
            throw new IllegalArgumentException("El plato seleccionado no puede ser nulo.");
        }
        if (!plato.isDisponible() || !comandaService.validarStockDisponible(plato)) {
            throw new IllegalStateException("El plato '" + plato.getNombre() + "' no se encuentra disponible actualmente (RN-03).");
        }
        comandaActual.agregarPlatoFijo(plato);
        LOGGER.info("Plato fijo '" + plato.getNombre() + "' añadido a la comanda de la Mesa " + numeroMesa);
    }

    /**
     * Añade un bol personalizado diseñado a la comanda actual.
     *
     * @param bol Bol personalizado con sus ingredientes y pesajes
     */
    public void agregarBolAComanda(BolPersonalizado bol) {
        if (bol == null || bol.getLineasIngredientes() == null || bol.getLineasIngredientes().isEmpty()) {
            throw new IllegalArgumentException("No se puede añadir un bol personalizado vacío a la comanda.");
        }
        comandaActual.agregarBol(bol);
        LOGGER.info("Bol personalizado añadido a la comanda de la Mesa " + numeroMesa);
    }

    /**
     * Elimina un bol personalizado de la comanda según su posición en la lista (FA-01 de CU-05).
     *
     * @param indice Posición del bol en la lista de boles
     */
    public void eliminarBolDeComanda(int indice) {
        if (comandaActual.getBoles() != null && indice >= 0 && indice < comandaActual.getBoles().size()) {
            comandaActual.getBoles().remove(indice);
            LOGGER.info("Bol en índice " + indice + " eliminado de la comanda.");
        }
    }

    /**
     * Elimina un plato fijo de la comanda según su posición en la lista (FA-01 de CU-05).
     *
     * @param indice Posición del plato en la lista de platos fijos
     */
    public void eliminarPlatoFijoDeComanda(int indice) {
        if (comandaActual.getPlatosFijos() != null && indice >= 0 && indice < comandaActual.getPlatosFijos().size()) {
            comandaActual.getPlatosFijos().remove(indice);
            LOGGER.info("Plato fijo en índice " + indice + " eliminado de la comanda.");
        }
    }

    /**
     * Envía una pregunta en lenguaje natural al Asistente Nutricional con IA (P05 / CU-04).
     *
     * @param pregunta Consulta del cliente
     * @return Respuesta generada o mensaje informativo en modo degradado (RNF-09)
     */
    public String consultarAsistenteIA(String pregunta) {
        return asistenteIAService.consultarAsistente(pregunta);
    }

    /**
     * Valida y confirma la comanda actual de la mesa enviándola a cocina (P06 -> P07 / CU-05).
     * Ejecuta la transacción atómica con descuento de inventario (CL-10).
     *
     * @return {@code true} si el pedido fue procesado y confirmado con éxito
     * @throws IllegalStateException Si la comanda está vacía (CL-05) o falta stock en base de datos (E-01)
     */
    public boolean confirmarYEnviarPedido() {
        if (getCantidadTotalItems() == 0) {
            throw new IllegalStateException("No puedes enviar una comanda vacía a cocina (CL-05).");
        }
        boolean exito = comandaService.procesarYEnviarComanda(comandaActual);
        if (exito) {
            comandasEnviadasMesa.add(comandaActual);
            this.comandaActual = new Comanda(this.numeroMesa);
            LOGGER.info("Comanda enviada a cocina con éxito. Total acumulado mesa: " + getTotalAcumuladoMesa() + " €");
        }
        return exito;
    }

    /**
     * Restablece la sesión completa de la mesa (RN-10) al pagar en mostrador o nuevo cliente,
     * limpiando tanto la comanda activa como el acumulado de rondas previas.
     */
    public void reiniciarSesionMesa() {
        this.comandasEnviadasMesa.clear();
        this.comandaActual = new Comanda(this.numeroMesa);
        LOGGER.info("Sesión de la Mesa " + numeroMesa + " reiniciada por completo (RN-10).");
    }

    public List<Comanda> getComandasEnviadasMesa() {
        return comandasEnviadasMesa;
    }

    public Comanda getUltimaComandaEnviada() {
        if (!comandasEnviadasMesa.isEmpty()) {
            return comandasEnviadasMesa.get(comandasEnviadasMesa.size() - 1);
        }
        return null;
    }

    public double getTotalAcumuladoMesa() {
        double total = 0.0;
        for (Comanda c : comandasEnviadasMesa) {
            total += c.calcularPrecioTotalComanda();
        }
        return total;
    }

    public double getTotalGeneralMesa() {
        return getTotalAcumuladoMesa() + calcularPrecioTotalComanda();
    }

    public Comanda getComandaActual() {
        return comandaActual;
    }

    public int getNumeroMesa() {
        return numeroMesa;
    }

    public void setNumeroMesa(int numeroMesa) {
        if (numeroMesa <= 0) {
            throw new IllegalArgumentException("El número de mesa debe ser mayor que 0.");
        }
        this.numeroMesa = numeroMesa;
        this.comandaActual.setNumeroMesa(numeroMesa);
    }

    public double calcularPrecioTotalComanda() {
        return (comandaActual != null) ? comandaActual.calcularPrecioTotalComanda() : 0.0;
    }

    public double calcularCaloriasTotalesComanda() {
        return (comandaActual != null) ? comandaActual.calcularCaloriasTotalesComanda() : 0.0;
    }

    public int getCantidadTotalItems() {
        if (comandaActual == null) return 0;
        int boles = (comandaActual.getBoles() != null) ? comandaActual.getBoles().size() : 0;
        int platos = (comandaActual.getPlatosFijos() != null) ? comandaActual.getPlatosFijos().size() : 0;
        return boles + platos;
    }
}
