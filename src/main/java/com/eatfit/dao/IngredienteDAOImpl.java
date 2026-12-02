package com.eatfit.dao;

import com.eatfit.model.Alergeno;
import com.eatfit.model.Ingrediente;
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
 * Implementación JDBC pura para {@link IngredienteDAO}.
 */
public class IngredienteDAOImpl implements IngredienteDAO {

    /** Registro de mensajes (java.util.logging) de esta clase. */
    private static final Logger LOGGER = Logger.getLogger(IngredienteDAOImpl.class.getName());
    private final AlergenoDAO alergenoDAO;

    /** Crea el DAO con su propio {@link AlergenoDAOImpl} para cargar los alérgenos. */
    public IngredienteDAOImpl() {
        this.alergenoDAO = new AlergenoDAOImpl();
    }

    /**
     * Crea el DAO recibiendo el DAO de alérgenos (inyección de dependencias, útil en pruebas).
     *
     * @param alergenoDAO DAO para cargar los alérgenos de cada ingrediente
     */
    public IngredienteDAOImpl(AlergenoDAO alergenoDAO) {
        this.alergenoDAO = (alergenoDAO != null) ? alergenoDAO : new AlergenoDAOImpl();
    }

    /**
     * Lista todos los ingredientes (activos e inactivos) ordenados por categoría y nombre, con sus alérgenos.
     *
     * @return ingredientes; lista vacía si hay error
     */
    @Override
    public List<Ingrediente> findAll() {
        List<Ingrediente> lista = new ArrayList<>();
        String sql = "SELECT id_ingrediente, nombre, categoria, calorias_100g, proteinas_100g, " +
                     "carbohidratos_100g, grasas_100g, precio_100g, stock_disponible_g, activo " +
                     "FROM ingredientes ORDER BY categoria ASC, nombre ASC";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                Ingrediente ing = mapResultSetToIngrediente(rs);
                ing.setAlergenos(alergenoDAO.findByIngredienteId(ing.getIdIngrediente()));
                lista.add(ing);
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error al consultar todos los ingredientes", e);
        }
        return lista;
    }

    /**
     * Lista los ingredientes activos ({@code activo = TRUE}) con sus alérgenos. Es lo que ve el cliente.
     *
     * @return ingredientes activos
     */
    @Override
    public List<Ingrediente> findAllActivos() {
        List<Ingrediente> lista = new ArrayList<>();
        String sql = "SELECT id_ingrediente, nombre, categoria, calorias_100g, proteinas_100g, " +
                     "carbohidratos_100g, grasas_100g, precio_100g, stock_disponible_g, activo " +
                     "FROM ingredientes WHERE activo = TRUE ORDER BY categoria ASC, nombre ASC";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                Ingrediente ing = mapResultSetToIngrediente(rs);
                ing.setAlergenos(alergenoDAO.findByIngredienteId(ing.getIdIngrediente()));
                lista.add(ing);
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error al consultar ingredientes activos", e);
        }
        return lista;
    }

    /**
     * Busca un ingrediente por su identificador, con sus alérgenos.
     *
     * @param id identificador
     * @return el ingrediente, o {@code null} si no existe
     */
    @Override
    public Ingrediente findById(int id) {
        String sql = "SELECT id_ingrediente, nombre, categoria, calorias_100g, proteinas_100g, " +
                     "carbohidratos_100g, grasas_100g, precio_100g, stock_disponible_g, activo " +
                     "FROM ingredientes WHERE id_ingrediente = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Ingrediente ing = mapResultSetToIngrediente(rs);
                    ing.setAlergenos(alergenoDAO.findByIngredienteId(id));
                    return ing;
                }
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error al buscar ingrediente con ID " + id, e);
        }
        return null;
    }

    /**
     * Cuenta los ingredientes activos con stock 0 o menos (se usa para CL-08).
     *
     * @return número de ingredientes activos agotados
     */
    @Override
    public int countAgotados() {
        String sql = "SELECT COUNT(*) FROM ingredientes WHERE activo = TRUE AND stock_disponible_g <= 0";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            if (rs.next()) {
                return rs.getInt(1);
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error al contar ingredientes agotados", e);
        }
        return 0;
    }

    /**
     * Inserta un ingrediente y sus alérgenos en una transacción; si algo falla, {@code rollback}.
     *
     * @param ing ingrediente nuevo; al terminar queda con su id generado
     * @return {@code true} si se guardó
     */
    @Override
    public boolean save(Ingrediente ing) {
        String sqlIngrediente = "INSERT INTO ingredientes (nombre, categoria, calorias_100g, proteinas_100g, " +
                                "carbohidratos_100g, grasas_100g, precio_100g, stock_disponible_g, activo) " +
                                "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";

        Connection conn = null;
        try {
            conn = DatabaseConnection.getConnection();
            conn.setAutoCommit(false);

            int idGenerado;
            try (PreparedStatement ps = conn.prepareStatement(sqlIngrediente, Statement.RETURN_GENERATED_KEYS)) {
                ps.setString(1, ing.getNombre());
                ps.setString(2, ing.getCategoria());
                ps.setDouble(3, ing.getCalorias100g());
                ps.setDouble(4, ing.getProteinas100g());
                ps.setDouble(5, ing.getCarbohidratos100g());
                ps.setDouble(6, ing.getGrasas100g());
                ps.setDouble(7, ing.getPrecio100g());
                ps.setInt(8, ing.getStockDisponibleG());
                ps.setBoolean(9, ing.isActivo());

                int filas = ps.executeUpdate();
                if (filas == 0) {
                    conn.rollback();
                    return false;
                }

                try (ResultSet rs = ps.getGeneratedKeys()) {
                    if (rs.next()) {
                        idGenerado = rs.getInt(1);
                        ing.setIdIngrediente(idGenerado);
                    } else {
                        conn.rollback();
                        return false;
                    }
                }
            }

            // Insertar alérgenos asociados
            if (ing.getAlergenos() != null && !ing.getAlergenos().isEmpty()) {
                String sqlAlergenos = "INSERT INTO ingrediente_alergenos (id_ingrediente, id_alergeno) VALUES (?, ?)";
                try (PreparedStatement psAl = conn.prepareStatement(sqlAlergenos)) {
                    for (Alergeno al : ing.getAlergenos()) {
                        psAl.setInt(1, idGenerado);
                        psAl.setInt(2, al.getIdAlergeno());
                        psAl.addBatch();
                    }
                    psAl.executeBatch();
                }
            }

            conn.commit();
            return true;
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error al guardar ingrediente: " + ing.getNombre(), e);
            if (conn != null) {
                try {
                    conn.rollback();
                } catch (SQLException ex) {
                    LOGGER.log(Level.SEVERE, "Error al hacer rollback al guardar ingrediente", ex);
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
     * Actualiza un ingrediente en una transacción: modifica la fila de {@code ingredientes} y
     * sincroniza sus alérgenos (borra los anteriores e inserta los de {@code ing.getAlergenos()}).
     *
     * @param ing ingrediente con los datos nuevos y su id
     * @return {@code true} si se actualizó
     */
    @Override
    public boolean update(Ingrediente ing) {
        String sqlIngrediente = "UPDATE ingredientes SET nombre = ?, categoria = ?, calorias_100g = ?, " +
                                "proteinas_100g = ?, carbohidratos_100g = ?, grasas_100g = ?, precio_100g = ?, " +
                                "stock_disponible_g = ?, activo = ? WHERE id_ingrediente = ?";

        Connection conn = null;
        try {
            conn = DatabaseConnection.getConnection();
            conn.setAutoCommit(false);

            try (PreparedStatement ps = conn.prepareStatement(sqlIngrediente)) {
                ps.setString(1, ing.getNombre());
                ps.setString(2, ing.getCategoria());
                ps.setDouble(3, ing.getCalorias100g());
                ps.setDouble(4, ing.getProteinas100g());
                ps.setDouble(5, ing.getCarbohidratos100g());
                ps.setDouble(6, ing.getGrasas100g());
                ps.setDouble(7, ing.getPrecio100g());
                ps.setInt(8, ing.getStockDisponibleG());
                ps.setBoolean(9, ing.isActivo());
                ps.setInt(10, ing.getIdIngrediente());

                int filas = ps.executeUpdate();
                if (filas == 0) {
                    conn.rollback();
                    return false;
                }
            }

            // Sincronizar alérgenos: eliminar los previos y reinsertar
            String sqlDel = "DELETE FROM ingrediente_alergenos WHERE id_ingrediente = ?";
            try (PreparedStatement psDel = conn.prepareStatement(sqlDel)) {
                psDel.setInt(1, ing.getIdIngrediente());
                psDel.executeUpdate();
            }

            if (ing.getAlergenos() != null && !ing.getAlergenos().isEmpty()) {
                String sqlIns = "INSERT INTO ingrediente_alergenos (id_ingrediente, id_alergeno) VALUES (?, ?)";
                try (PreparedStatement psIns = conn.prepareStatement(sqlIns)) {
                    for (Alergeno al : ing.getAlergenos()) {
                        psIns.setInt(1, ing.getIdIngrediente());
                        psIns.setInt(2, al.getIdAlergeno());
                        psIns.addBatch();
                    }
                    psIns.executeBatch();
                }
            }

            conn.commit();
            return true;
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error al actualizar ingrediente con ID " + ing.getIdIngrediente(), e);
            if (conn != null) {
                try {
                    conn.rollback();
                } catch (SQLException ex) {
                    LOGGER.log(Level.SEVERE, "Error al hacer rollback en update ingrediente", ex);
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
     * Cambia directamente el stock en gramos de un ingrediente (botón "Stock" del admin).
     *
     * @param idIngrediente identificador
     * @param nuevoStockG   nuevo stock en gramos
     * @return {@code true} si se actualizó
     */
    @Override
    public boolean updateStock(int idIngrediente, int nuevoStockG) {
        String sql = "UPDATE ingredientes SET stock_disponible_g = ? WHERE id_ingrediente = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, Math.max(0, nuevoStockG));
            ps.setInt(2, idIngrediente);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error al actualizar stock del ingrediente ID " + idIngrediente, e);
            return false;
        }
    }

    /**
     * Borra o desactiva un ingrediente según su historial (FA-01 de CU-07):
     * <ul>
     * <li>Si aparece en algún bol o receta, solo se desactiva ({@code activo = FALSE}) para no romper el historial.</li>
     * <li>Si no se ha usado nunca, se borra de verdad (sus alérgenos se borran en cascada).</li>
     * </ul>
     *
     * @param idIngrediente identificador
     * @return {@code true} si se borró o desactivó
     */
    @Override
    public boolean deleteOrDeactivate(int idIngrediente) {
        // Verificar referencias en bol_ingredientes o plato_fijo_ingredientes
        String sqlCheck = "SELECT (SELECT COUNT(*) FROM bol_ingredientes WHERE id_ingrediente = ?) + " +
                          "(SELECT COUNT(*) FROM plato_fijo_ingredientes WHERE id_ingrediente = ?) AS total_refs";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement psCheck = conn.prepareStatement(sqlCheck)) {

            psCheck.setInt(1, idIngrediente);
            psCheck.setInt(2, idIngrediente);

            int totalRefs = 0;
            try (ResultSet rs = psCheck.executeQuery()) {
                if (rs.next()) {
                    totalRefs = rs.getInt("total_refs");
                }
            }

            if (totalRefs > 0) {
                // Borrado lógico (activo = FALSE) según FA-01 de CU-07
                String sqlDeactivate = "UPDATE ingredientes SET activo = FALSE WHERE id_ingrediente = ?";
                try (PreparedStatement psDeact = conn.prepareStatement(sqlDeactivate)) {
                    psDeact.setInt(1, idIngrediente);
                    int filas = psDeact.executeUpdate();
                    LOGGER.info("Ingrediente ID " + idIngrediente + " tiene " + totalRefs +
                            " referencias históricas. Se aplica borrado lógico (activo = FALSE).");
                    return filas > 0;
                }
            } else {
                // Borrado físico directo (ON DELETE CASCADE eliminará ingrediente_alergenos)
                String sqlDelete = "DELETE FROM ingredientes WHERE id_ingrediente = ?";
                try (PreparedStatement psDel = conn.prepareStatement(sqlDelete)) {
                    psDel.setInt(1, idIngrediente);
                    int filas = psDel.executeUpdate();
                    LOGGER.info("Ingrediente ID " + idIngrediente + " sin referencias. Eliminado físicamente.");
                    return filas > 0;
                }
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error al procesar deleteOrDeactivate para ingrediente ID " + idIngrediente, e);
            return false;
        }
    }

    /**
     * Convierte la fila actual del {@code ResultSet} en un {@link Ingrediente} (sin alérgenos).
     *
     * @param rs resultado posicionado en una fila
     * @return ingrediente con los datos de la fila
     * @throws SQLException si falta alguna columna
     */
    private Ingrediente mapResultSetToIngrediente(ResultSet rs) throws SQLException {
        return new Ingrediente(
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
    }
}
