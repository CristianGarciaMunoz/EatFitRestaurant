package com.eatfit.model;

import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;

/**
 * Representa una receta a medida diseñada por el cliente en la tablet kiosco.
 * Contiene hasta 8 ingredientes con su pesaje exacto (RN-01, RN-02) y calcula
 * el precio total incorporando el precio base del recipiente (RN-09).
 */
public class BolPersonalizado {

    /** Precio fijo del recipiente que se suma a cada bol, en euros (RN-09). */
    public static final double PRECIO_BASE_RECIPIENTE = 2.50;
    /** Número máximo de ingredientes distintos en un bol (RN-01). */
    public static final int MAX_INGREDIENTES = 8;

    private int idBol;
    private List<LineaBol> lineasIngredientes;
    private Timestamp fechaCreacion;

    /** Crea un bol vacío con la fecha y hora actuales. */
    public BolPersonalizado() {
        this.lineasIngredientes = new ArrayList<>();
        this.fechaCreacion = new Timestamp(System.currentTimeMillis());
    }

    /**
     * Crea un bol con los datos leídos de la base de datos.
     *
     * @param idBol         identificador del bol
     * @param fechaCreacion fecha de creación; si es {@code null} se usa la actual
     */
    public BolPersonalizado(int idBol, Timestamp fechaCreacion) {
        this.idBol = idBol;
        this.lineasIngredientes = new ArrayList<>();
        this.fechaCreacion = (fechaCreacion != null) ? fechaCreacion : new Timestamp(System.currentTimeMillis());
    }

    /**
     * Añade un ingrediente al bol o actualiza su gramaje si ya estaba presente.
     * Valida el límite de 8 ingredientes distintos (RN-01) y el rango de 1g a 500g (RN-02).
     *
     * @param ing Ingrediente a añadir
     * @param gramos Cantidad en gramos (1..500)
     * @throws IllegalArgumentException si el ingrediente es nulo o los gramos están fuera de rango
     * @throws IllegalStateException si se intenta añadir un 9.º ingrediente distinto (RN-01)
     */
    public void agregarIngrediente(Ingrediente ing, int gramos) {
        if (ing == null) {
            throw new IllegalArgumentException("El ingrediente no puede ser nulo.");
        }

        // Buscar si ya existe en el bol
        for (LineaBol linea : lineasIngredientes) {
            if (linea.getIngrediente().equals(ing)) {
                linea.setCantidadGramos(gramos); // Valida 1..500g (RN-02)
                return;
            }
        }

        // Si es nuevo ingrediente, comprobar límite de 8 ingredientes (RN-01)
        if (lineasIngredientes.size() >= MAX_INGREDIENTES) {
            throw new IllegalStateException("Has alcanzado el límite máximo de " + MAX_INGREDIENTES + " ingredientes por bol (RN-01).");
        }

        lineasIngredientes.add(new LineaBol(ing, gramos));
    }

    /**
     * Elimina un ingrediente del bol personalizado si está presente.
     *
     * @param ing Ingrediente a remover
     * @return {@code true} si fue eliminado, {@code false} si no existía en el bol
     */
    public boolean eliminarIngrediente(Ingrediente ing) {
        if (ing == null) return false;
        return lineasIngredientes.removeIf(linea -> linea.getIngrediente().equals(ing));
    }

    /**
     * Calcula la suma total de calorías aportadas por todos los ingredientes del bol (RN-04).
     */
    public double getCaloriasTotales() {
        double total = 0.0;
        for (LineaBol linea : lineasIngredientes) {
            total += linea.calcularCalorias();
        }
        return total;
    }

    /**
     * Calcula la suma total de proteínas (g) del bol (RN-04).
     */
    public double getProteinasTotales() {
        double total = 0.0;
        for (LineaBol linea : lineasIngredientes) {
            total += linea.calcularProteinas();
        }
        return total;
    }

    /**
     * Calcula la suma total de carbohidratos (g) del bol (RN-04).
     */
    public double getCarbohidratosTotales() {
        double total = 0.0;
        for (LineaBol linea : lineasIngredientes) {
            total += linea.calcularCarbohidratos();
        }
        return total;
    }

    /**
     * Calcula la suma total de grasas (g) del bol (RN-04).
     */
    public double getGrasasTotales() {
        double total = 0.0;
        for (LineaBol linea : lineasIngredientes) {
            total += linea.calcularGrasas();
        }
        return total;
    }

    /**
     * Calcula el importe monetario final del bol: precio base del recipiente + sumatorio de ingredientes (RN-09).
     */
    public double getPrecioTotal() {
        double total = PRECIO_BASE_RECIPIENTE;
        for (LineaBol linea : lineasIngredientes) {
            total += linea.calcularPrecio();
        }
        return total;
    }

    /**
     * Retorna la colección consolidada de alérgenos sin duplicados presentes en cualquiera
     * de los ingredientes que componen el bol (RN-05).
     */
    public Set<Alergeno> getAlergenosAcumulados() {
        Set<Alergeno> alergenos = new LinkedHashSet<>();
        for (LineaBol linea : lineasIngredientes) {
            if (linea.getIngrediente() != null && linea.getIngrediente().getAlergenos() != null) {
                alergenos.addAll(linea.getIngrediente().getAlergenos());
            }
        }
        return alergenos;
    }

    /** @return identificador del bol en la base de datos (0 si aún no se ha guardado) */
    public int getIdBol() {
        return idBol;
    }

    /** @param idBol identificador del bol en la base de datos (0 si aún no se ha guardado) */
    public void setIdBol(int idBol) {
        this.idBol = idBol;
    }

    /** @return líneas del bol: cada una es un ingrediente con sus gramos */
    public List<LineaBol> getLineasIngredientes() {
        return lineasIngredientes;
    }

    /** @param lineasIngredientes líneas del bol: cada una es un ingrediente con sus gramos */
    public void setLineasIngredientes(List<LineaBol> lineasIngredientes) {
        this.lineasIngredientes = (lineasIngredientes != null) ? lineasIngredientes : new ArrayList<>();
    }

    /** @return fecha y hora en que se creó el bol */
    public Timestamp getFechaCreacion() {
        return fechaCreacion;
    }

    /** @param fechaCreacion fecha y hora en que se creó el bol */
    public void setFechaCreacion(Timestamp fechaCreacion) {
        this.fechaCreacion = fechaCreacion;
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
        BolPersonalizado that = (BolPersonalizado) o;
        return idBol == that.idBol;
    }

    /** @return hash coherente con {@link #equals(Object)} */
    @Override
    public int hashCode() {
        return Objects.hash(idBol);
    }

    /** @return texto resumen del objeto, útil para logs y depuración */
    @Override
    public String toString() {
        return "BolPersonalizado{" +
                "idBol=" + idBol +
                ", numIngredientes=" + lineasIngredientes.size() +
                ", calorias=" + String.format("%.1f", getCaloriasTotales()) + "kcal" +
                ", precio=" + String.format("%.2f", getPrecioTotal()) + "€" +
                '}';
    }
}
