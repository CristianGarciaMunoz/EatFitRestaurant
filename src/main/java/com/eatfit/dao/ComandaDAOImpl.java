package com.eatfit.dao;

import com.eatfit.model.BolPersonalizado;
import com.eatfit.model.Comanda;
import com.eatfit.model.LineaBol;
import com.eatfit.model.PlatoFijo;
import com.eatfit.util.DatabaseConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Implementación JDBC pura para {@link ComandaDAO}.
 * Gestiona transacciones ACID manuales para inserción de pedidos y descuento atómico de inventario.
 */
public class ComandaDAOImpl implements ComandaDAO {

    /** Registro de mensajes (java.util.logging) de esta clase. */
    private static final Logger LOGGER = Logger.getLogger(ComandaDAOImpl.class.getName());

    /**
     * Guarda la comanda y descuenta el stock en una única transacción (CL-10):
     * <ol>
     * <li>Suma los gramos que consume cada ingrediente entre boles y platos.</li>
     * <li>Comprueba el stock con {@code SELECT ... FOR UPDATE}, que bloquea las filas para que dos mesas no gasten el mismo stock a la vez.</li>
     * <li>Resta el stock de cada ingrediente.</li>
     * <li>Inserta la cabecera en {@code comandas}.</li>
     * <li>Inserta los boles y sus líneas ({@code boles_personalizados}, {@code bol_ingredientes}).</li>
     * <li>Agrupa los platos fijos repetidos e inserta en {@code comanda_platos_fijos}.</li>
     * </ol>
     * Si algo falla se hace {@code rollback} y no se guarda nada.
     *
     * @param comanda comanda a guardar; al terminar queda con su id asignado
     * @return {@code true} si se guardó; {@code false} si hubo un error de base de datos
     * @throws IllegalStateException si falta stock de algún ingrediente (E-01 / RN-03)
     */
    @Override
    public boolean saveConDescuentoStock(Comanda comanda) {
        if (comanda == null) {
            throw new IllegalArgumentException("La comanda no puede ser nula.");
        }
        if ((comanda.getBoles() == null || comanda.getBoles().isEmpty()) &&
            (comanda.getPlatosFijos() == null || comanda.getPlatosFijos().isEmpty())) {
            throw new IllegalArgumentException("No se puede registrar una comanda vacía (CL-05).");
        }

        Connection conn = null;
        try {
            conn = DatabaseConnection.getConnection();
            conn.setAutoCommit(false); // Inicio de transacción atómica (CL-10)

            // 1. Calcular consumo total en gramos agrupado por ingrediente
            Map<Integer, Integer> consumoPorIngrediente = new HashMap<>();
            Map<Integer, String> nombresIngredientes = new HashMap<>();

            // Aportes desde boles personalizados
            if (comanda.getBoles() != null) {
                for (BolPersonalizado bol : comanda.getBoles()) {
                    if (bol.getLineasIngredientes() != null) {
                        for (LineaBol lb : bol.getLineasIngredientes()) {
                            if (lb.getIngrediente() != null) {
                                int idIng = lb.getIngrediente().getIdIngrediente();
                                consumoPorIngrediente.merge(idIng, lb.getCantidadGramos(), Integer::sum);
                                nombresIngredientes.put(idIng, lb.getIngrediente().getNombre());
                            }
                        }
                    }
                }
            }

            // Aportes desde recetas de platos fijos
            if (comanda.getPlatosFijos() != null) {
                for (PlatoFijo plato : comanda.getPlatosFijos()) {
                    if (plato.getIngredientesBase() != null) {
                        for (LineaBol lb : plato.getIngredientesBase()) {
                            if (lb.getIngrediente() != null) {
                                int idIng = lb.getIngrediente().getIdIngrediente();
                                consumoPorIngrediente.merge(idIng, lb.getCantidadGramos(), Integer::sum);
                                nombresIngredientes.put(idIng, lb.getIngrediente().getNombre());
                            }
                        }
                    }
                }
            }

            // 2. Verificar disponibilidad de stock en BD con bloqueo de fila (FOR UPDATE)
            String sqlCheckStock = "SELECT nombre, stock_disponible_g, activo FROM ingredientes WHERE id_ingrediente = ? FOR UPDATE";
            try (PreparedStatement psCheck = conn.prepareStatement(sqlCheckStock)) {
                for (Map.Entry<Integer, Integer> entry : consumoPorIngrediente.entrySet()) {
                    int idIng = entry.getKey();
                    int requeridos = entry.getValue();

                    psCheck.setInt(1, idIng);
                    try (ResultSet rs = psCheck.executeQuery()) {
                        if (rs.next()) {
                            String nombre = rs.getString("nombre");
                            int stockActual = rs.getInt("stock_disponible_g");
                            boolean activo = rs.getBoolean("activo");

                            if (!activo || stockActual < requeridos) {
                                conn.rollback();
                                String msg = "Stock insuficiente para el ingrediente '" + nombre +
                                        "'. Requeridos: " + requeridos + "g, Disponibles: " + stockActual + "g (E-01 / RN-03).";
                                LOGGER.warning(msg);
                                throw new IllegalStateException(msg);
                            }
                        } else {
                            conn.rollback();
                            throw new IllegalStateException("Ingrediente con ID " + idIng + " no encontrado en base de datos.");
                        }
                    }
                }
            }

            // 3. Descontar stock de los ingredientes
            String sqlUpdateStock = "UPDATE ingredientes SET stock_disponible_g = stock_disponible_g - ? WHERE id_ingrediente = ?";
            try (PreparedStatement psStock = conn.prepareStatement(sqlUpdateStock)) {
                for (Map.Entry<Integer, Integer> entry : consumoPorIngrediente.entrySet()) {
                    psStock.setInt(1, entry.getValue());
                    psStock.setInt(2, entry.getKey());
                    psStock.addBatch();
                }
                psStock.executeBatch();
            }

            // 4. Insertar cabecera de comanda
            String sqlComanda = "INSERT INTO comandas (numero_mesa, fecha_hora, estado, precio_total) VALUES (?, ?, ?, ?)";
            int idComandaGenerado;
            try (PreparedStatement psComanda = conn.prepareStatement(sqlComanda, Statement.RETURN_GENERATED_KEYS)) {
                psComanda.setInt(1, comanda.getNumeroMesa());
                Timestamp fh = (comanda.getFechaHora() != null) ? comanda.getFechaHora() : new Timestamp(System.currentTimeMillis());
                psComanda.setTimestamp(2, fh);
                psComanda.setString(3, (comanda.getEstado() != null) ? comanda.getEstado() : "PENDIENTE");
                psComanda.setDouble(4, comanda.calcularPrecioTotalComanda());

                int filas = psComanda.executeUpdate();
                if (filas == 0) {
                    conn.rollback();
                    return false;
                }

                try (ResultSet rs = psComanda.getGeneratedKeys()) {
                    if (rs.next()) {
                        idComandaGenerado = rs.getInt(1);
                        comanda.setIdComanda(idComandaGenerado);
                    } else {
                        conn.rollback();
                        return false;
                    }
                }
            }

            // 5. Insertar boles personalizados y sus líneas (bol_ingredientes)
            if (comanda.getBoles() != null && !comanda.getBoles().isEmpty()) {
                String sqlBol = "INSERT INTO boles_personalizados (id_comanda, fecha_creacion, precio_total, " +
                                "calorias_totales, proteinas_totales, carbohidratos_totales, grasas_totales) " +
                                "VALUES (?, ?, ?, ?, ?, ?, ?)";
                String sqlBolIng = "INSERT INTO bol_ingredientes (id_bol, id_ingrediente, cantidad_g) VALUES (?, ?, ?)";

                for (BolPersonalizado bol : comanda.getBoles()) {
                    int idBolGenerado;
                    try (PreparedStatement psBol = conn.prepareStatement(sqlBol, Statement.RETURN_GENERATED_KEYS)) {
                        psBol.setInt(1, idComandaGenerado);
                        Timestamp fc = (bol.getFechaCreacion() != null) ? bol.getFechaCreacion() : new Timestamp(System.currentTimeMillis());
                        psBol.setTimestamp(2, fc);
                        psBol.setDouble(3, bol.getPrecioTotal());
                        psBol.setDouble(4, bol.getCaloriasTotales());
                        psBol.setDouble(5, bol.getProteinasTotales());
                        psBol.setDouble(6, bol.getCarbohidratosTotales());
                        psBol.setDouble(7, bol.getGrasasTotales());

                        psBol.executeUpdate();
                        try (ResultSet rsBol = psBol.getGeneratedKeys()) {
                            if (rsBol.next()) {
                                idBolGenerado = rsBol.getInt(1);
                                bol.setIdBol(idBolGenerado);
                            } else {
                                conn.rollback();
                                return false;
                            }
                        }
                    }

                    // Insertar líneas del bol
                    if (bol.getLineasIngredientes() != null && !bol.getLineasIngredientes().isEmpty()) {
                        try (PreparedStatement psBolIng = conn.prepareStatement(sqlBolIng)) {
                            for (LineaBol lb : bol.getLineasIngredientes()) {
                                psBolIng.setInt(1, idBolGenerado);
                                psBolIng.setInt(2, lb.getIngrediente().getIdIngrediente());
                                psBolIng.setInt(3, lb.getCantidadGramos());
                                psBolIng.addBatch();
                            }
                            psBolIng.executeBatch();
                        }
                    }
                }
            }

            // 6. Agrupar platos fijos repetidos e insertar en comanda_platos_fijos
            if (comanda.getPlatosFijos() != null && !comanda.getPlatosFijos().isEmpty()) {
                Map<Integer, Integer> cantidadPorPlatoFijo = new HashMap<>();
                for (PlatoFijo pf : comanda.getPlatosFijos()) {
                    cantidadPorPlatoFijo.merge(pf.getIdPlatoFijo(), 1, Integer::sum);
                }

                String sqlPlatoFijo = "INSERT INTO comanda_platos_fijos (id_comanda, id_plato_fijo, cantidad) VALUES (?, ?, ?)";
                try (PreparedStatement psPF = conn.prepareStatement(sqlPlatoFijo)) {
                    for (Map.Entry<Integer, Integer> entry : cantidadPorPlatoFijo.entrySet()) {
                        psPF.setInt(1, idComandaGenerado);
                        psPF.setInt(2, entry.getKey());
                        psPF.setInt(3, entry.getValue());
                        psPF.addBatch();
                    }
                    psPF.executeBatch();
                }
            }

            // Confirmar transacción
            conn.commit();
            LOGGER.info("Comanda #" + idComandaGenerado + " (Mesa " + comanda.getNumeroMesa() + ") registrada con éxito.");
            return true;
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error en la transacción al registrar comanda", e);
            if (conn != null) {
                try {
                    conn.rollback();
                } catch (SQLException ex) {
                    LOGGER.log(Level.SEVERE, "Error al hacer rollback de comanda", ex);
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
     * Lista las comandas no ocultas ({@code oculto = 0}), de la más reciente a la más antigua.
     * Solo carga la cabecera (mesa, estado, fecha y total), no los productos.
     *
     * @return comandas; lista vacía si hay error
     */
    @Override
    public List<Comanda> findAll() {
        List<Comanda> lista = new ArrayList<>();
        String sql = "SELECT id_comanda, numero_mesa, fecha_hora, estado, precio_total " +
                     "FROM comandas WHERE oculto = 0 ORDER BY fecha_hora DESC";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                Comanda c = new Comanda(
                        rs.getInt("id_comanda"),
                        rs.getInt("numero_mesa"),
                        rs.getString("estado"),
                        rs.getTimestamp("fecha_hora")
                );
                c.setPrecioTotalPersistido(rs.getDouble("precio_total"));
                lista.add(c);
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error al listar todas las comandas", e);
        }
        return lista;
    }

    /**
     * Cambia el estado de una comanda (PENDIENTE, EN_PREPARACION, SERVIDO...).
     *
     * @param idComanda   identificador de la comanda
     * @param nuevoEstado nuevo estado
     * @return {@code true} si se actualizó alguna fila
     */
    @Override
    public boolean updateEstado(int idComanda, String nuevoEstado) {
        String sql = "UPDATE comandas SET estado = ? WHERE id_comanda = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, nuevoEstado);
            ps.setInt(2, idComanda);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error al actualizar estado de la comanda #" + idComanda, e);
            return false;
        }
    }

    /**
     * Busca la cabecera de una comanda por su identificador.
     *
     * @param idComanda identificador
     * @return la comanda con su total guardado, o {@code null} si no existe
     */
    @Override
    public Comanda findById(int idComanda) {
        String sql = "SELECT id_comanda, numero_mesa, fecha_hora, estado, precio_total " +
                     "FROM comandas WHERE id_comanda = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, idComanda);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Comanda c = new Comanda(
                            rs.getInt("id_comanda"),
                            rs.getInt("numero_mesa"),
                            rs.getString("estado"),
                            rs.getTimestamp("fecha_hora")
                    );
                    c.setPrecioTotalPersistido(rs.getDouble("precio_total"));
                    return c;
                }
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error al buscar comanda por ID: " + idComanda, e);
        }
        return null;
    }

    /**
     * Archiva (borrado lógico, {@code oculto = 1}) todas las comandas de una mesa al cerrar su sesión (RN-10).
     * No borra nada: el historial sigue contando para la facturación.
     *
     * @param numeroMesa número de mesa
     * @return {@code true} si la operación se ejecutó sin error
     */
    @Override
    public boolean ocultarComandasPorMesa(int numeroMesa) {
        String sql = "UPDATE comandas SET oculto = 1 WHERE numero_mesa = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, numeroMesa);
            ps.executeUpdate();
            return true;
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error al ocultar comandas de la mesa " + numeroMesa, e);
            return false;
        }
    }

    /**
     * Calcula el resumen de ventas de hoy para la pantalla P11: número de comandas, facturación
     * (sin contar las canceladas), ticket medio y plato más vendido.
     *
     * @return mapa con las claves {@code facturacionTotal}, {@code totalComandas}, {@code ticketMedio}
     *         y {@code productoMasVendido}; valores a 0 si no hay ventas
     */
    @Override
    public Map<String, Object> obtenerResumenDiario() {
        Map<String, Object> resumen = new HashMap<>();
        double facturacionTotal = 0.0;
        int totalComandas = 0;
        String productoMasVendido = "Sin ventas hoy";

        String sqlTotales = "SELECT COUNT(*) AS total_comandas, COALESCE(SUM(precio_total), 0) AS facturacion_total " +
                            "FROM comandas WHERE DATE(fecha_hora) = CURDATE() AND estado <> 'CANCELADO'";

        String sqlTopPlato = "SELECT pf.nombre, COALESCE(SUM(cpf.cantidad), 0) AS total_uds " +
                             "FROM comanda_platos_fijos cpf " +
                             "INNER JOIN comandas c ON cpf.id_comanda = c.id_comanda " +
                             "INNER JOIN platos_fijos pf ON cpf.id_plato_fijo = pf.id_plato_fijo " +
                             "WHERE DATE(c.fecha_hora) = CURDATE() AND c.estado <> 'CANCELADO' " +
                             "GROUP BY pf.id_plato_fijo, pf.nombre " +
                             "ORDER BY total_uds DESC LIMIT 1";

        String sqlTotalBoles = "SELECT COUNT(*) AS total_boles " +
                               "FROM boles_personalizados bp " +
                               "INNER JOIN comandas c ON bp.id_comanda = c.id_comanda " +
                               "WHERE DATE(c.fecha_hora) = CURDATE() AND c.estado <> 'CANCELADO'";

        try (Connection conn = DatabaseConnection.getConnection()) {
            try (PreparedStatement ps = conn.prepareStatement(sqlTotales);
                 ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    totalComandas = rs.getInt("total_comandas");
                    facturacionTotal = rs.getDouble("facturacion_total");
                }
            }

            String topPlatoNombre = null;
            int topPlatoUds = 0;
            try (PreparedStatement ps = conn.prepareStatement(sqlTopPlato);
                 ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    topPlatoNombre = rs.getString("nombre");
                    topPlatoUds = rs.getInt("total_uds");
                }
            }

            int totalBoles = 0;
            try (PreparedStatement ps = conn.prepareStatement(sqlTotalBoles);
                 ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    totalBoles = rs.getInt("total_boles");
                }
            }

            if (totalBoles > 0 || topPlatoUds > 0) {
                if (totalBoles >= topPlatoUds) {
                    productoMasVendido = "Bol Personalizado (" + totalBoles + ")";
                } else {
                    productoMasVendido = topPlatoNombre + " (" + topPlatoUds + ")";
                }
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error al calcular resumen diario de ventas", e);
        }

        double ticketMedio = (totalComandas > 0) ? (facturacionTotal / totalComandas) : 0.0;
        resumen.put("facturacionTotal", facturacionTotal);
        resumen.put("totalComandas", totalComandas);
        resumen.put("ticketMedio", ticketMedio);
        resumen.put("productoMasVendido", productoMasVendido);
        return resumen;
    }

    /**
     * Lista todas las comandas de hoy (incluidas las ocultas y canceladas) para el registro diario.
     *
     * @return comandas de hoy, de la más reciente a la más antigua
     */
    @Override
    public List<Comanda> listarComandasDeHoy() {
        List<Comanda> lista = new ArrayList<>();
        String sql = "SELECT id_comanda, numero_mesa, fecha_hora, estado, precio_total " +
                     "FROM comandas WHERE DATE(fecha_hora) = CURDATE() ORDER BY fecha_hora DESC";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                Comanda c = new Comanda(
                        rs.getInt("id_comanda"),
                        rs.getInt("numero_mesa"),
                        rs.getString("estado"),
                        rs.getTimestamp("fecha_hora")
                );
                c.setPrecioTotalPersistido(rs.getDouble("precio_total"));
                lista.add(c);
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error al listar comandas de hoy", e);
        }
        return lista;
    }

    /**
     * Cancela una comanda solo si sigue en PENDIENTE y devuelve su stock, en una transacción:
     * <ol>
     * <li>{@code UPDATE ... WHERE estado = 'PENDIENTE'}: si cocina ya la empezó, no se cancela (control de concurrencia).</li>
     * <li>Calcula los gramos consumidos por sus boles y platos fijos.</li>
     * <li>Devuelve esos gramos al stock de cada ingrediente.</li>
     * </ol>
     *
     * @param idComanda identificador de la comanda
     * @return {@code true} si se canceló; {@code false} si ya no estaba pendiente o hubo error
     */
    @Override
    public boolean cancelarComandaSiPendiente(int idComanda) {
        String sqlUpdateComanda = "UPDATE comandas SET estado = 'CANCELADO', oculto = 1 WHERE id_comanda = ? AND estado = 'PENDIENTE'";
        String sqlIngBoles = "SELECT bi.id_ingrediente, SUM(bi.cantidad_g) AS total_g " +
                             "FROM bol_ingredientes bi " +
                             "INNER JOIN boles_personalizados bp ON bi.id_bol = bp.id_bol " +
                             "WHERE bp.id_comanda = ? " +
                             "GROUP BY bi.id_ingrediente";
        String sqlIngPlatos = "SELECT pfi.id_ingrediente, SUM(pfi.cantidad_g_base * cpf.cantidad) AS total_g " +
                              "FROM comanda_platos_fijos cpf " +
                              "INNER JOIN plato_fijo_ingredientes pfi ON cpf.id_plato_fijo = pfi.id_plato_fijo " +
                              "WHERE cpf.id_comanda = ? " +
                              "GROUP BY pfi.id_ingrediente";
        String sqlRestoreStock = "UPDATE ingredientes SET stock_disponible_g = stock_disponible_g + ? WHERE id_ingrediente = ?";

        Connection conn = null;
        try {
            conn = DatabaseConnection.getConnection();
            conn.setAutoCommit(false);

            // 1. Control de concurrencia: actualizar solo si sigue en PENDIENTE
            int updated;
            try (PreparedStatement psUpd = conn.prepareStatement(sqlUpdateComanda)) {
                psUpd.setInt(1, idComanda);
                updated = psUpd.executeUpdate();
            }

            if (updated == 0) {
                conn.rollback();
                return false;
            }

            // 2. Recuperar todos los ingredientes consumidos (boles + platos fijos)
            Map<Integer, Integer> gramosARestaurar = new HashMap<>();

            try (PreparedStatement psBoles = conn.prepareStatement(sqlIngBoles)) {
                psBoles.setInt(1, idComanda);
                try (ResultSet rs = psBoles.executeQuery()) {
                    while (rs.next()) {
                        gramosARestaurar.merge(rs.getInt("id_ingrediente"), rs.getInt("total_g"), Integer::sum);
                    }
                }
            }

            try (PreparedStatement psPlatos = conn.prepareStatement(sqlIngPlatos)) {
                psPlatos.setInt(1, idComanda);
                try (ResultSet rs = psPlatos.executeQuery()) {
                    while (rs.next()) {
                        gramosARestaurar.merge(rs.getInt("id_ingrediente"), rs.getInt("total_g"), Integer::sum);
                    }
                }
            }

            // 3. Devolver los gramos al stock de ingredientes
            if (!gramosARestaurar.isEmpty()) {
                try (PreparedStatement psStock = conn.prepareStatement(sqlRestoreStock)) {
                    for (Map.Entry<Integer, Integer> entry : gramosARestaurar.entrySet()) {
                        psStock.setInt(1, entry.getValue());
                        psStock.setInt(2, entry.getKey());
                        psStock.addBatch();
                    }
                    psStock.executeBatch();
                }
            }

            conn.commit();
            return true;
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error al cancelar la comanda #" + idComanda, e);
            if (conn != null) {
                try {
                    conn.rollback();
                } catch (SQLException ex) {
                    LOGGER.log(Level.SEVERE, "Error en rollback al cancelar comanda", ex);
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
}
