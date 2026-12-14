package com.eatfit.controller;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.logging.Logger;

import com.eatfit.model.BolPersonalizado;
import com.eatfit.model.Comanda;
import com.eatfit.model.Ingrediente;
import com.eatfit.model.LineaBol;
import com.eatfit.model.PlatoFijo;
import com.eatfit.service.AsistenteIAService;
import com.eatfit.service.CalculadoraNutricionalService;
import com.eatfit.service.CatalogoService;
import com.eatfit.service.ComandaService;

/**
 * Controlador principal para el modo cliente / tablet kiosco de mesa.
 * Orquesta la navegación de las pantallas P01 a P03 y P05 a P07, la gestión del
 * carrito
 * de la comanda de mesa (CU-01, CU-04, CU-05) y el restablecimiento automático
 * de sesión (RN-10).
 * No contiene dependencias de Swing ni sentencias SQL (RNF-07).
 */
public class KioscoController {

    /** Registro de mensajes (java.util.logging) de esta clase. */
    private static final Logger LOGGER = Logger.getLogger(KioscoController.class.getName());

    private final CatalogoService catalogoService;
    private final ComandaService comandaService;
    private final AsistenteIAService asistenteIAService;
    private final CalculadoraNutricionalService calculadoraNutricionalService;

    private int numeroMesa;
    private Comanda comandaActual;
    private List<Comanda> comandasEnviadasMesa = new ArrayList<>();
    private final Map<Integer, Comanda> comandasActualesPorMesa = new HashMap<>();
    private final Map<Integer, List<Comanda>> comandasEnviadasPorMesa = new HashMap<>();

    /** Crea el controlador con los servicios reales para la mesa 1. */
    public KioscoController() {
        this(new CatalogoService(), new ComandaService(), new AsistenteIAService(),
                new CalculadoraNutricionalService());
    }

    /**
     * Crea el controlador recibiendo sus servicios (inyección de dependencias).
     *
     * @param catalogoService    servicio de carta
     * @param comandaService     servicio de comandas
     * @param asistenteIAService servicio del asistente IA
     */
    public KioscoController(CatalogoService catalogoService, ComandaService comandaService,
            AsistenteIAService asistenteIAService, CalculadoraNutricionalService calculadoraNutricionalService) {
        this.catalogoService = (catalogoService != null) ? catalogoService : new CatalogoService();
        this.comandaService = (comandaService != null) ? comandaService : new ComandaService();
        this.asistenteIAService = (asistenteIAService != null) ? asistenteIAService : new AsistenteIAService();
        this.calculadoraNutricionalService = (calculadoraNutricionalService != null) ? calculadoraNutricionalService
                : new CalculadoraNutricionalService();
        this.numeroMesa = 1;
        this.comandaActual = new Comanda(this.numeroMesa);
        this.comandasActualesPorMesa.put(this.numeroMesa, this.comandaActual);
        this.comandasEnviadasPorMesa.put(this.numeroMesa, this.comandasEnviadasMesa);
    }

    /**
     * Obtiene los platos fijos que el administrador tiene activos en carta (P03 / CU-01).
     * Incluye también los que se han quedado sin stock de algún ingrediente: la carta los
     * muestra como "Agotado" usando {@link PlatoFijo#isDisponibleParaPedir()}.
     *
     * @return platos activos en carta, con su receta y el stock actual de sus ingredientes
     */
    public List<PlatoFijo> obtenerCartaPlatosFijos() {
        return catalogoService.obtenerPlatosFijosDisponibles();
    }

