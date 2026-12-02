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

    /** Crea una comanda vacía en estado PENDIENTE con la fecha y hora actuales. */
    public Comanda() {
        this.estado = "PENDIENTE";
        this.fechaHora = new Timestamp(System.currentTimeMillis());
        this.boles = new ArrayList<>();
        this.platosFijos = new ArrayList<>();
    }

    /**
     * Crea una comanda vacía para una mesa.
     *
     * @param numeroMesa número de la mesa
     */
    public Comanda(int numeroMesa) {
        this();
        this.numeroMesa = numeroMesa;
    }

    /**
     * Crea una comanda con los datos leídos de la base de datos.
     *
     * @param idComanda  identificador
     * @param numeroMesa número de mesa
     * @param estado     estado; si es {@code null} se usa PENDIENTE
     * @param fechaHora  fecha y hora; si es {@code null} se usa la actual
     */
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

    /**
     * @return total guardado en la base de datos (se usa en pedidos ya enviados, cuyos precios no deben recalcularse)
     */
    public double getPrecioTotalPersistido() {
        return precioTotalPersistido;
    }

    /**
     * @param precioTotalPersistido total guardado en la base de datos (se usa en pedidos ya enviados, cuyos precios no deben recalcularse)
     */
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

    /** @return identificador de la comanda en la base de datos */
    public int getIdComanda() {
        return idComanda;
    }

    /** @param idComanda identificador de la comanda en la base de datos */
    public void setIdComanda(int idComanda) {
        this.idComanda = idComanda;
    }

    /** @return número de la mesa que hizo el pedido */
    public int getNumeroMesa() {
        return numeroMesa;
    }

    /** @param numeroMesa número de la mesa que hizo el pedido */
    public void setNumeroMesa(int numeroMesa) {
        this.numeroMesa = numeroMesa;
    }

    /** @return estado del pedido: PENDIENTE, EN_PREPARACION, SERVIDO o CANCELADO */
    public String getEstado() {
        return estado;
    }

    /** @param estado estado del pedido: PENDIENTE, EN_PREPARACION, SERVIDO o CANCELADO */
    public void setEstado(String estado) {
        this.estado = estado;
    }

    /** @return fecha y hora en que se creó el pedido */
    public Timestamp getFechaHora() {
        return fechaHora;
    }

    /** @param fechaHora fecha y hora en que se creó el pedido */
    public void setFechaHora(Timestamp fechaHora) {
        this.fechaHora = fechaHora;
    }

    /** @return boles personalizados del pedido */
    public List<BolPersonalizado> getBoles() {
        return boles;
    }

    /** @param boles boles personalizados del pedido */
    public void setBoles(List<BolPersonalizado> boles) {
        this.boles = (boles != null) ? boles : new ArrayList<>();
    }

    /** @return platos fijos del pedido (uno por unidad pedida) */
    public List<PlatoFijo> getPlatosFijos() {
        return platosFijos;
    }

    /** @param platosFijos platos fijos del pedido (uno por unidad pedida) */
    public void setPlatosFijos(List<PlatoFijo> platosFijos) {
        this.platosFijos = (platosFijos != null) ? platosFijos : new ArrayList<>();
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
        Comanda comanda = (Comanda) o;
        return idComanda == comanda.idComanda;
    }

    /** @return hash coherente con {@link #equals(Object)} */
    @Override
    public int hashCode() {
        return Objects.hash(idComanda);
    }

    /** @return texto resumen del objeto, útil para logs y depuración */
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
