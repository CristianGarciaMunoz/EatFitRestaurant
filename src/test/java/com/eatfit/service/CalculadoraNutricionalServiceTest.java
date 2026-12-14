package com.eatfit.service;

import com.eatfit.model.BolPersonalizado;
import com.eatfit.model.PlatoFijo;
import com.eatfit.support.DatosPrueba;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Funcionalidad 1: creador de boles (cálculo nutricional y aviso de volumen elevado).
 * <p>
 * Regla de negocio: el aviso de volumen salta cuando el bol pesa
 * <b>más de</b> 1000 g o tiene <b>más de</b> 1500 kcal. Los dos umbrales son
 * estrictos, así que exactamente 1000 g o 1500 kcal no lo activan.
 */
@DisplayName("Funcionalidad 1 · Calculadora nutricional")
class CalculadoraNutricionalServiceTest {

    private CalculadoraNutricionalService calc;

    @BeforeEach
    void preparar() {
        calc = new CalculadoraNutricionalService();
    }

    @ParameterizedTest(name = "CP17 {0} por 100 g y {1} g dan {2}")
    @CsvSource({"165, 200, 330", "120, 150, 180", "100, 1, 1", "100, 500, 500"})
    @DisplayName("CP17 Nutriente proporcional = gramos / 100 × valor por 100 g")
    void proporcional(double valor100g, int gramos, double esperado) {
        assertEquals(esperado, calc.calcularNutrienteProporcional(valor100g, gramos), 0.001);
    }

    @ParameterizedTest(name = "CP18 valor={0}, gramos={1} devuelve 0")
    @CsvSource({"165, 0", "165, -50", "0, 100", "-10, 100"})
    @DisplayName("CP18 Gramos o valores no positivos devuelven 0 y no un número negativo")
    void proporcionalNoPositivo(double valor100g, int gramos) {
        assertEquals(0.0, calc.calcularNutrienteProporcional(valor100g, gramos));
    }

    @Test
    @DisplayName("CP19 Resumen de macros de un bol nulo devuelve las 4 claves a 0")
    void resumenNulo() {
        Map<String, Double> r = calc.calcularResumenMacros((BolPersonalizado) null);
        assertEquals(4, r.size());
        r.values().forEach(v -> assertEquals(0.0, v));
        Map<String, Double> rp = calc.calcularResumenMacros((PlatoFijo) null);
        assertEquals(4, rp.size());
    }

    @Test
    @DisplayName("CP20 Resumen de macros de un bol real coincide con el modelo")
    void resumenReal() {
        BolPersonalizado bol = new BolPersonalizado();
        bol.agregarIngrediente(DatosPrueba.pollo(), 200);
        Map<String, Double> r = calc.calcularResumenMacros(bol);
        assertEquals(330.0, r.get("calorias"), 0.001);
        assertEquals(62.0, r.get("proteinas"), 0.001);
    }

    @Test
    @DisplayName("CP21 Límite de peso: 1000 g exactos no avisan; 1001 g sí")
    void limitePeso() {
        BolPersonalizado bol = new BolPersonalizado();
        bol.agregarIngrediente(DatosPrueba.ingrediente(31, "Lechuga", 15, 0.3, 9000), 500);
        bol.agregarIngrediente(DatosPrueba.ingrediente(32, "Espinaca", 23, 0.3, 9000), 500);
        assertFalse(calc.superaUmbralVolumenElevado(bol), "1000 g no supera el umbral");

        bol.agregarIngrediente(DatosPrueba.ingrediente(33, "Tomate", 18, 0.3, 9000), 1);
        assertTrue(calc.superaUmbralVolumenElevado(bol), "1001 g supera el umbral");
    }

    @Test
    @DisplayName("CP22 Límite de calorías: 1500 kcal exactas no avisan; 1500,3 kcal sí")
    void limiteCalorias() {
        BolPersonalizado bol = new BolPersonalizado();
        bol.agregarIngrediente(DatosPrueba.ingrediente(40, "Frutos secos", 300, 2.0, 9000), 500); // 1500 kcal
        assertFalse(calc.superaUmbralVolumenElevado(bol));

        bol.agregarIngrediente(DatosPrueba.ingrediente(41, "Aceite", 30, 0.1, 9000), 1); // +0,3 kcal
        assertTrue(calc.superaUmbralVolumenElevado(bol));
    }

    @Test
    @DisplayName("CP23 [IA] El aviso desaparece al quitar ingredientes y volver bajo el umbral")
    void avisoSeRetira() {
        BolPersonalizado bol = new BolPersonalizado();
        var aceite = DatosPrueba.ingrediente(42, "Aceite", 884, 1.0, 9000);
        bol.agregarIngrediente(aceite, 200); // 1768 kcal
        assertTrue(calc.superaUmbralVolumenElevado(bol));
        bol.eliminarIngrediente(aceite);
        assertFalse(calc.superaUmbralVolumenElevado(bol));
    }

    @Test
    @DisplayName("CP24 Bol nulo o vacío nunca supera el umbral")
    void nuloOVacio() {
        assertFalse(calc.superaUmbralVolumenElevado(null));
        assertFalse(calc.superaUmbralVolumenElevado(new BolPersonalizado()));
    }
}
