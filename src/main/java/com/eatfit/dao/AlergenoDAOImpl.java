package com.eatfit.dao;

import com.eatfit.model.Alergeno;
import com.eatfit.util.DatabaseConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Implementación JDBC pura para {@link AlergenoDAO}.
 */
public class AlergenoDAOImpl implements AlergenoDAO {

    /** Registro de mensajes (java.util.logging) de esta clase. */
    private static final Logger LOGGER = Logger.getLogger(AlergenoDAOImpl.class.getName());

    /**
     * Lista todos los alérgenos de la tabla {@code alergenos}.
     *
     * @return alérgenos; lista vacía si hay error
     */
    @Override
    public List<Alergeno> findAll() {
        List<Alergeno> lista = new ArrayList<>();
        String sql = "SELECT id_alergeno, nombre, descripcion FROM alergenos ORDER BY id_alergeno ASC";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                lista.add(mapResultSetToAlergeno(rs));
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error al consultar todos los alérgenos", e);
        }
        return lista;
    }

    /**
     * Obtiene los alérgenos de un ingrediente cruzando la tabla intermedia {@code ingrediente_alergenos}.
     *
     * @param idIngrediente identificador del ingrediente
     * @return alérgenos del ingrediente; lista vacía si no tiene
     */
    @Override
    public List<Alergeno> findByIngredienteId(int idIngrediente) {
        List<Alergeno> lista = new ArrayList<>();
        String sql = "SELECT a.id_alergeno, a.nombre, a.descripcion " +
                     "FROM alergenos a " +
                     "INNER JOIN ingrediente_alergenos ia ON a.id_alergeno = ia.id_alergeno " +
                     "WHERE ia.id_ingrediente = ? " +
                     "ORDER BY a.id_alergeno ASC";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, idIngrediente);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(mapResultSetToAlergeno(rs));
                }
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error al consultar alérgenos para el ingrediente con ID " + idIngrediente, e);
        }
        return lista;
    }

    /**
     * Busca un alérgeno por su identificador.
     *
     * @param id identificador
     * @return el alérgeno, o {@code null} si no existe
     */
    @Override
    public Alergeno findById(int id) {
        String sql = "SELECT id_alergeno, nombre, descripcion FROM alergenos WHERE id_alergeno = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToAlergeno(rs);
                }
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error al buscar alérgeno por ID: " + id, e);
        }
        return null;
    }

    /**
     * Convierte la fila actual del {@code ResultSet} en un objeto {@link Alergeno}.
     *
     * @param rs resultado posicionado en una fila
     * @return alérgeno con los datos de la fila
     * @throws SQLException si falta alguna columna
     */
    private Alergeno mapResultSetToAlergeno(ResultSet rs) throws SQLException {
        return new Alergeno(
                rs.getInt("id_alergeno"),
                rs.getString("nombre"),
                rs.getString("descripcion")
        );
    }
}
