package com.eatfit.model;

import java.util.Objects;

/**
 * Clase de asociación que vincula un {@link Ingrediente} específico con la cantidad
 * exacta en gramos (g) seleccionada por el cliente dentro de un bol personalizado o receta base.
 * Aplica el cálculo proporcional lineal de nutrientes y precio según RN-02 y RN-04.
 */
public class LineaBol {

    private Ingrediente ingrediente;
    private int cantidadGramos;

    /** Crea una línea vacía. */
    public LineaBol() {
    }

    /**
     * Crea una línea con un ingrediente y sus gramos (valida el rango 1–500 g).
     *
     * @param ingrediente    ingrediente
     * @param cantidadGramos gramos
     * @throws IllegalArgumentException si los gramos no están entre 1 y 500
     */
    public LineaBol(Ingrediente ingrediente, int cantidadGramos) {
        setIngrediente(ingrediente);
        setCantidadGramos(cantidadGramos);
    }

    /**
     * Valida y establece la cantidad en gramos del ingrediente respetando RN-02 (entre 1g y 500g).
     *
     * @param cantidadGramos Peso en gramos
     * @throws IllegalArgumentException Si la cantidad es menor a 1g o superior a 500g
     */
    public void setCantidadGramos(int cantidadGramos) {
        if (cantidadGramos < 1 || cantidadGramos > 500) {
            throw new IllegalArgumentException("La cantidad de ingrediente debe estar entre 1g y 500g (RN-02). Valor recibido: " + cantidadGramos);
        }
        this.cantidadGramos = cantidadGramos;
    }

    /** @return gramos del ingrediente en esta línea (entre 1 y 500) */
    public int getCantidadGramos() {
        return cantidadGramos;
    }

    /** @return ingrediente de esta línea */
    public Ingrediente getIngrediente() {
        return ingrediente;
    }

    /** @param ingrediente ingrediente de esta línea */
    public void setIngrediente(Ingrediente ingrediente) {
        if (ingrediente == null) {
            throw new IllegalArgumentException("El ingrediente asociado no puede ser nulo.");
        }
        this.ingrediente = ingrediente;
    }

    /**
     * Calcula las calorías aportadas según los gramos seleccionados (RN-04).
     */
    public double calcularCalorias() {
        if (ingrediente == null) return 0.0;
        return (cantidadGramos / 100.0) * ingrediente.getCalorias100g();
    }

    /**
     * Calcula las proteínas (g) aportadas según los gramos seleccionados (RN-04).
     */
    public double calcularProteinas() {
        if (ingrediente == null) return 0.0;
        return (cantidadGramos / 100.0) * ingrediente.getProteinas100g();
    }

    /**
     * Calcula los carbohidratos (g) aportados según los gramos seleccionados (RN-04).
     */
    public double calcularCarbohidratos() {
        if (ingrediente == null) return 0.0;
        return (cantidadGramos / 100.0) * ingrediente.getCarbohidratos100g();
    }

    /**
     * Calcula las grasas (g) aportadas según los gramos seleccionados (RN-04).
     */
    public double calcularGrasas() {
        if (ingrediente == null) return 0.0;
        return (cantidadGramos / 100.0) * ingrediente.getGrasas100g();
    }

    /**
     * Calcula el coste monetario (€) aportado según los gramos seleccionados (RN-04).
     */
    public double calcularPrecio() {
        if (ingrediente == null) return 0.0;
        return (cantidadGramos / 100.0) * ingrediente.getPrecio100g();
    }

    /**
     * Compara por identificador de base de datos.
     *
     * @param o objeto a comparar
     * @return {@code true} si representan el mismo registro
     */
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        LineaBol lineaBol = (LineaBol) o;
        return Objects.equals(ingrediente, lineaBol.ingrediente);
    }

    /** @return hash coherente con {@link #equals(Object)} */
    @Override
    public int hashCode() {
        return Objects.hash(ingrediente);
    }

    /** @return texto resumen del objeto, útil para logs y depuración */
    @Override
    public String toString() {
        return "LineaBol{" +
                "ingrediente=" + (ingrediente != null ? ingrediente.getNombre() : "null") +
                ", cantidadGramos=" + cantidadGramos + "g" +
                ", calorias=" + String.format("%.1f", calcularCalorias()) + "kcal" +
                ", precio=" + String.format("%.2f", calcularPrecio()) + "€" +
                '}';
    }
}
