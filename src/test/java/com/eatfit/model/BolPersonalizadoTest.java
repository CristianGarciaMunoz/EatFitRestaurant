package com.eatfit.model;

import com.eatfit.support.DatosPrueba;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Funcionalidad 1: creador de boles personalizados (modelo).
 * <p>
 * Reglas de negocio comprobadas:
 * <ul>
 *   <li>Máximo 8 ingredientes distintos por bol.</li>
 *   <li>Cada ingrediente lleva entre 1 g y 500 g.</li>
 *   <li>Volver a añadir un ingrediente que ya está en el bol actualiza sus gramos y no lo duplica.</li>
 *   <li>Precio = 2,50 € del recipiente + la parte proporcional de cada ingrediente.</li>
 *   <li>Los alérgenos del bol son la unión, sin repetidos, de los de sus ingredientes.</li>
 * </ul>
 * Los casos marcados con [IA] los propuso la IA y se revisaron antes de incluirlos.
 */
@DisplayName("Funcionalidad 1 · Bol personalizado (modelo)")
class BolPersonalizadoTest {

    private BolPersonalizado bol;
    private Ingrediente pollo;
    private Ingrediente quinoa;

    @BeforeEach
    void preparar() {
        bol = new BolPersonalizado();
        pollo = DatosPrueba.pollo();
        quinoa = DatosPrueba.quinoa();
    }

    /**
     * Llena el bol con {@code n} ingredientes distintos de 100 g.
     *
     * @param n número de ingredientes a añadir
     */
    private void llenarCon(int n) {
        for (int i = 1; i <= n; i++) {
            bol.agregarIngrediente(DatosPrueba.ingrediente(100 + i, "Ing" + i, 50, 0.50, 5000), 100);
        }
    }

    @Nested
    @DisplayName("Casos positivos")
    class Positivos {

        @Test
        @DisplayName("CP01 Añadir un ingrediente válido lo incorpora al bol")
        void anadirIngredienteValido() {
            bol.agregarIngrediente(pollo, 200);
            assertEquals(1, bol.getLineasIngredientes().size());
            assertEquals(200, bol.getLineasIngredientes().get(0).getCantidadGramos());
        }

        @Test
        @DisplayName("CP02 Calorías y macros se calculan proporcionalmente a los gramos")
        void calculoNutricional() {
            bol.agregarIngrediente(pollo, 200);  // 330 kcal, 62 g proteína
            bol.agregarIngrediente(quinoa, 150); // 180 kcal, 6,6 g proteína
            assertEquals(510.0, bol.getCaloriasTotales(), 0.001);
            assertEquals(68.6, bol.getProteinasTotales(), 0.001);
            assertEquals(31.95, bol.getCarbohidratosTotales(), 0.001);
            assertEquals(10.05, bol.getGrasasTotales(), 0.001);
        }

        @Test
        @DisplayName("CP03 Precio = 2,50 € de recipiente + precio proporcional de cada ingrediente")
        void calculoPrecio() {
            bol.agregarIngrediente(pollo, 200);  // 2,40 €
            bol.agregarIngrediente(quinoa, 150); // 1,20 €
            assertEquals(6.10, bol.getPrecioTotal(), 0.001);
        }

        @Test
        @DisplayName("CP04 Eliminar un ingrediente presente devuelve true y lo quita")
        void eliminarIngrediente() {
            bol.agregarIngrediente(pollo, 100);
            assertTrue(bol.eliminarIngrediente(pollo));
            assertTrue(bol.getLineasIngredientes().isEmpty());
        }

        @Test
        @DisplayName("CP05 Los alérgenos se acumulan sin duplicados")
        void alergenosSinDuplicados() {
            pollo.agregarAlergeno(DatosPrueba.GLUTEN);
            quinoa.agregarAlergeno(DatosPrueba.GLUTEN);
            quinoa.agregarAlergeno(DatosPrueba.SESAMO);
            bol.agregarIngrediente(pollo, 100);
            bol.agregarIngrediente(quinoa, 100);

            Set<Alergeno> alergenos = bol.getAlergenosAcumulados();
            assertEquals(2, alergenos.size());
            assertTrue(alergenos.contains(DatosPrueba.GLUTEN));
            assertTrue(alergenos.contains(DatosPrueba.SESAMO));
        }
    }

    @Nested
    @DisplayName("Casos negativos")
    class Negativos {

        @Test
        @DisplayName("CP06 Ingrediente nulo lanza IllegalArgumentException")
        void ingredienteNulo() {
            assertThrows(IllegalArgumentException.class, () -> bol.agregarIngrediente(null, 100));
            assertTrue(bol.getLineasIngredientes().isEmpty());
        }

