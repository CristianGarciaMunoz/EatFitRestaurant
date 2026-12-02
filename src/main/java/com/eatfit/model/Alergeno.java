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

    /** Crea un alérgeno vacío. */
    public Alergeno() {
    }

    /**
     * Crea un alérgeno con todos sus datos.
     *
     * @param idAlergeno  identificador
     * @param nombre      nombre del alérgeno
     * @param descripcion descripción
     */
    public Alergeno(int idAlergeno, String nombre, String descripcion) {
        this.idAlergeno = idAlergeno;
        this.nombre = nombre;
        this.descripcion = descripcion;
    }

    /**
     * Crea un alérgeno nuevo sin identificador.
     *
     * @param nombre      nombre del alérgeno
     * @param descripcion descripción
     */
    public Alergeno(String nombre, String descripcion) {
        this.nombre = nombre;
        this.descripcion = descripcion;
    }

    /** @return identificador del alérgeno en la base de datos */
    public int getIdAlergeno() {
        return idAlergeno;
    }

    /** @param idAlergeno identificador del alérgeno en la base de datos */
    public void setIdAlergeno(int idAlergeno) {
        this.idAlergeno = idAlergeno;
    }

    /** @return nombre del alérgeno (p. ej. "Gluten") */
    public String getNombre() {
        return nombre;
    }

    /** @param nombre nombre del alérgeno (p. ej. "Gluten") */
    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    /** @return descripción del alérgeno según el Reglamento (UE) 1169/2011 */
    public String getDescripcion() {
        return descripcion;
    }

    /** @param descripcion descripción del alérgeno según el Reglamento (UE) 1169/2011 */
    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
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
        Alergeno alergeno = (Alergeno) o;
        return idAlergeno == alergeno.idAlergeno;
    }

    /** @return hash coherente con {@link #equals(Object)} */
    @Override
    public int hashCode() {
        return Objects.hash(idAlergeno);
    }

    /** @return texto resumen del objeto, útil para logs y depuración */
    @Override
    public String toString() {
        return "Alergeno{" +
                "idAlergeno=" + idAlergeno +
                ", nombre='" + nombre + '\'' +
                ", descripcion='" + descripcion + '\'' +
                '}';
    }
}
