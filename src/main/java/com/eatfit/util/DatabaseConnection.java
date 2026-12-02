package com.eatfit.util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Gestor centralizado de conexiones JDBC puro a la base de datos MySQL de
 * EatFit Restaurant.
 * Implementa obtención de conexiones con credenciales dinámicas provistas por
 * {@link ConfigLoader}.
 */
public final class DatabaseConnection {

    /** Registro de mensajes (java.util.logging) de esta clase. */
    private static final Logger LOGGER = Logger.getLogger(DatabaseConnection.class.getName());
    /** Clase del driver JDBC de MySQL 8 (mysql-connector-j). */
    private static final String DRIVER_CLASS = "com.mysql.cj.jdbc.Driver";

    static {
        try {
            Class.forName(DRIVER_CLASS);
            LOGGER.log(Level.FINE, "Driver JDBC {0} cargado con éxito.", DRIVER_CLASS);
        } catch (ClassNotFoundException e) {
            LOGGER.log(Level.SEVERE, "No se encontró el driver JDBC de MySQL (" + DRIVER_CLASS + ") en el classpath.",
                    e);
        }
    }

    /** Constructor privado: clase de utilidad con métodos estáticos, no se instancia. */
    private DatabaseConnection() {
        // Clase de utilidad estática
    }

    /**
     * Obtiene una nueva conexión a la base de datos según la configuración activa.
     *
     * @return Conexión JDBC activa
     * @throws SQLException Si ocurre un error de autenticación, red o base de datos
     *                      no disponible
     */
    public static Connection getConnection() throws SQLException {
        String url = ConfigLoader.getDbUrl();
        String user = ConfigLoader.getDbUser();
        String password = ConfigLoader.getDbPassword();

        try {
            return DriverManager.getConnection(url, user, password);
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE,
                    "Error al establecer conexión con la base de datos MySQL en URL: " + url + " con usuario: " + user,
                    e);
            throw e;
        }
    }

    /**
     * Verifica si la conexión con el servidor MySQL es operativa.
     *
     * @return {@code true} si la conexión y un ping simple son exitosos,
     *         {@code false} en caso contrario
     */
    public static boolean testConnection() {
        try (Connection conn = getConnection()) {
            boolean valid = conn != null && conn.isValid(2);
            if (valid) {
                LOGGER.info("Conexión con MySQL ('eatfit_db') verificada con éxito.");
            }
            return valid;
        } catch (SQLException e) {
            LOGGER.log(Level.WARNING, "Prueba de conexión fallida contra MySQL: {0}", e.getMessage());
            return false;
        }
    }

    /**
     * Cierra de forma segura recursos JDBC (Connection, Statement, ResultSet)
     * ignorando excepciones secundarias.
     *
     * @param closeables Recursos a cerrar
     */
    public static void closeQuietly(AutoCloseable... closeables) {
        if (closeables == null)
            return;
        for (AutoCloseable c : closeables) {
            if (c != null) {
                try {
                    c.close();
                } catch (Exception e) {
                    LOGGER.log(Level.FINEST, "Error cerrando recurso JDBC", e);
                }
            }
        }
    }
}
