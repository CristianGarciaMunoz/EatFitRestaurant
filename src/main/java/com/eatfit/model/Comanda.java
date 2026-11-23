package com.eatfit.model;

import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Agrupa la solicitud global emitida desde la tablet de una mesa.
 * Contiene tanto los boles personalizados como los platos fijos seleccionados por los comensales,
 * su estado operativo y el cálculo del precio total consolidado.
 */
public class Comanda {

    private int idComanda;
    private int numeroMesa;
    private String estado;
    private Timestamp fechaHora;
    private double precioTotalPersistido;
    private List<BolPersonalizado> boles;
    private List<PlatoFijo> platosFijos;

    public Comanda() {
        this.estado = "PENDIENTE";
        this.fechaHora = new Timestamp(System.currentTimeMillis());
        this.boles = new ArrayList<>();
        this.platosFijos = new ArrayList<>();
    }

    public Comanda(int numeroMesa) {
        this();
        this.numeroMesa = numeroMesa;
    }

    public Comanda(int idComanda, int numeroMesa, String estado, Timestamp fechaHora) {
        this.idComanda = idComanda;
        this.numeroMesa = numeroMesa;
        this.estado = (estado != null) ? estado : "PENDIENTE";
        this.fechaHora = (fechaHora != null) ? fechaHora : new Timestamp(System.currentTimeMillis());
        this.boles = new ArrayList<>();
        this.platosFijos = new ArrayList<>();
    }

    /**
     * Añade un bol personalizado a la comanda actual.
     */
    public void agregarBol(BolPersonalizado bol) {
        if (bol != null) {
            this.boles.add(bol);
        }
    }

    /**
     * Añade un plato fijo de la carta a la comanda actual.
     */
    public void agregarPlatoFijo(PlatoFijo plato) {
        if (plato != null) {
            this.platosFijos.add(plato);
        }
    }

    /**
     * Calcula el importe monetario total de la comanda sumando boles personalizados y platos fijos.
     *
     * @return Importe total en euros (€)
     */
    public double calcularPrecioTotalComanda() {
        double total = 0.0;
        for (BolPersonalizado bol : boles) {
            total += bol.getPrecioTotal();
        }
        for (PlatoFijo plato : platosFijos) {
            total += plato.getPrecioBase();
        }
        if (total == 0.0 && precioTotalPersistido > 0) {
            return precioTotalPersistido;
        }
        return total;
    }

    public double getPrecioTotalPersistido() {
        return precioTotalPersistido;
    }

    public void setPrecioTotalPersistido(double precioTotalPersistido) {
        this.precioTotalPersistido = precioTotalPersistido;
    }

    /**
     * Calcula las calorías totales acumuladas en toda la mesa.
     */
    public double calcularCaloriasTotalesComanda() {
        double total = 0.0;
        for (BolPersonalizado bol : boles) {
            total += bol.getCaloriasTotales();
        }
        for (PlatoFijo plato : platosFijos) {
            total += plato.getCaloriasTotales();
        }
        return total;
    }

    public int getIdComanda() {
        return idComanda;
    }

    public void setIdComanda(int idComanda) {
        this.idComanda = idComanda;
    }

    public int getNumeroMesa() {
        return numeroMesa;
    }

    public void setNumeroMesa(int numeroMesa) {
        this.numeroMesa = numeroMesa;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }

    public Timestamp getFechaHora() {
        return fechaHora;
    }

    public void setFechaHora(Timestamp fechaHora) {
        this.fechaHora = fechaHora;
    }

    public List<BolPersonalizado> getBoles() {
        return boles;
    }

    public void setBoles(List<BolPersonalizado> boles) {
        this.boles = (boles != null) ? boles : new ArrayList<>();
    }

    public List<PlatoFijo> getPlatosFijos() {
        return platosFijos;
    }

    public void setPlatosFijos(List<PlatoFijo> platosFijos) {
        this.platosFijos = (platosFijos != null) ? platosFijos : new ArrayList<>();
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Comanda comanda = (Comanda) o;
        return idComanda == comanda.idComanda;
    }

    @Override
    public int hashCode() {
        return Objects.hash(idComanda);
    }

    @Override
    public String toString() {
        return "Comanda{" +
                "idComanda=" + idComanda +
                ", mesa=" + numeroMesa +
                ", estado='" + estado + '\'' +
                ", boles=" + boles.size() +
                ", platosFijos=" + platosFijos.size() +
                ", precioTotal=" + String.format("%.2f", calcularPrecioTotalComanda()) + "€" +
                '}';
    }
}