    /**
     * Añade un plato fijo a la comanda actual previa comprobación de disponibilidad
     * y stock (RN-03).
     *
     * @param plato Plato fijo seleccionado por el cliente
     * @throws IllegalStateException Si el plato no está disponible o falta stock
     */
    public void agregarPlatoFijoAComanda(PlatoFijo plato) {
        if (plato == null) {
            throw new IllegalArgumentException("El plato seleccionado no puede ser nulo.");
        }
        if (!plato.isDisponible()) {
            throw new IllegalStateException(
                    "El plato '" + plato.getNombre() + "' no se encuentra disponible actualmente.");
        }
        if (!comandaService.validarStockDisponible(plato)) {
            throw new IllegalStateException(
                    "El plato '" + plato.getNombre() + "' está agotado: falta stock de "
                            + String.join(", ", plato.getIngredientesSinStock()) + ".");
        }
        validarStockAcumulado(plato.getIngredientesBase());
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
        validarStockAcumulado(bol.getLineasIngredientes());
        comandaActual.agregarBol(bol);
        LOGGER.info("Bol personalizado añadido a la comanda de la Mesa " + numeroMesa);
    }

    /**
     * Comprueba que hay stock para lo que se quiere añadir <b>sumado</b> a lo que
     * ya contiene la comanda actual (corrección del defecto DEF-01).
     * <p>
     * Antes solo se comprobaba una ración, así que se podían añadir dos platos
     * con stock para uno y el error no aparecía hasta enviar el pedido a cocina.
     * Los gramos se agrupan por id de ingrediente, porque un plato y un bol
     * pueden compartir ingredientes.
     *
     * @param nuevasLineas ingredientes y gramos del producto que se quiere añadir
     * @throws IllegalStateException si algún ingrediente no tiene stock suficiente
     *                               para el total de la comanda
     */
    private void validarStockAcumulado(List<LineaBol> nuevasLineas) {
        if (nuevasLineas == null || nuevasLineas.isEmpty()) {
            return;
        }
        Map<Integer, Integer> reservados = new HashMap<>();
        for (BolPersonalizado b : comandaActual.getBoles()) {
            sumarGramos(reservados, b.getLineasIngredientes());
        }
        for (PlatoFijo p : comandaActual.getPlatosFijos()) {
            sumarGramos(reservados, p.getIngredientesBase());
        }
        Map<Integer, Integer> nuevos = new HashMap<>();
        Map<Integer, Ingrediente> ingredientes = new HashMap<>();
        for (LineaBol lb : nuevasLineas) {
            if (lb.getIngrediente() != null) {
                nuevos.merge(lb.getIngrediente().getIdIngrediente(), lb.getCantidadGramos(), Integer::sum);
                ingredientes.putIfAbsent(lb.getIngrediente().getIdIngrediente(), lb.getIngrediente());
            }
        }
        List<String> sinStock = new ArrayList<>();
        for (Map.Entry<Integer, Integer> e : nuevos.entrySet()) {
            Ingrediente ing = ingredientes.get(e.getKey());
            int total = e.getValue() + reservados.getOrDefault(e.getKey(), 0);
            if (!ing.tieneStockSuficiente(total)) {
                sinStock.add(ing.getNombre());
            }
        }
        if (!sinStock.isEmpty()) {
            throw new IllegalStateException("No queda stock suficiente de " + String.join(", ", sinStock)
                    + " para añadir otra ración a la comanda. Prueba con otro plato o ingrediente.");
        }
    }

    /**
     * Suma al mapa los gramos de cada ingrediente de las líneas indicadas.
     *
     * @param acumulado mapa id de ingrediente → gramos, que se modifica
     * @param lineas    líneas de un bol o de la receta de un plato (puede ser null)
     */
    private static void sumarGramos(Map<Integer, Integer> acumulado, List<LineaBol> lineas) {
        if (lineas == null) {
            return;
        }
        for (LineaBol lb : lineas) {
            if (lb.getIngrediente() != null) {
                acumulado.merge(lb.getIngrediente().getIdIngrediente(), lb.getCantidadGramos(), Integer::sum);
            }
        }
    }

    /**
     * Valida si la cantidad solicitada para un ingrediente cumple el máximo de 500g
     * (RN-02)
     * y las existencias disponibles en inventario (RN-03) sin lanzar excepciones no
     * controladas.
     *
     * @return Mensaje descriptivo de la restricción, o {@code null} si la cantidad
     *         es válida
     */
    public String validarLimiteCantidadIngrediente(Ingrediente ing, int cantidadSolicitada) {
        if (ing == null) {
            return "Ingrediente no válido.";
        }
        if (cantidadSolicitada > 500) {
            return "Máximo 500g permitidos por ingrediente";
        }
        if (!ing.tieneStockSuficiente(cantidadSolicitada)) {
            return "Stock insuficiente (" + ing.getStockDisponibleG() + "g disponibles)";
        }
        return null;
    }

