package com.eatfit.model;

import java.util.Objects;

/**
 * Representa una sustancia o ingrediente catalogado oficialmente como causante de alergias
 * o intolerancias alimentarias según la normativa vigente.
 */
public class Alergeno {

    private int idAlergeno;
    private String nombre;
    private String descripcion;

    public Alergeno() {
    }

    public Alergeno(int idAlergeno, String nombre, String descripcion) {
        this.idAlergeno = idAlergeno;
        this.nombre = nombre;
        this.descripcion = descripcion;
    }

    public Alergeno(String nombre, String descripcion) {
        this.nombre = nombre;
        this.descripcion = descripcion;
    }

    public int getIdAlergeno() {
        return idAlergeno;
    }

    public void setIdAlergeno(int idAlergeno) {
        this.idAlergeno = idAlergeno;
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

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Alergeno alergeno = (Alergeno) o;
        return idAlergeno == alergeno.idAlergeno;
    }

    @Override
    public int hashCode() {
        return Objects.hash(idAlergeno);
    }

    @Override
    public String toString() {
        return "Alergeno{" +
                "idAlergeno=" + idAlergeno +
                ", nombre='" + nombre + '\'' +
                ", descripcion='" + descripcion + '\'' +
                '}';
    }
}
