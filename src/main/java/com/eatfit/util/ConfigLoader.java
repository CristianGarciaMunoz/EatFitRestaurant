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

    private static final Logger LOGGER = Logger.getLogger(ConfigLoader.class.getName());
    private static final String CONFIG_FILE = "config.properties";
    private static final Properties PROPERTIES = new Properties();
    private static boolean loaded = false;

    static {
        loadProperties();
    }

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
     *
     * @param key clave de la propiedad
     * @return valor asociado o {@code null} si no existe
     */
    public static String getProperty(String key) {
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
    public static String getDbUrl() {
        return getProperty("db.url",
                "jdbc:mysql://localhost:3306/eatfit_db?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true");
    }

    public static String getDbUser() {
        return getProperty("db.user", "root");
    }

    public static String getDbPassword() {
        return getProperty("db.password", "");
    }

    public static String getGeminiApiKey() {
        return getProperty("gemini.api.key", "");
    }

    public static String getGeminiModel() {
        return getProperty("gemini.model", "gemini-2.5-flash");
    }

    public static boolean isLoaded() {
        return loaded;
    }
}