    /**
     * Elimina un bol personalizado de la comanda según su posición en la lista
     * (FA-01 de CU-05).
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
     * Elimina un plato fijo de la comanda según su posición en la lista (FA-01 de
     * CU-05).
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
     * Envía una pregunta en lenguaje natural al Asistente Nutricional con IA (P05 /
     * CU-04).
     *
     * @param pregunta Consulta del cliente
     * @return Respuesta generada o mensaje informativo en modo degradado (RNF-09)
     */
    public String consultarAsistenteIA(String pregunta) {
        return asistenteIAService.consultarAsistente(pregunta);
    }

    /**
     * Valida y confirma la comanda actual de la mesa enviándola a cocina (P06 ->
     * P07 / CU-05).
     * Ejecuta la transacción atómica con descuento de inventario (CL-10).
     *
     * @return {@code true} si el pedido fue procesado y confirmado con éxito
     * @throws IllegalStateException Si la comanda está vacía (CL-05) o falta stock
     *                               en base de datos (E-01)
     */
    public boolean confirmarYEnviarPedido() {
        if (getCantidadTotalItems() == 0) {
            throw new IllegalStateException("No puedes enviar una comanda vacía a cocina.");
        }
        boolean exito = comandaService.procesarYEnviarComanda(comandaActual);
        if (exito) {
            comandasEnviadasMesa.add(comandaActual);
            this.comandaActual = new Comanda(this.numeroMesa);
            this.comandasActualesPorMesa.put(this.numeroMesa, this.comandaActual);
            LOGGER.info("Comanda enviada a cocina con éxito. Total acumulado mesa: " + getTotalAcumuladoMesa() + " €");
        }
        return exito;
    }

    /**
     * Restablece la sesión completa de la mesa (RN-10) al pagar en mostrador o
     * nuevo cliente,
     * limpiando tanto la comanda activa como el acumulado de rondas previas.
     */
    public void reiniciarSesionMesa() {
        comandaService.ocultarComandasPorMesa(this.numeroMesa);
        this.comandasEnviadasMesa.clear();
        this.comandaActual = new Comanda(this.numeroMesa);
        this.comandasActualesPorMesa.put(this.numeroMesa, this.comandaActual);
        LOGGER.info("Sesión de la Mesa " + numeroMesa + " reiniciada y comandas archivadas lógicamente.");
    }

    /**
     * Devuelve las comandas ya enviadas a cocina por esta mesa en la sesión actual.
     * La lista es de solo lectura: las altas y bajas se hacen solo desde el controlador
     * (enviarComandaACocina / reiniciarSesionMesa), así nadie puede alterar el historial desde fuera.
     *
     * @return vista no modificable de las comandas enviadas
     */
    public List<Comanda> getComandasEnviadasMesa() {
        return Collections.unmodifiableList(comandasEnviadasMesa);
    }

    /**
     * Recupera desde la base de datos el estado actualizado (PENDIENTE,
     * EN_PREPARACION, SERVIDO)
     * de todas las comandas enviadas durante la sesión actual de la mesa,
     * conservando su desglose
     * de boles y platos en memoria para visualización en la tablet (P07).
     */
    public List<Comanda> obtenerComandasMesaActualizadas() {
        for (Comanda c : comandasEnviadasMesa) {
            if (c.getIdComanda() > 0) {
                Comanda desdeBd = comandaService.obtenerComandaPorId(c.getIdComanda());
                if (desdeBd != null && desdeBd.getEstado() != null) {
                    c.setEstado(desdeBd.getEstado());
                }
            }
        }
        return Collections.unmodifiableList(comandasEnviadasMesa);
    }

