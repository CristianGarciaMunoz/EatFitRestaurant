package com.eatfit.service;

import com.eatfit.model.BolPersonalizado;
import com.eatfit.model.Comanda;
import com.eatfit.model.Ingrediente;
import com.eatfit.model.LineaBol;
import com.eatfit.model.PlatoFijo;
import com.eatfit.support.DatosPrueba;
import com.eatfit.support.FakeDAOs;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Funcionalidad 2: envío de comandas a cocina y control de stock.
 * <p>
 * Reglas de negocio comprobadas:
 * <ul>
 *   <li>No se envía a cocina una comanda nula ni una vacía (sin boles ni platos).</li>
 *   <li>Ningún bol de la comanda puede superar los 8 ingredientes.</li>
 *   <li>Solo se puede pedir lo que tiene stock; un plato fijo además debe estar activo en carta.</li>
 *   <li>El guardado y el descuento de stock se hacen en una única transacción del DAO; si falla, la comanda no se envía.</li>
 *   <li>Los cambios de estado, la cancelación y el cierre de mesa validan sus parámetros antes de tocar la base de datos.</li>
 * </ul>
 * El DAO es un doble en memoria ({@link FakeDAOs.ComandaDAOFalso}), así que no hace falta MySQL.
 */
@DisplayName("Funcionalidad 2 · Servicio de comandas")
class ComandaServiceTest {

    private FakeDAOs.ComandaDAOFalso comandaDAO;
    private ComandaService service;

    @BeforeEach
    void preparar() {
        comandaDAO = new FakeDAOs.ComandaDAOFalso();
        service = new ComandaService(new FakeDAOs.IngredienteDAOFalso(), comandaDAO);
    }

    /** @return bol válido con pollo (200 g) y quinoa (150 g) */
    private BolPersonalizado bolValido() {
        BolPersonalizado bol = new BolPersonalizado();
        bol.agregarIngrediente(DatosPrueba.pollo(), 200);
        bol.agregarIngrediente(DatosPrueba.quinoa(), 150);
        return bol;
    }

    @Nested
    @DisplayName("Envío de comanda a cocina")
    class Envio {

        @Test
        @DisplayName("CP42 Comanda válida con un bol se delega en la transacción del DAO")
        void comandaValida() {
            Comanda c = new Comanda(5);
            c.agregarBol(bolValido());
            assertTrue(service.procesarYEnviarComanda(c));
            assertEquals(1, comandaDAO.llamadasGuardar);
            assertSame(c, comandaDAO.ultimaGuardada);
        }

        @Test
        @DisplayName("CP43 Comanda solo con platos fijos (sin boles) también es válida")
        void soloPlatos() {
            Comanda c = new Comanda(3);
            c.agregarPlatoFijo(DatosPrueba.platoPolloQuinoa(DatosPrueba.pollo(), DatosPrueba.quinoa()));
            assertTrue(service.procesarYEnviarComanda(c));
        }

        @Test
        @DisplayName("CP44 Comanda nula lanza IllegalArgumentException")
        void comandaNula() {
            assertThrows(IllegalArgumentException.class, () -> service.procesarYEnviarComanda(null));
            assertEquals(0, comandaDAO.llamadasGuardar);
        }

        @Test
        @DisplayName("CP45 Comanda vacía no se envía a cocina")
        void comandaVacia() {
            IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                    () -> service.procesarYEnviarComanda(new Comanda(1)));
            assertTrue(ex.getMessage().contains("vacía"));
            assertEquals(0, comandaDAO.llamadasGuardar);
        }

        @Test
        @DisplayName("CP46 [IA] Comanda con listas nulas (setBoles(null)) se trata como vacía, sin NullPointerException")
        void listasNulas() {
            Comanda c = new Comanda(1);
            c.setBoles(null);
            c.setPlatosFijos(null);
            assertThrows(IllegalArgumentException.class, () -> service.procesarYEnviarComanda(c));
        }

        @Test
        @DisplayName("CP47 Bol con 9 líneas (manipulado fuera del modelo) se bloquea antes de guardar")
        void bolConNueveLineas() {
            BolPersonalizado bol = new BolPersonalizado();
            List<LineaBol> lineas = new ArrayList<>();
            for (int i = 1; i <= 9; i++) {
                lineas.add(new LineaBol(DatosPrueba.ingrediente(200 + i, "I" + i, 50, 0.5, 5000), 50));
            }
            bol.setLineasIngredientes(lineas);
            Comanda c = new Comanda(2);
            c.agregarBol(bol);

            assertThrows(IllegalStateException.class, () -> service.procesarYEnviarComanda(c));
            assertEquals(0, comandaDAO.llamadasGuardar);
        }

        @Test
        @DisplayName("CP48 Si la transacción del DAO falla (rollback por stock), el servicio devuelve false")
        void fallaTransaccion() {
            comandaDAO.resultadoGuardar = false;
            Comanda c = new Comanda(4);
            c.agregarBol(bolValido());
            assertFalse(service.procesarYEnviarComanda(c));
        }

