package com.eatfit.controller;

import com.eatfit.model.Alergeno;
import com.eatfit.model.BolPersonalizado;
import com.eatfit.model.Ingrediente;
import com.eatfit.service.CalculadoraNutricionalService;
import com.eatfit.service.CatalogoService;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Controlador para la pantalla del diseñador de boles personalizados (P04 / CU-02, CU-03).
 * Gestiona la selección interactiva de ingredientes por pestañas, pesaje exacto (RN-02),
 * límite de 8 ingredientes (RN-01), recálculo dinámico en tiempo real (RN-04, RNF-03)
 * y advertencias preventivas de volumen elevado (CL-07) y alérgenos (RN-05).
 */
public class BolBuilderController {

    private final CatalogoService catalogoService;
    private final CalculadoraNutricionalService calculadoraNutricionalService;

    private BolPersonalizado bolEnCurso;

    /** Crea el controlador con los servicios reales y un bol vacío. */
    public BolBuilderController() {
        this(new CatalogoService(), new CalculadoraNutricionalService());
    }

    /**
     * Crea el controlador recibiendo sus servicios (inyección de dependencias).
     *
     * @param catalogoService               servicio de ingredientes
     * @param calculadoraNutricionalService servicio de cálculo nutricional
     */
    public BolBuilderController(CatalogoService catalogoService, CalculadoraNutricionalService calculadoraNutricionalService) {
        this.catalogoService = (catalogoService != null) ? catalogoService : new CatalogoService();
        this.calculadoraNutricionalService = (calculadoraNutricionalService != null) ? calculadoraNutricionalService : new CalculadoraNutricionalService();
        iniciarNuevoBol();
    }

    /**
     * Verifica si el creador de boles puede operar con normalidad (CL-08).
     * Si hay más de 10 ingredientes agotados en el almacén, se inhabilita para reposición de stock.
     */
    public boolean isCreadorOperativo() {
        return catalogoService.isCreadorBolesOperativo();
    }

    /**
     * Organiza los ingredientes activos en un mapa indexado por categorías ordenadas:
     * "Base", "Proteína", "Vegetal", "Topping", "Salsa" (CU-02).
     *
     * @return Mapa de categoría -> lista de ingredientes activos
     */
    public Map<String, List<Ingrediente>> obtenerIngredientesAgrupadosPorCategoria() {
        Map<String, List<Ingrediente>> agrupados = new LinkedHashMap<>();
        agrupados.put("Base", new ArrayList<>());
        agrupados.put("Proteína", new ArrayList<>());
        agrupados.put("Vegetal", new ArrayList<>());
        agrupados.put("Topping", new ArrayList<>());
        agrupados.put("Salsa", new ArrayList<>());

        List<Ingrediente> activos = catalogoService.obtenerIngredientesActivos();
        for (Ingrediente ing : activos) {
            String cat = ing.getCategoria();
            if (agrupados.containsKey(cat)) {
                agrupados.get(cat).add(ing);
            } else {
                agrupados.computeIfAbsent(cat, k -> new ArrayList<>()).add(ing);
            }
        }
        return agrupados;
    }

    /**
     * Inicializa o reinicia el bol en curso a un estado vacío.
     */
    public void iniciarNuevoBol() {
        this.bolEnCurso = new BolPersonalizado();
    }

    /**
     * Añade o actualiza la cantidad en gramos de un ingrediente en el bol en curso.
     * Valida existencias en almacén (RN-03), límite de 8 ingredientes (RN-01) y pesaje en rango [1, 500] (RN-02).
     *
     * @param ing Ingrediente a añadir o actualizar
     * @param gramos Cantidad en gramos
     * @throws IllegalStateException Si el ingrediente no tiene stock (RN-03) o se supera el límite de 8 ingredientes (RN-01)
     * @throws IllegalArgumentException Si el pesaje no está entre 1g y 500g (RN-02, CL-01)
     */
    public void agregarOActualizarIngrediente(Ingrediente ing, int gramos) {
        if (ing == null) {
            throw new IllegalArgumentException("El ingrediente no puede ser nulo.");
        }
        if (!ing.tieneStockSuficiente(gramos)) {
            throw new IllegalStateException("Stock insuficiente para '" + ing.getNombre() + "'.");
        }

        // Lanza IllegalArgumentException (RN-02) o IllegalStateException (RN-01) si corresponde
        bolEnCurso.agregarIngrediente(ing, gramos);
    }

    /**
     * Elimina un ingrediente del bol en curso (FA-01 de CU-02).
     *
     * @param ing Ingrediente a retirar
     * @return {@code true} si fue eliminado, {@code false} si no formaba parte del bol
     */
    public boolean eliminarIngrediente(Ingrediente ing) {
        return bolEnCurso.eliminarIngrediente(ing);
    }

    /**
     * Obtiene el resumen consolidado de calorías y macronutrientes calculados en tiempo real (RN-04, RNF-03).
     * Claves: "calorias", "proteinas", "carbohidratos", "grasas".
     */
    public Map<String, Double> obtenerResumenNutricionalActual() {
        return calculadoraNutricionalService.calcularResumenMacros(bolEnCurso);
    }

    /**
     * Evalúa si el bol en curso supera los umbrales de volumen elevado (>1000g o >1500 kcal, CL-07).
     */
    public boolean superaUmbralVolumenElevado() {
        return calculadoraNutricionalService.superaUmbralVolumenElevado(bolEnCurso);
    }

    /**
     * Obtiene el conjunto de alérgenos heredados de todos los ingredientes activos del bol en curso (RN-05).
     */
    public Set<Alergeno> obtenerAlergenosActuales() {
        return bolEnCurso.getAlergenosAcumulados();
    }

    /** @return bol que el cliente está montando ahora en P04 */
    public BolPersonalizado getBolEnCurso() {
        return bolEnCurso;
    }

    /** @return precio del bol en curso en euros (incluye el recipiente) */
    public double getPrecioActual() {
        return (bolEnCurso != null) ? bolEnCurso.getPrecioTotal() : BolPersonalizado.PRECIO_BASE_RECIPIENTE;
    }

    /** @return kilocalorías del bol en curso */
    public double getCaloriasActuales() {
        return (bolEnCurso != null) ? bolEnCurso.getCaloriasTotales() : 0.0;
    }

    /** @return número de ingredientes distintos del bol en curso (máximo 8) */
    public int getCantidadIngredientesActuales() {
        return (bolEnCurso != null && bolEnCurso.getLineasIngredientes() != null)
                ? bolEnCurso.getLineasIngredientes().size() : 0;
    }
}
