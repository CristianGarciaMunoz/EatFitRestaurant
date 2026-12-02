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
 *
 * <p>La disponibilidad real de un plato combina dos condiciones:</p>
 * <ul>
 *   <li>{@link #isDisponible()}: interruptor manual que controla el administrador.</li>
 *   <li>{@link #tieneStockParaPrepararse()}: se calcula en el momento a partir del stock
 *       de sus ingredientes. Si a alguno le falta stock (por ejemplo 0 g), el plato deja de
 *       poder pedirse automáticamente y vuelve a estar disponible al reponerlo.</li>
 * </ul>
 * <p>{@link #isDisponibleParaPedir()} une ambas y es la que usan la carta, la IA y las comandas.</p>
 */
public class PlatoFijo {

    /** Identificador del plato en la tabla {@code platos_fijos}. */
    private int idPlatoFijo;
    /** Nombre comercial del plato. */
    private String nombre;
    /** Descripción que se muestra en la tarjeta de la carta. */
    private String descripcion;
    /** Precio de venta del plato en euros. */
    private double precioBase;
    /** Interruptor manual de disponibilidad que gestiona el administrador. */
    private boolean disponible;
    /** Receta del plato: cada línea es un ingrediente con sus gramos. */
    private List<LineaBol> ingredientesBase;

    /** Crea un plato vacío, disponible y sin ingredientes. */
    public PlatoFijo() {
        this.ingredientesBase = new ArrayList<>();
        this.disponible = true;
    }

    /**
     * Crea un plato con todos sus datos (se usa al leerlo de la base de datos o al editarlo).
     *
     * @param idPlatoFijo identificador en la base de datos
     * @param nombre      nombre del plato
     * @param descripcion descripción para la carta
     * @param precioBase  precio en euros
     * @param disponible  interruptor manual de disponibilidad
     */
    public PlatoFijo(int idPlatoFijo, String nombre, String descripcion, double precioBase, boolean disponible) {
        this.idPlatoFijo = idPlatoFijo;
        this.nombre = nombre;
        this.descripcion = descripcion;
        this.precioBase = precioBase;
        this.disponible = disponible;
        this.ingredientesBase = new ArrayList<>();
    }

    /**
     * Crea un plato nuevo que todavía no existe en la base de datos (id = 0).
     *
     * @param nombre      nombre del plato
     * @param descripcion descripción para la carta
     * @param precioBase  precio en euros
     * @param disponible  interruptor manual de disponibilidad
     */
    public PlatoFijo(String nombre, String descripcion, double precioBase, boolean disponible) {
        this(0, nombre, descripcion, precioBase, disponible);
    }

    /**
     * Añade un ingrediente base con su pesaje a la receta del plato fijo.
     * Se ignora si el ingrediente es nulo o la cantidad no es positiva.
     *
     * @param ingrediente        ingrediente de la receta
     * @param cantidadGramosBase gramos de ese ingrediente en una ración
     */
    public void agregarIngredienteBase(Ingrediente ingrediente, int cantidadGramosBase) {
        if (ingrediente != null && cantidadGramosBase > 0) {
            this.ingredientesBase.add(new LineaBol(ingrediente, cantidadGramosBase));
        }
    }

    /**
     * Comprueba si hay stock para preparar una ración del plato (RN-03).
     * Recorre la receta y exige que cada ingrediente esté activo y tenga en almacén
     * al menos los gramos que pide la receta ({@link Ingrediente#tieneStockSuficiente(int)}).
     * Un ingrediente con 0 g de stock hace que el plato no pueda prepararse.
     *
     * @return {@code true} si todos los ingredientes tienen stock suficiente;
     *         {@code false} si falta alguno o el plato no tiene receta
     */
    public boolean tieneStockParaPrepararse() {
        if (ingredientesBase == null || ingredientesBase.isEmpty()) {
            return false;
        }
        for (LineaBol linea : ingredientesBase) {
            Ingrediente ing = linea.getIngrediente();
            if (ing == null || !ing.tieneStockSuficiente(linea.getCantidadGramos())) {
                return false;
            }
        }
        return true;
    }

    /**
     * Disponibilidad efectiva del plato: el administrador lo tiene activo en carta
     * <b>y</b> hay stock de todos sus ingredientes. Es el criterio que usan la carta (P03),
     * las sugerencias y el asistente IA (P05) y la validación de comandas.
     *
     * @return {@code true} si el cliente puede pedir el plato ahora mismo
     */
    public boolean isDisponibleParaPedir() {
        return disponible && tieneStockParaPrepararse();
    }

    /**
     * Lista los ingredientes de la receta que no tienen stock suficiente (o están desactivados).
     * Sirve para explicar al administrador por qué un plato aparece como agotado.
     *
     * @return nombres de los ingredientes que faltan; lista vacía si no falta ninguno
     */
    public List<String> getIngredientesSinStock() {
        List<String> faltan = new ArrayList<>();
        if (ingredientesBase == null) {
            return faltan;
        }
        for (LineaBol linea : ingredientesBase) {
            Ingrediente ing = linea.getIngrediente();
            if (ing != null && !ing.tieneStockSuficiente(linea.getCantidadGramos())) {
                faltan.add(ing.getNombre());
            }
        }
        return faltan;
    }

    /**
     * Calcula las calorías totales acumuladas en la receta del plato fijo (RF-08).
     *
     * @return kilocalorías de una ración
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
     *
     * @return gramos de proteína de una ración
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
     *
     * @return gramos de carbohidratos de una ración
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
     *
     * @return gramos de grasa de una ración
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
     *
     * @return alérgenos del plato en el orden en que aparecen en la receta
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

    /** @return identificador del plato en la base de datos */
    public int getIdPlatoFijo() {
        return idPlatoFijo;
    }

    /** @param idPlatoFijo identificador del plato en la base de datos */
    public void setIdPlatoFijo(int idPlatoFijo) {
        this.idPlatoFijo = idPlatoFijo;
    }

    /** @return nombre del plato */
    public String getNombre() {
        return nombre;
    }

    /** @param nombre nombre del plato */
    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    /** @return descripción del plato para la carta */
    public String getDescripcion() {
        return descripcion;
    }

    /** @param descripcion descripción del plato para la carta */
    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    /** @return precio del plato en euros */
    public double getPrecioBase() {
        return precioBase;
    }

    /** @param precioBase precio del plato en euros */
    public void setPrecioBase(double precioBase) {
        this.precioBase = precioBase;
    }

    /**
     * Interruptor manual del administrador. No tiene en cuenta el stock:
     * para saber si se puede pedir usa {@link #isDisponibleParaPedir()}.
     *
     * @return {@code true} si el administrador tiene el plato activo en carta
     */
    public boolean isDisponible() {
        return disponible;
    }

    /** @param disponible activa o desactiva manualmente el plato en la carta */
    public void setDisponible(boolean disponible) {
        this.disponible = disponible;
    }

    /** @return receta del plato (ingredientes con sus gramos) */
    public List<LineaBol> getIngredientesBase() {
        return ingredientesBase;
    }

    /** @param ingredientesBase receta del plato; si es {@code null} se usa una lista vacía */
    public void setIngredientesBase(List<LineaBol> ingredientesBase) {
        this.ingredientesBase = (ingredientesBase != null) ? ingredientesBase : new ArrayList<>();
    }

    /** Dos platos son iguales si tienen el mismo identificador. */
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        PlatoFijo platoFijo = (PlatoFijo) o;
        return idPlatoFijo == platoFijo.idPlatoFijo;
    }

    /** @return hash basado en el identificador, coherente con {@link #equals(Object)} */
    @Override
    public int hashCode() {
        return Objects.hash(idPlatoFijo);
    }

    /** @return texto resumen del plato para depuración y logs */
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
