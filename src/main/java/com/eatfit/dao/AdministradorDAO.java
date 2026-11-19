package com.eatfit.dao;

import com.eatfit.model.Administrador;

/**
 * Contrato de acceso a datos para la entidad {@link Administrador}.
 */
public interface AdministradorDAO {

    /**
     * Busca un administrador por su nombre de usuario único para validación de credenciales (CU-06).
     *
     * @param usuario Nombre de usuario
     * @return Objeto Administrador encontrado o {@code null} si no existe
     */
    Administrador findByUsuario(String usuario);
}
