package com.eatfit.service;

import com.eatfit.model.BolPersonalizado;
import com.eatfit.model.LineaBol;
import com.eatfit.model.PlatoFijo;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Motor numérico desacoplado encargado del recálculo dinámico en tiempo real (<= 200ms)
 * de calorías y macronutrientes proporcionales (RN-04, RNF-03) y detección de volumen elevado (CL-07).
 */
public class CalculadoraNutricionalService {

    /**
     * Peso total de un bol a partir del cual se muestra el aviso de volumen elevado, en gramos (CL-07).
     */
    public static final double UMBRAL_PESO_ELEVADO_G = 1000.0;
    /** Calorías de un bol a partir de las cuales se muestra el aviso de volumen elevado (CL-07). */
    public static final double UMBRAL_CALORIAS_ELEVADAS = 1500.0;

    /**
     * Calcula el valor proporcional de un nutriente según la cantidad en gramos:
     * (gramos / 100.0) * valor100g (RN-04).
     */
    public double calcularNutrienteProporcional(double valor100g, int gramos) {
        if (gramos <= 0 || valor100g <= 0) {
            return 0.0;
        }
        return (gramos / 100.0) * valor100g;
    }

    /**
     * Obtiene las calorías totales acumuladas de un bol personalizado.
     */
    public double calcularCaloriasTotales(BolPersonalizado bol) {
        return (bol != null) ? bol.getCaloriasTotales() : 0.0;
    }

    /**
     * Obtiene las calorías totales acumuladas de un plato fijo de la carta.
     */
    public double calcularCaloriasTotales(PlatoFijo plato) {
        return (plato != null) ? plato.getCaloriasTotales() : 0.0;
    }

    /**
     * Calcula el mapa consolidado de macronutrientes y calorías para un bol personalizado.
     * Claves: "calorias", "proteinas", "carbohidratos", "grasas".
     *
     * @param bol Bol personalizado
     * @return Mapa con los totales acumulados en gramos y calorías
     */
    public Map<String, Double> calcularResumenMacros(BolPersonalizado bol) {
        Map<String, Double> resumen = new LinkedHashMap<>();
        if (bol == null) {
            resumen.put("calorias", 0.0);
            resumen.put("proteinas", 0.0);
            resumen.put("carbohidratos", 0.0);
            resumen.put("grasas", 0.0);
            return resumen;
        }

        resumen.put("calorias", bol.getCaloriasTotales());
        resumen.put("proteinas", bol.getProteinasTotales());
        resumen.put("carbohidratos", bol.getCarbohidratosTotales());
        resumen.put("grasas", bol.getGrasasTotales());
        return resumen;
    }

    /**
     * Calcula el mapa consolidado de macronutrientes y calorías para un plato fijo de la carta.
     * Claves: "calorias", "proteinas", "carbohidratos", "grasas".
     *
     * @param plato Plato fijo
     * @return Mapa con los totales acumulados en gramos y calorías
     */
    public Map<String, Double> calcularResumenMacros(PlatoFijo plato) {
        Map<String, Double> resumen = new LinkedHashMap<>();
        if (plato == null) {
            resumen.put("calorias", 0.0);
            resumen.put("proteinas", 0.0);
            resumen.put("carbohidratos", 0.0);
            resumen.put("grasas", 0.0);
            return resumen;
        }

        resumen.put("calorias", plato.getCaloriasTotales());
        resumen.put("proteinas", plato.getProteinasTotales());
        resumen.put("carbohidratos", plato.getCarbohidratosTotales());
        resumen.put("grasas", plato.getGrasasTotales());
        return resumen;
    }

    /**
     * Evalúa si un bol personalizado supera el umbral de volumen elevado (peso total > 1000g o calorías > 1500 kcal).
     * Permite a la interfaz emitir la advertencia informativa de CL-07 antes de enviar el pedido.
     *
     * @param bol Bol personalizado a evaluar
     * @return {@code true} si excede 1000g o 1500 kcal
     */
    public boolean superaUmbralVolumenElevado(BolPersonalizado bol) {
        if (bol == null || bol.getLineasIngredientes() == null) {
            return false;
        }

        int pesoTotalGramos = 0;
        for (LineaBol lb : bol.getLineasIngredientes()) {
            pesoTotalGramos += lb.getCantidadGramos();
        }

        double calorias = bol.getCaloriasTotales();
        return pesoTotalGramos > UMBRAL_PESO_ELEVADO_G || calorias > UMBRAL_CALORIAS_ELEVADAS;
    }
}
