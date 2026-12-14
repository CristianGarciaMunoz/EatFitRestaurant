package com.eatfit.support;

import com.eatfit.model.Alergeno;
import com.eatfit.model.Ingrediente;
import com.eatfit.model.PlatoFijo;

/**
 * Datos de prueba reutilizables (fixtures) para los tests unitarios.
 * <p>
 * Los valores nutricionales son redondos a propósito para que los resultados
 * esperados se puedan calcular a mano en el informe de pruebas.
 */
public final class DatosPrueba {

    /** Alérgeno de ejemplo: gluten. */
    public static final Alergeno GLUTEN = new Alergeno(1, "Gluten", "Cereales con gluten");
    /** Alérgeno de ejemplo: sésamo. */
    public static final Alergeno SESAMO = new Alergeno(2, "Sésamo", "Semillas de sésamo");

    private DatosPrueba() {
    }

    /**
     * Crea un ingrediente activo con los datos indicados.
     *
     * @param id       identificador (define la igualdad entre ingredientes)
     * @param nombre   nombre visible
     * @param kcal100g calorías por 100 g
     * @param precio   precio por 100 g
     * @param stockG   stock disponible en gramos
     * @return ingrediente nuevo
     */
    public static Ingrediente ingrediente(int id, String nombre, double kcal100g, double precio, int stockG) {
        return new Ingrediente(id, nombre, "Base", kcal100g, 10, 10, 10, precio, stockG, true);
    }

    /** @return pechuga de pollo: 165 kcal, 31 g proteína, 0 g carbohidratos, 3.6 g grasas y 1,20 € por 100 g; 6000 g de stock */
    public static Ingrediente pollo() {
        return new Ingrediente(1, "Pechuga de Pollo", "Proteína", 165, 31, 0, 3.6, 1.20, 6000, true);
    }

    /** @return quinoa: 120 kcal, 4.4 g proteína, 21.3 g carbohidratos, 1.9 g grasas y 0,80 € por 100 g; 8000 g de stock */
    public static Ingrediente quinoa() {
        return new Ingrediente(2, "Quinoa", "Base", 120, 4.4, 21.3, 1.9, 0.80, 8000, true);
    }

    /**
     * Crea un plato fijo disponible en carta con una receta de pollo (140 g) y quinoa (150 g).
     *
     * @param pollo  ingrediente pollo a usar en la receta
     * @param quinoa ingrediente quinoa a usar en la receta
     * @return plato fijo de 9,50 €
     */
    public static PlatoFijo platoPolloQuinoa(Ingrediente pollo, Ingrediente quinoa) {
        PlatoFijo plato = new PlatoFijo(10, "Bol Pollo Quinoa", "Clásico", 9.50, true);
        plato.agregarIngredienteBase(pollo, 140);
        plato.agregarIngredienteBase(quinoa, 150);
        return plato;
    }
}
