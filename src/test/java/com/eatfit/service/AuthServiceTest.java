package com.eatfit.service;

import com.eatfit.model.Administrador;
import com.eatfit.support.FakeDAOs;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.mindrot.jbcrypt.BCrypt;

import java.lang.reflect.Field;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Funcionalidad 3: acceso de administración.
 * <p>
 * Reglas de negocio comprobadas:
 * <ul>
 *   <li>Las contraseñas se verifican contra su hash BCrypt y nunca en texto plano.</li>
 *   <li>Tras 3 intentos fallidos consecutivos, el acceso se bloquea 60 segundos.</li>
 *   <li>Durante el bloqueo se rechaza incluso la contraseña correcta.</li>
 *   <li>Un acceso correcto pone a cero el contador de fallos.</li>
 *   <li>Usuario o contraseña vacíos cuentan como intento fallido y no consultan la base de datos.</li>
 * </ul>
 */
@DisplayName("Funcionalidad 3 · Autenticación del administrador")
class AuthServiceTest {

    private static final String PASSWORD = "Admin1234";
    /** Hash generado con coste 4 para que las pruebas sean rápidas. */
    private static final String HASH = BCrypt.hashpw(PASSWORD, BCrypt.gensalt(4));

    private FakeDAOs.AdministradorDAOFalso dao;
    private AuthService auth;

    @BeforeEach
    void preparar() {
        dao = new FakeDAOs.AdministradorDAOFalso();
        dao.admins.put("admin", new Administrador(1, "admin", HASH, "Administrador"));
        auth = new AuthService(dao);
    }

    /**
     * Fuerza el fin del bloqueo sin esperar 60 segundos reales.
     *
     * @throws Exception si no se puede acceder al campo privado
     */
    private void expirarBloqueo() throws Exception {
        Field f = AuthService.class.getDeclaredField("bloqueoHastaTimestamp");
        f.setAccessible(true);
        f.setLong(auth, System.currentTimeMillis() - 1);
    }

    @Test
    @DisplayName("CP60 Usuario y contraseña correctos permiten el acceso")
    void loginCorrecto() {
        assertTrue(auth.autenticar("admin", PASSWORD));
        assertEquals(0, auth.getIntentosFallidosConsecutivos());
    }

    @Test
    @DisplayName("CP61 [IA] Espacios alrededor del usuario se ignoran")
    void usuarioConEspacios() {
        assertTrue(auth.autenticar("  admin  ", PASSWORD));
    }

    @Test
    @DisplayName("CP62 Contraseña incorrecta: false y suma un intento fallido")
    void passwordIncorrecta() {
        assertFalse(auth.autenticar("admin", "otra"));
        assertEquals(1, auth.getIntentosFallidosConsecutivos());
    }

    @Test
    @DisplayName("CP63 Usuario inexistente: false y suma un intento fallido")
    void usuarioInexistente() {
        assertFalse(auth.autenticar("fantasma", PASSWORD));
        assertEquals(1, auth.getIntentosFallidosConsecutivos());
    }

    @ParameterizedTest(name = "CP64 usuario=[{0}] password=[{1}]")
    @CsvSource(value = {"NULL, Admin1234", "'', Admin1234", "'   ', Admin1234", "admin, NULL", "admin, ''"},
            nullValues = "NULL")
    @DisplayName("CP64 Campos nulos o vacíos se rechazan sin consultar la base de datos")
    void camposVacios(String usuario, String password) {
        assertFalse(auth.autenticar(usuario, password));
        assertEquals(0, dao.consultas);
        assertEquals(1, auth.getIntentosFallidosConsecutivos());
    }

    @Test
    @DisplayName("CP65 [IA] La contraseña distingue mayúsculas y minúsculas")
    void mayusculas() {
        assertFalse(auth.autenticar("admin", "admin1234"));
    }

    @Test
    @DisplayName("CP66 Límite: 2 fallos no bloquean; el 3º sí")
    void limiteIntentos() {
        auth.autenticar("admin", "x");
        auth.autenticar("admin", "x");
        assertFalse(auth.estaBloqueado());
        auth.autenticar("admin", "x");
        assertTrue(auth.estaBloqueado());
        long restantes = auth.getSegundosBloqueoRestantes();
        assertTrue(restantes > 0 && restantes <= 60, "Quedan entre 1 y 60 s: " + restantes);
    }

    @Test
    @DisplayName("CP67 Durante el bloqueo se rechaza incluso la contraseña correcta")
    void bloqueoRechazaCorrecta() {
        for (int i = 0; i < AuthService.MAX_INTENTOS_FALLIDOS; i++) {
            auth.autenticar("admin", "x");
        }
        IllegalStateException ex = assertThrows(IllegalStateException.class,
                () -> auth.autenticar("admin", PASSWORD));
        assertTrue(ex.getMessage().contains("bloqueado"));
    }

    @Test
    @DisplayName("CP68 Un acceso correcto pone el contador de fallos a cero")
    void exitoReinicia() {
        auth.autenticar("admin", "x");
        auth.autenticar("admin", "x");
        assertTrue(auth.autenticar("admin", PASSWORD));
        auth.autenticar("admin", "x");
        assertFalse(auth.estaBloqueado(), "Tras el éxito el contador empieza de nuevo");
        assertEquals(1, auth.getIntentosFallidosConsecutivos());
    }

    @Test
    @DisplayName("CP69 [IA] Al terminar el bloqueo se puede volver a entrar")
    void finDeBloqueo() throws Exception {
        for (int i = 0; i < 3; i++) {
            auth.autenticar("admin", "x");
        }
        expirarBloqueo();
        assertFalse(auth.estaBloqueado());
        assertEquals(0, auth.getSegundosBloqueoRestantes());
        assertTrue(auth.autenticar("admin", PASSWORD));
    }

    @Test
    @DisplayName("CP70 [IA] Hash corrupto en la BD: no entra ni lanza excepción, cuenta como fallo")
    void hashCorrupto() {
        dao.admins.put("roto", new Administrador(2, "roto", "no-es-un-hash", "Roto"));
        assertFalse(auth.autenticar("roto", "loquesea"));
        assertEquals(1, auth.getIntentosFallidosConsecutivos());
    }

    @Test
    @DisplayName("CP71 [IA] Escribir el hash como contraseña no da acceso")
    void hashComoPassword() {
        assertFalse(auth.autenticar("admin", HASH));
    }
}
