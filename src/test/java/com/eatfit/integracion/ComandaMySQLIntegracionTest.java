package com.eatfit.integracion;

import com.eatfit.dao.AdministradorDAOImpl;
import com.eatfit.dao.ComandaDAOImpl;
import com.eatfit.dao.IngredienteDAOImpl;
import com.eatfit.model.BolPersonalizado;
import com.eatfit.model.Comanda;
import com.eatfit.model.Ingrediente;
import com.eatfit.service.AuthService;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.Properties;

import static org.junit.jupiter.api.Assertions.*;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

/**
 * Prueba de integración contra un MySQL real: DAO + transacción + base de datos.
 * <p>
 * <b>Qué la diferencia de las pruebas unitarias:</b> no se simula nada.
 * Se crea desde cero una base de datos de pruebas <b>{@code eatfit_test}</b> con
 * el mismo script {@code docs/modelo-datos/BD.sql} de la aplicación y se
 * comprueba que la transacción de {@link ComandaDAOImpl} descuenta el stock,
 * hace rollback si falta y lo devuelve al cancelar.
 * <p>
 * <b>Seguridad de los datos:</b> nunca se toca {@code eatfit_db}. La base de
 * datos de pruebas se borra y se vuelve a crear antes de cada prueba.
 * <p>
 * <b>Si MySQL no está disponible</b>, las pruebas se marcan como omitidas
 * (skipped) en lugar de fallar, para que {@code mvn test} funcione en
 * cualquier equipo.
 * <p>
 * Las credenciales se leen de {@code src/main/resources/config.properties}
 * (db.user / db.password) o de las propiedades {@code -Dtest.db.user},
 * {@code -Dtest.db.password} y {@code -Dtest.db.host} (por defecto localhost:3306).
 */
@Tag("integracion")
@DisplayName("Integración · Comandas y stock contra MySQL (base de datos eatfit_test)")
class ComandaMySQLIntegracionTest {

    private static final String BD_PRUEBAS = "eatfit_test";
    private static final String PARAMS = "?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true";
    private static String host;
    private static String usuario;
    private static String password;
    private static boolean mysqlDisponible;

    /** Lee la configuración y comprueba si hay un MySQL al que conectarse. */
    @BeforeAll
    static void configurar() throws Exception {
        Properties p = new Properties();
        Path cfg = Path.of("src/main/resources/config.properties");
        if (Files.exists(cfg)) {
            try (InputStream in = Files.newInputStream(cfg)) {
                p.load(in);
            }
        }
        host = System.getProperty("test.db.host", "localhost:3306");
        usuario = System.getProperty("test.db.user", p.getProperty("db.user", "root"));
        password = System.getProperty("test.db.password", p.getProperty("db.password", ""));
        try (Connection c = DriverManager.getConnection("jdbc:mysql://" + host + "/" + PARAMS, usuario, password)) {
            mysqlDisponible = c.isValid(2);
        } catch (Exception e) {
            mysqlDisponible = false;
        }
        if (mysqlDisponible) {
            // La aplicación (DatabaseConnection) usará la BD de pruebas durante estas pruebas
            System.setProperty("db.url", "jdbc:mysql://" + host + "/" + BD_PRUEBAS + PARAMS);
            System.setProperty("db.user", usuario);
            System.setProperty("db.password", password);
        }
    }

    /** Restaura la configuración y elimina la base de datos de pruebas. */
    @AfterAll
    static void limpiar() throws Exception {
        System.clearProperty("db.url");
        System.clearProperty("db.user");
        System.clearProperty("db.password");
        if (mysqlDisponible) {
            ejecutar("DROP DATABASE IF EXISTS " + BD_PRUEBAS);
        }
    }

    /** Crea una base de datos de pruebas limpia con el script oficial, cambiando solo su nombre. */
    @BeforeEach
    void recrearBaseDeDatos() throws Exception {
        assumeTrue(mysqlDisponible, "MySQL no disponible: se omiten las pruebas de integración");
        String script = Files.readString(Path.of("docs/modelo-datos/BD.sql"), StandardCharsets.UTF_8)
                .replace("eatfit_db", BD_PRUEBAS);
        assertFalse(script.contains("eatfit_db"), "El script nunca debe tocar la base de datos real");
        StringBuilder sinComentarios = new StringBuilder();
        for (String linea : script.split("\n")) {
            if (!linea.trim().startsWith("--")) {
                sinComentarios.append(linea).append('\n');
            }
        }
        try (Connection c = DriverManager.getConnection("jdbc:mysql://" + host + "/" + PARAMS, usuario, password);
             Statement st = c.createStatement()) {
            st.execute("DROP DATABASE IF EXISTS " + BD_PRUEBAS);
            for (String sentencia : sinComentarios.toString().split(";")) {
                if (!sentencia.isBlank()) {
                    st.execute(sentencia);
                }
            }
        }
    }

