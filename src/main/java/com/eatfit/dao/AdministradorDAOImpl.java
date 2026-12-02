package com.eatfit.dao;

import com.eatfit.model.Administrador;
import com.eatfit.util.DatabaseConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Implementación JDBC pura para {@link AdministradorDAO}.
 */
public class AdministradorDAOImpl implements AdministradorDAO {

    /** Registro de mensajes (java.util.logging) de esta clase. */
    private static final Logger LOGGER = Logger.getLogger(AdministradorDAOImpl.class.getName());

    /**
     * Busca el administrador con {@code SELECT ... FROM administradores WHERE usuario = ?}.
     *
     * @param usuario nombre de usuario
     * @return el administrador con su hash BCrypt, o {@code null} si no existe o hay error
     */
    @Override
    public Administrador findByUsuario(String usuario) {
        String sql = "SELECT id_admin, usuario, password_hash, nombre_completo " +
                     "FROM administradores WHERE usuario = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, usuario);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new Administrador(
                            rs.getInt("id_admin"),
                            rs.getString("usuario"),
                            rs.getString("password_hash"),
                            rs.getString("nombre_completo")
                    );
                }
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error al buscar administrador por usuario: " + usuario, e);
        }
        return null;
    }
}
