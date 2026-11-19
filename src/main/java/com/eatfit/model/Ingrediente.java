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

    public Ingrediente() {
        this.alergenos = new ArrayList<>();
        this.activo = true;
    }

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

    public int getIdIngrediente() {
        return idIngrediente;
    }

    public void setIdIngrediente(int idIngrediente) {
        this.idIngrediente = idIngrediente;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getCategoria() {
        return categoria;
    }

    public void setCategoria(String categoria) {
        this.categoria = categoria;
    }

    public double getCalorias100g() {
        return calorias100g;
    }

    public void setCalorias100g(double calorias100g) {
        this.calorias100g = calorias100g;
    }

    public double getProteinas100g() {
        return proteinas100g;
    }

    public void setProteinas100g(double proteinas100g) {
        this.proteinas100g = proteinas100g;
    }

    public double getCarbohidratos100g() {
        return carbohidratos100g;
    }

    public void setCarbohidratos100g(double carbohidratos100g) {
        this.carbohidratos100g = carbohidratos100g;
    }

    public double getGrasas100g() {
        return grasas100g;
    }

    public void setGrasas100g(double grasas100g) {
        this.grasas100g = grasas100g;
    }

    public double getPrecio100g() {
        return precio100g;
    }

    public void setPrecio100g(double precio100g) {
        this.precio100g = precio100g;
    }

    public int getStockDisponibleG() {
        return stockDisponibleG;
    }

    public void setStockDisponibleG(int stockDisponibleG) {
        this.stockDisponibleG = stockDisponibleG;
    }

    public boolean isActivo() {
        return activo;
    }

    public void setActivo(boolean activo) {
        this.activo = activo;
    }

    public List<Alergeno> getAlergenos() {
        return alergenos;
    }

    public void setAlergenos(List<Alergeno> alergenos) {
        this.alergenos = (alergenos != null) ? alergenos : new ArrayList<>();
    }

    public void agregarAlergeno(Alergeno alergeno) {
        if (alergeno != null && !this.alergenos.contains(alergeno)) {
            this.alergenos.add(alergeno);
        }
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Ingrediente that = (Ingrediente) o;
        return idIngrediente == that.idIngrediente;
    }

    @Override
    public int hashCode() {
        return Objects.hash(idIngrediente);
    }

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
