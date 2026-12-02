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

    /** Crea un administrador vacío (lo usa el DAO antes de rellenarlo). */
    public Administrador() {
    }

    /**
     * Crea un administrador con todos sus datos leídos de la base de datos.
     *
     * @param idAdmin        identificador
     * @param usuario        nombre de usuario
     * @param passwordHash   hash BCrypt de la contraseña
     * @param nombreCompleto nombre y apellidos
     */
    public Administrador(int idAdmin, String usuario, String passwordHash, String nombreCompleto) {
        this.idAdmin = idAdmin;
        this.usuario = usuario;
        this.passwordHash = passwordHash;
        this.nombreCompleto = nombreCompleto;
    }

    /**
     * Crea un administrador nuevo, todavía sin identificador.
     *
     * @param usuario        nombre de usuario
     * @param passwordHash   hash BCrypt de la contraseña
     * @param nombreCompleto nombre y apellidos
     */
    public Administrador(String usuario, String passwordHash, String nombreCompleto) {
        this.usuario = usuario;
        this.passwordHash = passwordHash;
        this.nombreCompleto = nombreCompleto;
    }

    /** @return identificador del administrador en la base de datos */
    public int getIdAdmin() {
        return idAdmin;
    }

    /** @param idAdmin identificador del administrador en la base de datos */
    public void setIdAdmin(int idAdmin) {
        this.idAdmin = idAdmin;
    }

    /** @return nombre de usuario con el que inicia sesión */
    public String getUsuario() {
        return usuario;
    }

    /** @param usuario nombre de usuario con el que inicia sesión */
    public void setUsuario(String usuario) {
        this.usuario = usuario;
    }

    /** @return hash BCrypt de la contraseña (nunca se guarda en texto plano, RNF-05) */
    public String getPasswordHash() {
        return passwordHash;
    }

    /** @param passwordHash hash BCrypt de la contraseña (nunca se guarda en texto plano, RNF-05) */
    public void setPasswordHash(String passwordHash) {
        this.passwordHash = passwordHash;
    }

    /** @return nombre y apellidos del administrador */
    public String getNombreCompleto() {
        return nombreCompleto;
    }

    /** @param nombreCompleto nombre y apellidos del administrador */
    public void setNombreCompleto(String nombreCompleto) {
        this.nombreCompleto = nombreCompleto;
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
        Administrador that = (Administrador) o;
        return idAdmin == that.idAdmin;
    }

    /** @return hash coherente con {@link #equals(Object)} */
    @Override
    public int hashCode() {
        return Objects.hash(idAdmin);
    }

    /** @return texto resumen del objeto, útil para logs y depuración */
    @Override
    public String toString() {
        return "Administrador{" +
                "idAdmin=" + idAdmin +
                ", usuario='" + usuario + '\'' +
                ", nombreCompleto='" + nombreCompleto + '\'' +
                '}';
    }
}
