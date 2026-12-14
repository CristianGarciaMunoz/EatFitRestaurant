package com.eatfit.util;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Utilidad encargada de cargar de forma centralizada la configuración del
 * sistema
 * desde el archivo {@code config.properties} ubicado en el classpath.
 */
public final class ConfigLoader {

    /** Registro de mensajes (java.util.logging) de esta clase. */
    private static final Logger LOGGER = Logger.getLogger(ConfigLoader.class.getName());
    /** Nombre del archivo de configuración que se busca en el classpath ({@code src/main/resources}). */
    private static final String CONFIG_FILE = "config.properties";
    /** Propiedades leídas del archivo de configuración. */
    private static final Properties PROPERTIES = new Properties();
    private static boolean loaded = false;

    static {
        loadProperties();
    }

    /** Constructor privado: clase de utilidad con métodos estáticos, no se instancia. */
    private ConfigLoader() {
        // Clase de utilidad estática
    }

    /**
     * Carga el archivo de propiedades desde el classpath.
     */
    private static synchronized void loadProperties() {
        try (InputStream input = ConfigLoader.class.getClassLoader().getResourceAsStream(CONFIG_FILE)) {
            if (input == null) {
                LOGGER.log(Level.WARNING,
                        "El archivo ''{0}'' no se encontró en el classpath (src/main/resources/). "
                                + "Asegúrate de copiar ''config.properties.example'' como ''config.properties'' y configurar tus credenciales.",
                        CONFIG_FILE);
                loaded = false;
                return;
            }
            PROPERTIES.load(input);
            loaded = true;
            LOGGER.log(Level.INFO, "Configuración cargada correctamente desde ''{0}''.", CONFIG_FILE);
        } catch (IOException e) {
            LOGGER.log(Level.SEVERE, "Error crítico al leer el archivo de configuración: " + CONFIG_FILE, e);
            loaded = false;
        }
    }

    /**
     * Obtiene el valor de una propiedad.
     * <p>
     * Si existe una propiedad de sistema de la JVM con la misma clave
     * (por ejemplo {@code -Ddb.url=...}), tiene prioridad sobre el archivo.
     * Las pruebas de integración lo usan para apuntar a la base de datos de
     * pruebas {@code eatfit_test} sin tocar la base de datos real.
     *
     * @param key clave de la propiedad
     * @return valor asociado o {@code null} si no existe
     */
    public static String getProperty(String key) {
        String sistema = System.getProperty(key);
        if (sistema != null && !sistema.isBlank()) {
            return sistema;
        }
        if (!loaded) {
            loadProperties();
        }
        return PROPERTIES.getProperty(key);
    }

    /**
     * Obtiene el valor de una propiedad con un valor por defecto en caso de no
     * encontrarse.
     *
     * @param key          clave de la propiedad
     * @param defaultValue valor devuelto si la clave no existe o está vacía
     * @return valor de la propiedad o defaultValue
     */
    public static String getProperty(String key, String defaultValue) {
        String val = getProperty(key);
        return (val != null && !val.trim().isEmpty()) ? val : defaultValue;
    }

    // Getters específicos de alta frecuencia
    /**
     * @return URL JDBC de la base de datos ({@code db.url}); por defecto {@code localhost:3306/eatfit_db}
     */
    public static String getDbUrl() {
        return getProperty("db.url",
                "jdbc:mysql://localhost:3306/eatfit_db?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true");
    }

    /** @return usuario de MySQL ({@code db.user}); por defecto {@code root} */
    public static String getDbUser() {
        return getProperty("db.user", "root");
    }

    /** @return contraseña de MySQL ({@code db.password}); por defecto vacía */
    public static String getDbPassword() {
        return getProperty("db.password", "");
    }

    /**
     * @return clave de la API de Google Gemini ({@code gemini.api.key}); vacía si no está configurada
     */
    public static String getGeminiApiKey() {
        return getProperty("gemini.api.key", "");
    }

    /** @return modelo de Gemini a usar ({@code gemini.model}); por defecto {@code gemini-2.5-flash} */
    public static String getGeminiModel() {
        return getProperty("gemini.model", "gemini-2.5-flash");
    }

    /** @return {@code true} si se encontró y leyó correctamente {@code config.properties} */
    public static boolean isLoaded() {
        return loaded;
    }
}
