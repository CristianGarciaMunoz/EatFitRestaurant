package com.eatfit.model;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;

/**
 * Modela un plato o combinación cerrada de la carta predefinida del restaurante
 * (boles especiales de la casa, ensaladas preparadas). Contiene sus ingredientes base
 * con su pesaje de referencia y calcula sus macros acumulados (RF-08, RN-05).
 */
public class PlatoFijo {

    private int idPlatoFijo;
    private String nombre;
    private String descripcion;
    private double precioBase;
    private boolean disponible;
    private List<LineaBol> ingredientesBase;

    public PlatoFijo() {
        this.ingredientesBase = new ArrayList<>();
        this.disponible = true;
    }

    public PlatoFijo(int idPlatoFijo, String nombre, String descripcion, double precioBase, boolean disponible) {
        this.idPlatoFijo = idPlatoFijo;
        this.nombre = nombre;
        this.descripcion = descripcion;
        this.precioBase = precioBase;
        this.disponible = disponible;
        this.ingredientesBase = new ArrayList<>();
    }

    public PlatoFijo(String nombre, String descripcion, double precioBase, boolean disponible) {
        this(0, nombre, descripcion, precioBase, disponible);
    }

    /**
     * Añade un ingrediente base con su pesaje a la receta del plato fijo.
     */
    public void agregarIngredienteBase(Ingrediente ingrediente, int cantidadGramosBase) {
        if (ingrediente != null && cantidadGramosBase > 0) {
            this.ingredientesBase.add(new LineaBol(ingrediente, cantidadGramosBase));
        }
    }

    /**
     * Calcula las calorías totales acumuladas en la receta del plato fijo (RF-08).
     */
    public double getCaloriasTotales() {
        double total = 0.0;
        for (LineaBol linea : ingredientesBase) {
            total += linea.calcularCalorias();
        }
        return total;
    }

    /**
     * Calcula las proteínas totales (g) de la receta (RF-08).
     */
    public double getProteinasTotales() {
        double total = 0.0;
        for (LineaBol linea : ingredientesBase) {
            total += linea.calcularProteinas();
        }
        return total;
    }

    /**
     * Calcula los carbohidratos totales (g) de la receta (RF-08).
     */
    public double getCarbohidratosTotales() {
        double total = 0.0;
        for (LineaBol linea : ingredientesBase) {
            total += linea.calcularCarbohidratos();
        }
        return total;
    }

    /**
     * Calcula las grasas totales (g) de la receta (RF-08).
     */
    public double getGrasasTotales() {
        double total = 0.0;
        for (LineaBol linea : ingredientesBase) {
            total += linea.calcularGrasas();
        }
        return total;
    }

    /**
     * Obtiene el conjunto sin duplicados de alérgenos heredados de sus ingredientes base (RN-05).
     */
    public Set<Alergeno> getAlergenosAcumulados() {
        Set<Alergeno> alergenos = new LinkedHashSet<>();
        for (LineaBol linea : ingredientesBase) {
            if (linea.getIngrediente() != null && linea.getIngrediente().getAlergenos() != null) {
                alergenos.addAll(linea.getIngrediente().getAlergenos());
            }
        }
        return alergenos;
    }

    public int getIdPlatoFijo() {
        return idPlatoFijo;
    }

    public void setIdPlatoFijo(int idPlatoFijo) {
        this.idPlatoFijo = idPlatoFijo;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    public double getPrecioBase() {
        return precioBase;
    }

    public void setPrecioBase(double precioBase) {
        this.precioBase = precioBase;
    }

    public boolean isDisponible() {
        return disponible;
    }

    public void setDisponible(boolean disponible) {
        this.disponible = disponible;
    }

    public List<LineaBol> getIngredientesBase() {
        return ingredientesBase;
    }

    public void setIngredientesBase(List<LineaBol> ingredientesBase) {
        this.ingredientesBase = (ingredientesBase != null) ? ingredientesBase : new ArrayList<>();
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        PlatoFijo platoFijo = (PlatoFijo) o;
        return idPlatoFijo == platoFijo.idPlatoFijo;
    }

    @Override
    public int hashCode() {
        return Objects.hash(idPlatoFijo);
    }

    @Override
    public String toString() {
        return "PlatoFijo{" +
                "idPlatoFijo=" + idPlatoFijo +
                ", nombre='" + nombre + '\'' +
                ", precioBase=" + precioBase + "€" +
                ", disponible=" + disponible +
                ", calorias=" + String.format("%.1f", getCaloriasTotales()) + "kcal" +
                '}';
    }
}
