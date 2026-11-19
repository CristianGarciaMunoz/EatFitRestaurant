package com.eatfit.model;

import java.util.Objects;

/**
 * Representa al usuario autorizado con perfil de seguridad para el Módulo de Administración.
 * Permite la gestión del catálogo de alimentos, stock y recetas del restaurante.
 */
public class Administrador {

    private int idAdmin;
    private String usuario;
    private String passwordHash;
    private String nombreCompleto;

    public Administrador() {
    }

    public Administrador(int idAdmin, String usuario, String passwordHash, String nombreCompleto) {
        this.idAdmin = idAdmin;
        this.usuario = usuario;
        this.passwordHash = passwordHash;
        this.nombreCompleto = nombreCompleto;
    }

    public Administrador(String usuario, String passwordHash, String nombreCompleto) {
        this.usuario = usuario;
        this.passwordHash = passwordHash;
        this.nombreCompleto = nombreCompleto;
    }

    public int getIdAdmin() {
        return idAdmin;
    }

    public void setIdAdmin(int idAdmin) {
        this.idAdmin = idAdmin;
    }

    public String getUsuario() {
        return usuario;
    }

    public void setUsuario(String usuario) {
        this.usuario = usuario;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public void setPasswordHash(String passwordHash) {
        this.passwordHash = passwordHash;
    }

    public String getNombreCompleto() {
        return nombreCompleto;
    }

    public void setNombreCompleto(String nombreCompleto) {
        this.nombreCompleto = nombreCompleto;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Administrador that = (Administrador) o;
        return idAdmin == that.idAdmin;
    }

    @Override
    public int hashCode() {
        return Objects.hash(idAdmin);
    }

    @Override
    public String toString() {
        return "Administrador{" +
                "idAdmin=" + idAdmin +
                ", usuario='" + usuario + '\'' +
                ", nombreCompleto='" + nombreCompleto + '\'' +
                '}';
    }
}
