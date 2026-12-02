package com.eatfit.model;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Modela un alimento o ingrediente individual del catálogo con sus valores de referencia
 * nutricional por cada 100 gramos, precio, existencias en almacén y alérgenos asociados.
 */
public class Ingrediente {

    private int idIngrediente;
    private String nombre;
    private String categoria;
    private double calorias100g;
    private double proteinas100g;
    private double carbohidratos100g;
    private double grasas100g;
    private double precio100g;
    private int stockDisponibleG;
    private boolean activo;
    private List<Alergeno> alergenos;

    /** Crea un ingrediente vacío, activo y sin alérgenos. */
    public Ingrediente() {
        this.alergenos = new ArrayList<>();
        this.activo = true;
    }

    /**
     * Crea un ingrediente con todos sus datos (se usa al leerlo de la base de datos o al editarlo).
     *
     * @param idIngrediente     identificador
     * @param nombre            nombre
     * @param categoria         Base, Proteína, Vegetal, Topping o Salsa
     * @param calorias100g      kcal por 100 g
     * @param proteinas100g     proteínas por 100 g
     * @param carbohidratos100g carbohidratos por 100 g
     * @param grasas100g        grasas por 100 g
     * @param precio100g        precio por 100 g en euros
     * @param stockDisponibleG  stock en gramos
     * @param activo            si está activo en carta
     */
    public Ingrediente(int idIngrediente, String nombre, String categoria, double calorias100g,
                       double proteinas100g, double carbohidratos100g, double grasas100g,
                       double precio100g, int stockDisponibleG, boolean activo) {
        this.idIngrediente = idIngrediente;
        this.nombre = nombre;
        this.categoria = categoria;
        this.calorias100g = calorias100g;
        this.proteinas100g = proteinas100g;
        this.carbohidratos100g = carbohidratos100g;
        this.grasas100g = grasas100g;
        this.precio100g = precio100g;
        this.stockDisponibleG = stockDisponibleG;
        this.activo = activo;
        this.alergenos = new ArrayList<>();
    }

    /**
     * Crea un ingrediente nuevo, todavía sin identificador (id = 0).
     *
     * @param nombre            nombre
     * @param categoria         Base, Proteína, Vegetal, Topping o Salsa
     * @param calorias100g      kcal por 100 g
     * @param proteinas100g     proteínas por 100 g
     * @param carbohidratos100g carbohidratos por 100 g
     * @param grasas100g        grasas por 100 g
     * @param precio100g        precio por 100 g en euros
     * @param stockDisponibleG  stock en gramos
     * @param activo            si está activo en carta
     */
    public Ingrediente(String nombre, String categoria, double calorias100g,
                       double proteinas100g, double carbohidratos100g, double grasas100g,
                       double precio100g, int stockDisponibleG, boolean activo) {
        this(0, nombre, categoria, calorias100g, proteinas100g, carbohidratos100g, grasas100g, precio100g, stockDisponibleG, activo);
    }

    /**
     * Valida si existe inventario suficiente para servir la cantidad requerida en gramos (RN-03).
     *
     * @param gramos Cantidad solicitada en gramos
     * @return {@code true} si el ingrediente está activo, la cantidad es positiva y hay stock suficiente; {@code false} en caso contrario.
     */
    public boolean tieneStockSuficiente(int gramos) {
        return this.activo && gramos > 0 && this.stockDisponibleG >= gramos;
    }

    /** @return identificador del ingrediente en la base de datos */
    public int getIdIngrediente() {
        return idIngrediente;
    }

    /** @param idIngrediente identificador del ingrediente en la base de datos */
    public void setIdIngrediente(int idIngrediente) {
        this.idIngrediente = idIngrediente;
    }

    /** @return nombre del ingrediente */
    public String getNombre() {
        return nombre;
    }

    /** @param nombre nombre del ingrediente */
    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    /** @return categoría: Base, Proteína, Vegetal, Topping o Salsa */
    public String getCategoria() {
        return categoria;
    }

    /** @param categoria categoría: Base, Proteína, Vegetal, Topping o Salsa */
    public void setCategoria(String categoria) {
        this.categoria = categoria;
    }

    /** @return kilocalorías por cada 100 g */
    public double getCalorias100g() {
        return calorias100g;
    }

    /** @param calorias100g kilocalorías por cada 100 g */
    public void setCalorias100g(double calorias100g) {
        this.calorias100g = calorias100g;
    }

    /** @return gramos de proteína por cada 100 g */
    public double getProteinas100g() {
        return proteinas100g;
    }

    /** @param proteinas100g gramos de proteína por cada 100 g */
    public void setProteinas100g(double proteinas100g) {
        this.proteinas100g = proteinas100g;
    }

    /** @return gramos de carbohidratos por cada 100 g */
    public double getCarbohidratos100g() {
        return carbohidratos100g;
    }

    /** @param carbohidratos100g gramos de carbohidratos por cada 100 g */
    public void setCarbohidratos100g(double carbohidratos100g) {
        this.carbohidratos100g = carbohidratos100g;
    }

    /** @return gramos de grasa por cada 100 g */
    public double getGrasas100g() {
        return grasas100g;
    }

    /** @param grasas100g gramos de grasa por cada 100 g */
    public void setGrasas100g(double grasas100g) {
        this.grasas100g = grasas100g;
    }

    /** @return precio en euros por cada 100 g */
    public double getPrecio100g() {
        return precio100g;
    }

    /** @param precio100g precio en euros por cada 100 g */
    public void setPrecio100g(double precio100g) {
        this.precio100g = precio100g;
    }

    /** @return existencias en almacén, en gramos */
    public int getStockDisponibleG() {
        return stockDisponibleG;
    }

    /** @param stockDisponibleG existencias en almacén, en gramos */
    public void setStockDisponibleG(int stockDisponibleG) {
        this.stockDisponibleG = stockDisponibleG;
    }

    /** @return si el ingrediente está activo en carta (los desactivados no se pueden pedir) */
    public boolean isActivo() {
        return activo;
    }

    /** @param activo si el ingrediente está activo en carta (los desactivados no se pueden pedir) */
    public void setActivo(boolean activo) {
        this.activo = activo;
    }

    /** @return alérgenos que contiene el ingrediente */
    public List<Alergeno> getAlergenos() {
        return alergenos;
    }

    /** @param alergenos alérgenos que contiene el ingrediente */
    public void setAlergenos(List<Alergeno> alergenos) {
        this.alergenos = (alergenos != null) ? alergenos : new ArrayList<>();
    }

    /**
     * Añade un alérgeno al ingrediente si no lo tenía ya.
     *
     * @param alergeno alérgeno a añadir (se ignora si es {@code null})
     */
    public void agregarAlergeno(Alergeno alergeno) {
        if (alergeno != null && !this.alergenos.contains(alergeno)) {
            this.alergenos.add(alergeno);
        }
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
        Ingrediente that = (Ingrediente) o;
        return idIngrediente == that.idIngrediente;
    }

    /** @return hash coherente con {@link #equals(Object)} */
    @Override
    public int hashCode() {
        return Objects.hash(idIngrediente);
    }

    /** @return texto resumen del objeto, útil para logs y depuración */
    @Override
    public String toString() {
        return "Ingrediente{" +
                "idIngrediente=" + idIngrediente +
                ", nombre='" + nombre + '\'' +
                ", categoria='" + categoria + '\'' +
                ", calorias100g=" + calorias100g +
                ", precio100g=" + precio100g +
                ", stockDisponibleG=" + stockDisponibleG +
                ", activo=" + activo +
                '}';
    }
}