        @Test
        @DisplayName("CP49 Precio total de la comanda = boles + platos fijos")
        void precioTotal() {
            Comanda c = new Comanda(4);
            c.agregarBol(bolValido());                                                              // 6,10 €
            c.agregarPlatoFijo(DatosPrueba.platoPolloQuinoa(DatosPrueba.pollo(), DatosPrueba.quinoa())); // 9,50 €
            assertEquals(15.60, c.calcularPrecioTotalComanda(), 0.001);
        }

        @Test
        @DisplayName("CP50 [IA] Añadir un bol o plato nulo a la comanda se ignora")
        void agregarNulos() {
            Comanda c = new Comanda(4);
            c.agregarBol(null);
            c.agregarPlatoFijo(null);
            assertTrue(c.getBoles().isEmpty());
            assertTrue(c.getPlatosFijos().isEmpty());
        }
    }

    @Nested
    @DisplayName("Validación de stock")
    class Stock {

        @Test
        @DisplayName("CP51 Bol con stock suficiente es válido")
        void bolConStock() {
            assertTrue(service.validarStockDisponible(bolValido()));
        }

        @Test
        @DisplayName("CP52 Si un ingrediente del bol se queda sin stock, el bol deja de ser válido")
        void bolSinStock() {
            BolPersonalizado bol = bolValido();
            bol.getLineasIngredientes().get(0).getIngrediente().setStockDisponibleG(199); // pide 200 g
            assertFalse(service.validarStockDisponible(bol));
        }

        @Test
        @DisplayName("CP53 Límite: stock exactamente igual a los gramos pedidos es válido")
        void stockExacto() {
            BolPersonalizado bol = bolValido();
            bol.getLineasIngredientes().get(0).getIngrediente().setStockDisponibleG(200);
            assertTrue(service.validarStockDisponible(bol));
        }

        @Test
        @DisplayName("CP54 Plato fijo nulo nunca se puede pedir")
        void platoNulo() {
            assertFalse(service.validarStockDisponible((PlatoFijo) null));
        }

        @Test
        @DisplayName("CP55 Bol nulo o con 8 ingredientes pasa la validación de límite; 9 no")
        void limiteIngredientes() {
            assertTrue(service.validarLimiteIngredientes(null));
            BolPersonalizado bol = new BolPersonalizado();
            List<LineaBol> lineas = new ArrayList<>();
            for (int i = 1; i <= 8; i++) {
                lineas.add(new LineaBol(DatosPrueba.ingrediente(300 + i, "I" + i, 50, 0.5, 5000), 50));
            }
            bol.setLineasIngredientes(lineas);
            assertTrue(service.validarLimiteIngredientes(bol));
            lineas.add(new LineaBol(DatosPrueba.ingrediente(399, "Extra", 50, 0.5, 5000), 50));
            assertFalse(service.validarLimiteIngredientes(bol));
        }

        /**
         * Comprobación de que el ingrediente usado en el servicio es el mismo objeto
         * que el del bol (evita falsos positivos en las pruebas de stock).
         */
        @Test
        @DisplayName("CP56 [IA] El stock que se compara es el del ingrediente real del bol")
        void stockDelIngredienteReal() {
            Ingrediente pollo = DatosPrueba.pollo();
            BolPersonalizado bol = new BolPersonalizado();
            bol.agregarIngrediente(pollo, 300);
            pollo.setActivo(false);
            assertFalse(service.validarStockDisponible(bol), "Un ingrediente desactivado invalida el bol");
        }
    }

    @Nested
    @DisplayName("Operaciones no permitidas sobre comandas existentes")
    class OperacionesNoPermitidas {

        @ParameterizedTest(name = "CP57 id={0} se rechaza")
        @ValueSource(ints = {0, -1})
        @DisplayName("CP57 Cambiar estado, cancelar u ocultar con id/mesa ≤ 0 devuelve false sin tocar la BD")
        void idsInvalidos(int id) {
            assertFalse(service.actualizarEstadoComanda(id, "EN_PREPARACION"));
            assertFalse(service.cancelarComandaSiPendiente(id));
            assertFalse(service.ocultarComandasPorMesa(id));
            assertEquals(0, comandaDAO.llamadasModificacion);
        }

        @ParameterizedTest(name = "CP58 estado=\"{0}\" se rechaza")
        @NullAndEmptySource
        @ValueSource(strings = {"   ", "\t"})
        @DisplayName("CP58 Estado nulo, vacío o solo espacios se rechaza")
        void estadoVacio(String estado) {
            assertFalse(service.actualizarEstadoComanda(7, estado));
            assertEquals(0, comandaDAO.llamadasModificacion);
        }

        @Test
        @DisplayName("CP59 [IA] El estado se guarda sin espacios sobrantes")
        void estadoRecortado() {
            assertTrue(service.actualizarEstadoComanda(7, "  LISTA  "));
            assertEquals("LISTA", comandaDAO.ultimoEstado);
        }
    }
}
