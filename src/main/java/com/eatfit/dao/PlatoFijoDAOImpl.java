package com.eatfit.dao;

import com.eatfit.model.Ingrediente;
import com.eatfit.model.LineaBol;
import com.eatfit.model.PlatoFijo;
import com.eatfit.util.DatabaseConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Implementación JDBC pura para {@link PlatoFijoDAO}.
 */
public class PlatoFijoDAOImpl implements PlatoFijoDAO {

    /** Registro de mensajes (java.util.logging) de esta clase. */
    private static final Logger LOGGER = Logger.getLogger(PlatoFijoDAOImpl.class.getName());
    private final AlergenoDAO alergenoDAO;

    /** Crea el DAO con su propio {@link AlergenoDAOImpl}. */
    public PlatoFijoDAOImpl() {
        this.alergenoDAO = new AlergenoDAOImpl();
    }

    /**
     * Crea el DAO recibiendo el DAO de alérgenos (inyección de dependencias).
     *
     * @param alergenoDAO DAO para cargar los alérgenos de los ingredientes de cada receta
     */
    public PlatoFijoDAOImpl(AlergenoDAO alergenoDAO) {
        this.alergenoDAO = (alergenoDAO != null) ? alergenoDAO : new AlergenoDAOImpl();
    }

    /**
     * Lista todos los platos fijos con su receta, incluidos los desactivados (para el admin).
     *
     * @return platos fijos; lista vacía si hay error
     */
    @Override
    public List<PlatoFijo> findAll() {
        List<PlatoFijo> lista = new ArrayList<>();
        String sql = "SELECT id_plato_fijo, nombre, descripcion, precio_base, disponible " +
                     "FROM platos_fijos ORDER BY id_plato_fijo ASC";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                PlatoFijo plato = mapResultSetToPlatoFijo(rs);
                cargarIngredientesBase(conn, plato);
                lista.add(plato);
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error al listar todos los platos fijos", e);
        }
        return lista;
    }

    /**
     * Lista los platos con el interruptor manual activo ({@code disponible = TRUE}), con su receta y el stock
     * actual de sus ingredientes. El agotado por falta de stock se decide después con
     * {@link PlatoFijo#isDisponibleParaPedir()}.
     *
     * @return platos activos en carta
     */
    @Override
    public List<PlatoFijo> findAllDisponibles() {
        List<PlatoFijo> lista = new ArrayList<>();
        String sql = "SELECT id_plato_fijo, nombre, descripcion, precio_base, disponible " +
                     "FROM platos_fijos WHERE disponible = TRUE ORDER BY id_plato_fijo ASC";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                PlatoFijo plato = mapResultSetToPlatoFijo(rs);
                cargarIngredientesBase(conn, plato);
                lista.add(plato);
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error al listar platos fijos disponibles", e);
        }
        return lista;
    }

    /**
     * Busca un plato fijo por su identificador, con su receta.
     *
     * @param id identificador
     * @return el plato, o {@code null} si no existe
     */
    @Override
    public PlatoFijo findById(int id) {
        String sql = "SELECT id_plato_fijo, nombre, descripcion, precio_base, disponible " +
                     "FROM platos_fijos WHERE id_plato_fijo = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    PlatoFijo plato = mapResultSetToPlatoFijo(rs);
                    cargarIngredientesBase(conn, plato);
                    return plato;
                }
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error al buscar plato fijo por ID " + id, e);
        }
        return null;
    }

    /**
     * Inserta un plato fijo y su receta ({@code plato_fijo_ingredientes}) en una transacción.
     *
     * @param plato plato nuevo; al terminar queda con su id generado
     * @return {@code true} si se guardó
     */
    @Override
    public boolean save(PlatoFijo plato) {
        String sqlPlato = "INSERT INTO platos_fijos (nombre, descripcion, precio_base, disponible) VALUES (?, ?, ?, ?)";
        Connection conn = null;

        try {
            conn = DatabaseConnection.getConnection();
            conn.setAutoCommit(false);

            int idGenerado;
            try (PreparedStatement ps = conn.prepareStatement(sqlPlato, Statement.RETURN_GENERATED_KEYS)) {
                ps.setString(1, plato.getNombre());
                ps.setString(2, plato.getDescripcion());
                ps.setDouble(3, plato.getPrecioBase());
                ps.setBoolean(4, plato.isDisponible());

                int filas = ps.executeUpdate();
                if (filas == 0) {
                    conn.rollback();
                    return false;
                }

                try (ResultSet rs = ps.getGeneratedKeys()) {
                    if (rs.next()) {
                        idGenerado = rs.getInt(1);
                        plato.setIdPlatoFijo(idGenerado);
                    } else {
                        conn.rollback();
                        return false;
                    }
                }
            }

            // Insertar ingredientes de la receta base
            if (plato.getIngredientesBase() != null && !plato.getIngredientesBase().isEmpty()) {
                String sqlReceta = "INSERT INTO plato_fijo_ingredientes (id_plato_fijo, id_ingrediente, cantidad_g_base) VALUES (?, ?, ?)";
                try (PreparedStatement psRec = conn.prepareStatement(sqlReceta)) {
                    for (LineaBol lb : plato.getIngredientesBase()) {
                        psRec.setInt(1, idGenerado);
                        psRec.setInt(2, lb.getIngrediente().getIdIngrediente());
                        psRec.setInt(3, lb.getCantidadGramos());
                        psRec.addBatch();
                    }
                    psRec.executeBatch();
                }
            }

            conn.commit();
            return true;
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error al guardar plato fijo: " + plato.getNombre(), e);
            if (conn != null) {
                try {
                    conn.rollback();
                } catch (SQLException ex) {
                    LOGGER.log(Level.SEVERE, "Error en rollback al guardar plato fijo", ex);
                }
            }
            return false;
        } finally {
            if (conn != null) {
                try {
                    conn.setAutoCommit(true);
                    conn.close();
                } catch (SQLException e) {
                    LOGGER.log(Level.FINEST, "Error cerrando conexión", e);
                }
            }
        }
    }

    /**
     * Actualiza un plato fijo en una transacción: modifica sus datos y reemplaza su receta
     * (borra las líneas anteriores e inserta las nuevas).
     *
     * @param plato plato con los datos nuevos y su id
     * @return {@code true} si se actualizó
     */
    @Override
    public boolean update(PlatoFijo plato) {
        String sqlPlato = "UPDATE platos_fijos SET nombre = ?, descripcion = ?, precio_base = ?, disponible = ? WHERE id_plato_fijo = ?";
        Connection conn = null;

        try {
            conn = DatabaseConnection.getConnection();
            conn.setAutoCommit(false);

            try (PreparedStatement ps = conn.prepareStatement(sqlPlato)) {
                ps.setString(1, plato.getNombre());
                ps.setString(2, plato.getDescripcion());
                ps.setDouble(3, plato.getPrecioBase());
                ps.setBoolean(4, plato.isDisponible());
                ps.setInt(5, plato.getIdPlatoFijo());

                int filas = ps.executeUpdate();
                if (filas == 0) {
                    conn.rollback();
                    return false;
                }
            }

            // Sincronizar ingredientes base
            String sqlDel = "DELETE FROM plato_fijo_ingredientes WHERE id_plato_fijo = ?";
            try (PreparedStatement psDel = conn.prepareStatement(sqlDel)) {
                psDel.setInt(1, plato.getIdPlatoFijo());
                psDel.executeUpdate();
            }

            if (plato.getIngredientesBase() != null && !plato.getIngredientesBase().isEmpty()) {
                String sqlIns = "INSERT INTO plato_fijo_ingredientes (id_plato_fijo, id_ingrediente, cantidad_g_base) VALUES (?, ?, ?)";
                try (PreparedStatement psIns = conn.prepareStatement(sqlIns)) {
                    for (LineaBol lb : plato.getIngredientesBase()) {
                        psIns.setInt(1, plato.getIdPlatoFijo());
                        psIns.setInt(2, lb.getIngrediente().getIdIngrediente());
                        psIns.setInt(3, lb.getCantidadGramos());
                        psIns.addBatch();
                    }
                    psIns.executeBatch();
                }
            }

            conn.commit();
            return true;
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error al actualizar plato fijo con ID " + plato.getIdPlatoFijo(), e);
            if (conn != null) {
                try {
                    conn.rollback();
                } catch (SQLException ex) {
                    LOGGER.log(Level.SEVERE, "Error en rollback al actualizar plato fijo", ex);
                }
            }
            return false;
        } finally {
            if (conn != null) {
                try {
                    conn.setAutoCommit(true);
                    conn.close();
                } catch (SQLException e) {
                    LOGGER.log(Level.FINEST, "Error cerrando conexión", e);
                }
            }
        }
    }

    /**
     * Cambia el interruptor manual de disponibilidad de un plato (botón "Disponibilidad" del admin).
     *
     * @param idPlatoFijo identificador
     * @param disponible  nuevo valor
     * @return {@code true} si se actualizó
     */
    @Override
    public boolean updateDisponibilidad(int idPlatoFijo, boolean disponible) {
        String sql = "UPDATE platos_fijos SET disponible = ? WHERE id_plato_fijo = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setBoolean(1, disponible);
            ps.setInt(2, idPlatoFijo);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error al modificar disponibilidad del plato fijo ID " + idPlatoFijo, e);
            return false;
        }
    }

    /**
     * Borra o desactiva un plato fijo según su historial:
     * <ul>
     * <li>Si ya se ha pedido alguna vez, solo se oculta de la carta ({@code disponible = FALSE}).</li>
     * <li>Si nunca se ha pedido, se borra de la base de datos.</li>
     * </ul>
     *
     * @param idPlatoFijo identificador
     * @return {@code true} si se borró o desactivó
     */
    @Override
    public boolean deleteOrDeactivate(int idPlatoFijo) {
        String sqlCheck = "SELECT COUNT(*) FROM comanda_platos_fijos WHERE id_plato_fijo = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement psCheck = conn.prepareStatement(sqlCheck)) {

            psCheck.setInt(1, idPlatoFijo);
            boolean tieneHistorial = false;
            try (ResultSet rs = psCheck.executeQuery()) {
                if (rs.next() && rs.getInt(1) > 0) {
                    tieneHistorial = true;
                }
            }

            if (tieneHistorial) {
                return updateDisponibilidad(idPlatoFijo, false);
            }

            String sqlDelete = "DELETE FROM platos_fijos WHERE id_plato_fijo = ?";
            try (PreparedStatement psDel = conn.prepareStatement(sqlDelete)) {
                psDel.setInt(1, idPlatoFijo);
                return psDel.executeUpdate() > 0;
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error al eliminar o desactivar el plato fijo ID " + idPlatoFijo, e);
            return false;
        }
    }

    /**
     * Carga la receta de un plato (ingredientes con gramos, stock y alérgenos) reutilizando la conexión abierta.
     *
     * @param conn  conexión abierta
     * @param plato plato al que se añaden las líneas de la receta
     * @throws SQLException si falla la consulta
     */
    private void cargarIngredientesBase(Connection conn, PlatoFijo plato) throws SQLException {
        String sql = "SELECT pfi.cantidad_g_base, i.id_ingrediente, i.nombre, i.categoria, " +
                     "i.calorias_100g, i.proteinas_100g, i.carbohidratos_100g, i.grasas_100g, " +
                     "i.precio_100g, i.stock_disponible_g, i.activo " +
                     "FROM plato_fijo_ingredientes pfi " +
                     "INNER JOIN ingredientes i ON pfi.id_ingrediente = i.id_ingrediente " +
                     "WHERE pfi.id_plato_fijo = ?";

        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, plato.getIdPlatoFijo());
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Ingrediente ing = new Ingrediente(
                            rs.getInt("id_ingrediente"),
                            rs.getString("nombre"),
                            rs.getString("categoria"),
                            rs.getDouble("calorias_100g"),
                            rs.getDouble("proteinas_100g"),
                            rs.getDouble("carbohidratos_100g"),
                            rs.getDouble("grasas_100g"),
                            rs.getDouble("precio_100g"),
                            rs.getInt("stock_disponible_g"),
                            rs.getBoolean("activo")
                    );
                    ing.setAlergenos(alergenoDAO.findByIngredienteId(ing.getIdIngrediente()));
                    plato.agregarIngredienteBase(ing, rs.getInt("cantidad_g_base"));
                }
            }
        }
    }

    /**
     * Convierte la fila actual del {@code ResultSet} en un {@link PlatoFijo} (sin receta).
     *
     * @param rs resultado posicionado en una fila
     * @return plato con los datos de la fila
     * @throws SQLException si falta alguna columna
     */
    private PlatoFijo mapResultSetToPlatoFijo(ResultSet rs) throws SQLException {
        return new PlatoFijo(
                rs.getInt("id_plato_fijo"),
                rs.getString("nombre"),
                rs.getString("descripcion"),
                rs.getDouble("precio_base"),
                rs.getBoolean("disponible")
        );
    }
}