        @ParameterizedTest(name = "CP07 {0} g es una cantidad inválida")
        @ValueSource(ints = {0, -1, -100, 501, 1000})
        @DisplayName("CP07 Gramos fuera de 1..500 se rechazan y el bol no cambia")
        void gramosInvalidos(int gramos) {
            assertThrows(IllegalArgumentException.class, () -> bol.agregarIngrediente(pollo, gramos));
            assertTrue(bol.getLineasIngredientes().isEmpty());
        }

        @Test
        @DisplayName("CP08 Añadir un 9º ingrediente distinto lanza IllegalStateException")
        void novenoIngredienteRechazado() {
            llenarCon(BolPersonalizado.MAX_INGREDIENTES);
            IllegalStateException ex = assertThrows(IllegalStateException.class,
                    () -> bol.agregarIngrediente(pollo, 100));
            assertTrue(ex.getMessage().contains("8"));
            assertEquals(8, bol.getLineasIngredientes().size());
        }

        @Test
        @DisplayName("CP09 Eliminar un ingrediente que no está, o nulo, devuelve false")
        void eliminarInexistente() {
            bol.agregarIngrediente(pollo, 100);
            assertFalse(bol.eliminarIngrediente(quinoa));
            assertFalse(bol.eliminarIngrediente(null));
            assertEquals(1, bol.getLineasIngredientes().size());
        }
    }

    @Nested
    @DisplayName("Valores límite")
    class Limites {

        @ParameterizedTest(name = "CP10 {0} g se acepta")
        @ValueSource(ints = {1, 2, 499, 500})
        @DisplayName("CP10 Los extremos 1 g y 500 g (y sus vecinos válidos) se aceptan")
        void gramosEnLimite(int gramos) {
            bol.agregarIngrediente(pollo, gramos);
            assertEquals(gramos, bol.getLineasIngredientes().get(0).getCantidadGramos());
        }

        @Test
        @DisplayName("CP11 El 8º ingrediente se acepta (límite exacto)")
        void octavoIngredienteAceptado() {
            llenarCon(7);
            assertDoesNotThrow(() -> bol.agregarIngrediente(pollo, 100));
            assertEquals(8, bol.getLineasIngredientes().size());
        }

        @Test
        @DisplayName("CP12 Bol vacío: 0 kcal, precio = solo el recipiente y sin alérgenos")
        void bolVacio() {
            assertEquals(0.0, bol.getCaloriasTotales());
            assertEquals(BolPersonalizado.PRECIO_BASE_RECIPIENTE, bol.getPrecioTotal());
            assertTrue(bol.getAlergenosAcumulados().isEmpty());
        }
    }

    @Nested
    @DisplayName("Datos duplicados")
    class Duplicados {

        @Test
        @DisplayName("CP13 Añadir dos veces el mismo ingrediente actualiza los gramos y no lo duplica")
        void duplicadoActualiza() {
            bol.agregarIngrediente(pollo, 100);
            bol.agregarIngrediente(pollo, 250);
            assertEquals(1, bol.getLineasIngredientes().size());
            assertEquals(250, bol.getLineasIngredientes().get(0).getCantidadGramos());
        }

        @Test
        @DisplayName("CP14 [IA] Con el bol lleno (8) se puede seguir modificando un ingrediente ya presente")
        void bolLlenoPermiteActualizar() {
            llenarCon(7);
            bol.agregarIngrediente(pollo, 100);
            assertDoesNotThrow(() -> bol.agregarIngrediente(pollo, 300));
            assertEquals(8, bol.getLineasIngredientes().size());
        }

        @Test
        @DisplayName("CP15 [IA] Actualizar un duplicado con gramos inválidos no altera la cantidad previa")
        void duplicadoInvalidoNoCorrompe() {
            bol.agregarIngrediente(pollo, 120);
            assertThrows(IllegalArgumentException.class, () -> bol.agregarIngrediente(pollo, 600));
            assertEquals(120, bol.getLineasIngredientes().get(0).getCantidadGramos());
        }

        @Test
        @DisplayName("CP16 [IA] Tras eliminar un ingrediente del bol lleno se libera hueco para otro")
        void eliminarLiberaHueco() {
            llenarCon(8);
            Ingrediente primero = bol.getLineasIngredientes().get(0).getIngrediente();
            assertTrue(bol.eliminarIngrediente(primero));
            assertDoesNotThrow(() -> bol.agregarIngrediente(pollo, 100));
            assertEquals(8, bol.getLineasIngredientes().size());
        }
    }
}