    /** @return última comanda enviada por la mesa, o {@code null} si todavía no ha enviado ninguna */
    public Comanda getUltimaComandaEnviada() {
        if (!comandasEnviadasMesa.isEmpty()) {
            return comandasEnviadasMesa.get(comandasEnviadasMesa.size() - 1);
        }
        return null;
    }

    /**
     * Suma el importe de las comandas ya enviadas por la mesa, sin contar las canceladas.
     *
     * @return total enviado a cocina en euros
     */
    public double getTotalAcumuladoMesa() {
        double total = 0.0;
        for (Comanda c : comandasEnviadasMesa) {
            if (!"CANCELADO".equalsIgnoreCase(c.getEstado())) {
                total += c.calcularPrecioTotalComanda();
            }
        }
        return total;
    }

    /** @return número de comandas enviadas por la mesa que no están canceladas */
    public int getCantidadComandasActivasMesa() {
        int count = 0;
        for (Comanda c : comandasEnviadasMesa) {
            if (!"CANCELADO".equalsIgnoreCase(c.getEstado())) {
                count++;
            }
        }
        return count;
    }

    /**
     * Cancela una comanda de la mesa si todavía está en estado PENDIENTE,
     * restaurando el stock en base de datos y actualizando su estado en sesión.
     */
    public boolean cancelarComandaSiPendiente(int idComanda) {
        boolean cancelada = comandaService.cancelarComandaSiPendiente(idComanda);
        if (cancelada) {
            for (Comanda c : comandasEnviadasMesa) {
                if (c.getIdComanda() == idComanda) {
                    c.setEstado("CANCELADO");
                    break;
                }
            }
        }
        return cancelada;
    }

    /** @return total de la mesa: lo ya enviado más la comanda que se está preparando ahora */
    public double getTotalGeneralMesa() {
        return getTotalAcumuladoMesa() + calcularPrecioTotalComanda();
    }

    /** @return comanda en preparación (aún no enviada) de la mesa actual */
    public Comanda getComandaActual() {
        return comandaActual;
    }

    /** @return número de la mesa asignada a esta tablet */
    public int getNumeroMesa() {
        return numeroMesa;
    }

    /**
     * Cambia la mesa de la tablet guardando el pedido de la mesa anterior, para recuperarlo si se vuelve a ella.
     *
     * @param numeroMesa número de la nueva mesa
     * @throws IllegalArgumentException si el número no es mayor que 0
     */
    public void setNumeroMesa(int numeroMesa) {
        if (numeroMesa <= 0) {
            throw new IllegalArgumentException("El número de mesa debe ser mayor que 0.");
        }
        // Guardar el estado de la mesa anterior antes de cambiar
        this.comandasActualesPorMesa.put(this.numeroMesa, this.comandaActual);
        this.comandasEnviadasPorMesa.put(this.numeroMesa, this.comandasEnviadasMesa);

        this.numeroMesa = numeroMesa;
        this.comandaActual = this.comandasActualesPorMesa.computeIfAbsent(numeroMesa, m -> new Comanda(m));
        this.comandasEnviadasMesa = this.comandasEnviadasPorMesa.computeIfAbsent(numeroMesa, m -> new ArrayList<>());
    }

    /** @return precio en euros de la comanda en preparación */
    public double calcularPrecioTotalComanda() {
        return (comandaActual != null) ? comandaActual.calcularPrecioTotalComanda() : 0.0;
    }

    /** @return kilocalorías totales de la comanda en preparación */
    public double calcularCaloriasTotalesComanda() {
        return (comandaActual != null) ? comandaActual.calcularCaloriasTotalesComanda() : 0.0;
    }

    /** @return número de productos (boles más platos) de la comanda en preparación */
    public int getCantidadTotalItems() {
        if (comandaActual == null)
            return 0;
        int boles = (comandaActual.getBoles() != null) ? comandaActual.getBoles().size() : 0;
        int platos = (comandaActual.getPlatosFijos() != null) ? comandaActual.getPlatosFijos().size() : 0;
        return boles + platos;
    }
}
