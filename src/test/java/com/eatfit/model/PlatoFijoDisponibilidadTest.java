package com.eatfit.model;

import com.eatfit.support.DatosPrueba;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Funcionalidad 2: disponibilidad de los platos fijos según el stock.
 * <p>
 * Regla de negocio: un plato solo se puede pedir si el administrador lo tiene
 * activo en carta <b>y además</b> todos sus ingredientes están activos y
 * tienen stock para los gramos de la receta. La disponibilidad se calcula
 * al momento y vuelve sola cuando se repone el stock.
 */
@DisplayName("Funcionalidad 2 · Disponibilidad de platos fijos por stock")
class PlatoFijoDisponibilidadTest {

    private Ingrediente pollo;
    private Ingrediente quinoa;
    private PlatoFijo plato;

    @BeforeEach
    void preparar() {
        pollo = DatosPrueba.pollo();
        quinoa = DatosPrueba.quinoa();
        plato = DatosPrueba.platoPolloQuinoa(pollo, quinoa); // receta: 140 g de pollo y 150 g de quinoa
    }

    @Test
    @DisplayName("CP33 Activo en carta y con stock: se puede pedir")
    void disponible() {
        assertTrue(plato.tieneStockParaPrepararse());
        assertTrue(plato.isDisponibleParaPedir());
        assertTrue(plato.getIngredientesSinStock().isEmpty());
    }

    @Test
    @DisplayName("CP34 Sin stock de un ingrediente: no se puede pedir y se indica cuál falta")
    void sinStock() {
        pollo.setStockDisponibleG(0);
        assertFalse(plato.isDisponibleParaPedir());
        assertEquals(List.of("Pechuga de Pollo"), plato.getIngredientesSinStock());
    }

    @Test
    @DisplayName("CP35 Límite: stock igual a la receta (140 g) basta; 139 g no")
    void limiteReceta() {
        pollo.setStockDisponibleG(140);
        assertTrue(plato.isDisponibleParaPedir());
        pollo.setStockDisponibleG(139);
        assertFalse(plato.isDisponibleParaPedir());
    }

    @Test
    @DisplayName("CP36 Retirado de la carta por el admin: no se puede pedir aunque haya stock")
    void retiradoManual() {
        plato.setDisponible(false);
        assertTrue(plato.tieneStockParaPrepararse());
        assertFalse(plato.isDisponibleParaPedir());
    }

    @Test
    @DisplayName("CP37 Plato sin receta (sin ingredientes) nunca se puede pedir")
    void recetaVacia() {
        PlatoFijo vacio = new PlatoFijo(11, "Vacío", "", 5.0, true);
        assertFalse(vacio.tieneStockParaPrepararse());
        assertFalse(vacio.isDisponibleParaPedir());
    }

    @Test
    @DisplayName("CP38 [IA] Al reponer el stock el plato vuelve a estar disponible sin tocar nada más")
    void reposicion() {
        pollo.setStockDisponibleG(0);
        assertFalse(plato.isDisponibleParaPedir());
        pollo.setStockDisponibleG(6000);
        assertTrue(plato.isDisponibleParaPedir());
    }

    @Test
    @DisplayName("CP39 [IA] Un ingrediente desactivado con stock también bloquea el plato")
    void ingredienteDesactivado() {
        quinoa.setActivo(false);
        assertFalse(plato.isDisponibleParaPedir());
        assertEquals(List.of("Quinoa"), plato.getIngredientesSinStock());
    }

    @Test
    @DisplayName("CP40 [IA] Si faltan varios ingredientes se listan todos")
    void variosFaltan() {
        pollo.setStockDisponibleG(0);
        quinoa.setStockDisponibleG(10);
        assertEquals(List.of("Pechuga de Pollo", "Quinoa"), plato.getIngredientesSinStock());
    }

    @Test
    @DisplayName("CP41 Receta con ingrediente nulo o 0 g se ignora al construir el plato")
    void recetaEntradaInvalida() {
        PlatoFijo p = new PlatoFijo(12, "Prueba", "", 5.0, true);
        p.agregarIngredienteBase(null, 100);
        p.agregarIngredienteBase(pollo, 0);
        p.agregarIngredienteBase(pollo, -5);
        assertTrue(p.getIngredientesBase().isEmpty());
    }
}
