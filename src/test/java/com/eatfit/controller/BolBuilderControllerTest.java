package com.eatfit.controller;

import com.eatfit.model.Ingrediente;
import com.eatfit.service.CalculadoraNutricionalService;
import com.eatfit.service.CatalogoService;
import com.eatfit.support.DatosPrueba;
import com.eatfit.support.FakeDAOs;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Funcionalidad 1: creador de boles (controlador usado por la pantalla P04).
 * <p>
 * Además de las reglas del modelo, el controlador comprueba que haya stock
 * suficiente y que el ingrediente esté activo antes de añadirlo. El creador
 * de boles queda cerrado si hay más de 10 ingredientes agotados.
 */
@DisplayName("Funcionalidad 1 · Controlador del creador de boles")
class BolBuilderControllerTest {

    private FakeDAOs.IngredienteDAOFalso ingredienteDAO;
    private BolBuilderController controller;

    @BeforeEach
    void preparar() {
        ingredienteDAO = new FakeDAOs.IngredienteDAOFalso();
        CatalogoService catalogo = new CatalogoService(ingredienteDAO,
                new FakeDAOs.PlatoFijoDAOFalso(), new FakeDAOs.AlergenoDAOFalso());
        controller = new BolBuilderController(catalogo, new CalculadoraNutricionalService());
    }

    @Test
    @DisplayName("CP25 Añadir con stock suficiente actualiza el contador y el precio")
    void anadirConStock() {
        controller.agregarOActualizarIngrediente(DatosPrueba.pollo(), 200);
        assertEquals(1, controller.getCantidadIngredientesActuales());
        assertEquals(4.90, controller.getPrecioActual(), 0.001);
    }

    @Test
    @DisplayName("CP26 Stock insuficiente lanza IllegalStateException y no se añade")
    void stockInsuficiente() {
        Ingrediente escaso = DatosPrueba.ingrediente(50, "Aguacate", 160, 1.5, 80);
        IllegalStateException ex = assertThrows(IllegalStateException.class,
                () -> controller.agregarOActualizarIngrediente(escaso, 100));
        assertTrue(ex.getMessage().contains("Aguacate"));
        assertEquals(0, controller.getCantidadIngredientesActuales());
    }

    @Test
    @DisplayName("CP27 Límite de stock: pedir exactamente el stock disponible se permite")
    void stockExacto() {
        Ingrediente justo = DatosPrueba.ingrediente(51, "Huevo", 155, 0.9, 120);
        assertDoesNotThrow(() -> controller.agregarOActualizarIngrediente(justo, 120));
        assertThrows(IllegalStateException.class,
                () -> controller.agregarOActualizarIngrediente(DatosPrueba.ingrediente(52, "Tofu", 76, 1, 120), 121));
    }

    @Test
    @DisplayName("CP28 Ingrediente desactivado por el administrador no se puede añadir")
    void ingredienteInactivo() {
        Ingrediente inactivo = DatosPrueba.pollo();
        inactivo.setActivo(false);
        assertThrows(IllegalStateException.class,
                () -> controller.agregarOActualizarIngrediente(inactivo, 100));
    }

    @Test
    @DisplayName("CP29 Ingrediente nulo lanza IllegalArgumentException")
    void nulo() {
        assertThrows(IllegalArgumentException.class,
                () -> controller.agregarOActualizarIngrediente(null, 100));
    }

    @Test
    @DisplayName("CP30 [IA] Stock agotado (0 g) con gramos inválidos (0) se rechaza igualmente")
    void stockCeroGramosCero() {
        Ingrediente agotado = DatosPrueba.ingrediente(53, "Salmón", 208, 3, 0);
        assertThrows(IllegalStateException.class,
                () -> controller.agregarOActualizarIngrediente(agotado, 0));
    }

    @Test
    @DisplayName("CP31 Iniciar un nuevo bol vacía el bol en curso")
    void nuevoBol() {
        controller.agregarOActualizarIngrediente(DatosPrueba.pollo(), 100);
        controller.iniciarNuevoBol();
        assertEquals(0, controller.getCantidadIngredientesActuales());
        assertEquals(2.50, controller.getPrecioActual(), 0.001);
    }

    @Test
    @DisplayName("CP32 Creador operativo con 10 agotados; cerrado con 11 (límite)")
    void creadorOperativoLimite() {
        ingredienteDAO.agotados = 10;
        assertTrue(controller.isCreadorOperativo());
        ingredienteDAO.agotados = 11;
        assertFalse(controller.isCreadorOperativo());
    }
}