    /**
     * Ejecuta una sentencia sobre el servidor (sin base de datos seleccionada).
     *
     * @param sql sentencia a ejecutar
     * @throws Exception si falla la conexión o la sentencia
     */
    private static void ejecutar(String sql) throws Exception {
        try (Connection c = DriverManager.getConnection("jdbc:mysql://" + host + "/" + PARAMS, usuario, password);
             Statement st = c.createStatement()) {
            st.execute(sql);
        }
    }

    /**
     * Devuelve un número de la base de datos de pruebas.
     *
     * @param sql consulta que devuelve una sola fila y columna
     * @return el valor leído
     * @throws Exception si falla la consulta
     */
    private static int consultarEntero(String sql) throws Exception {
        try (Connection c = DriverManager.getConnection("jdbc:mysql://" + host + "/" + BD_PRUEBAS + PARAMS, usuario, password);
             Statement st = c.createStatement(); ResultSet rs = st.executeQuery(sql)) {
            rs.next();
            return rs.getInt(1);
        }
    }

    /**
     * Crea una comanda con un bol de un solo ingrediente leído de la base de datos real de pruebas.
     *
     * @param idIngrediente ingrediente a usar
     * @param gramos        gramos del bol
     * @return comanda lista para enviar
     */
    private Comanda comandaConBol(int idIngrediente, int gramos) {
        Ingrediente ing = new IngredienteDAOImpl().findById(idIngrediente);
        assertNotNull(ing, "El ingrediente debe existir en los datos semilla");
        BolPersonalizado bol = new BolPersonalizado();
        bol.agregarIngrediente(ing, gramos);
        Comanda c = new Comanda(3);
        c.agregarBol(bol);
        return c;
    }

    @Test
    @DisplayName("IT01 Enviar una comanda guarda la comanda y descuenta exactamente los gramos del stock")
    void comandaDescuentaStock() throws Exception {
        int stockAntes = consultarEntero("SELECT stock_disponible_g FROM ingredientes WHERE id_ingrediente = 1");
        int comandasAntes = consultarEntero("SELECT COUNT(*) FROM comandas");

        assertTrue(new ComandaDAOImpl().saveConDescuentoStock(comandaConBol(1, 150)));

        assertEquals(stockAntes - 150, consultarEntero("SELECT stock_disponible_g FROM ingredientes WHERE id_ingrediente = 1"));
        assertEquals(comandasAntes + 1, consultarEntero("SELECT COUNT(*) FROM comandas"));
        assertEquals(150, consultarEntero("SELECT SUM(cantidad_g) FROM bol_ingredientes"));
    }

    @Test
    @DisplayName("IT02 Stock insuficiente en la BD: rollback completo, no se guarda nada ni se toca el stock")
    void rollbackSinStock() throws Exception {
        Comanda comanda = comandaConBol(1, 100);                           // el kiosco vio stock suficiente…
        ejecutar("UPDATE " + BD_PRUEBAS + ".ingredientes SET stock_disponible_g = 50 WHERE id_ingrediente = 1"); // …pero otro kiosco lo gastó
        int comandasAntes = consultarEntero("SELECT COUNT(*) FROM comandas");

        IllegalStateException ex = assertThrows(IllegalStateException.class,
                () -> new ComandaDAOImpl().saveConDescuentoStock(comanda));

        assertTrue(ex.getMessage().contains("Stock insuficiente"));
        assertEquals(50, consultarEntero("SELECT stock_disponible_g FROM ingredientes WHERE id_ingrediente = 1"));
        assertEquals(comandasAntes, consultarEntero("SELECT COUNT(*) FROM comandas"));
    }

    @Test
    @DisplayName("IT03 Cancelar una comanda pendiente la marca CANCELADO y devuelve el stock")
    void cancelarDevuelveStock() throws Exception {
        int stockInicial = consultarEntero("SELECT stock_disponible_g FROM ingredientes WHERE id_ingrediente = 1");
        ComandaDAOImpl dao = new ComandaDAOImpl();
        assertTrue(dao.saveConDescuentoStock(comandaConBol(1, 200)));
        int idComanda = consultarEntero("SELECT MAX(id_comanda) FROM comandas");

        assertTrue(dao.cancelarComandaSiPendiente(idComanda));
        assertFalse(dao.cancelarComandaSiPendiente(idComanda), "No se puede cancelar dos veces");

        assertEquals(stockInicial, consultarEntero("SELECT stock_disponible_g FROM ingredientes WHERE id_ingrediente = 1"));
        assertEquals("CANCELADO", dao.findById(idComanda).getEstado());
    }

    @Test
    @DisplayName("IT04 Login real: AuthService + AdministradorDAOImpl + hash BCrypt guardado en MySQL")
    void loginContraBaseDeDatos() {
        AuthService auth = new AuthService(new AdministradorDAOImpl());
        assertTrue(auth.autenticar("admin", "1234"));
        assertFalse(auth.autenticar("admin", "12345"));
        assertFalse(auth.autenticar("' OR '1'='1", "x"), "Una inyección SQL en el usuario no debe dar acceso");
    }
}
