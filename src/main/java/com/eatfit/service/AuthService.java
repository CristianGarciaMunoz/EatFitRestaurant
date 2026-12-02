package com.eatfit.service;

import com.eatfit.dao.AdministradorDAO;
import com.eatfit.dao.AdministradorDAOImpl;
import com.eatfit.model.Administrador;
import org.mindrot.jbcrypt.BCrypt;

import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Servicio encargado de la autenticación de administradores, verificación de contraseñas
 * mediante jBCrypt y control de seguridad contra intentos fallidos reiterados (RNF-05, CU-06, CL-13).
 */
public class AuthService {

    /** Registro de mensajes (java.util.logging) de esta clase. */
    private static final Logger LOGGER = Logger.getLogger(AuthService.class.getName());
    /** Intentos de login fallidos seguidos que provocan el bloqueo (CL-13). */
    public static final int MAX_INTENTOS_FALLIDOS = 3;
    /** Duración del bloqueo tras superar los intentos fallidos, en milisegundos (60 s, CL-13). */
    public static final long TIEMPO_BLOQUEO_MS = 60_000L; // 60 segundos (CL-13)

    private final AdministradorDAO administradorDAO;
    private int intentosFallidosConsecutivos = 0;
    private long bloqueoHastaTimestamp = 0L;

    /** Crea el servicio con el DAO de administradores real. */
    public AuthService() {
        this.administradorDAO = new AdministradorDAOImpl();
    }

    /**
     * Crea el servicio recibiendo el DAO (inyección de dependencias, útil en pruebas).
     *
     * @param administradorDAO DAO para buscar administradores
     */
    public AuthService(AdministradorDAO administradorDAO) {
        this.administradorDAO = (administradorDAO != null) ? administradorDAO : new AdministradorDAOImpl();
    }

    /**
     * Autentica a un administrador validando sus credenciales contra el hash BCrypt de la base de datos.
     * Gestiona el bloqueo de 60 segundos tras 3 intentos consecutivos fallidos (CL-13).
     *
     * @param usuario Nombre de usuario
     * @param passwordPlano Contraseña o PIN en texto claro introducido en la interfaz
     * @return {@code true} si las credenciales son válidas
     * @throws IllegalStateException Si el acceso se encuentra temporalmente bloqueado por superar los intentos máximos (CL-13)
     */
    public synchronized boolean autenticar(String usuario, String passwordPlano) {
        long ahora = System.currentTimeMillis();

        // 1. Verificar si está activo el bloqueo temporal
        if (ahora < bloqueoHastaTimestamp) {
            long segundosRestantes = Math.max(1, (bloqueoHastaTimestamp - ahora) / 1000);
            String mensaje = "Acceso bloqueado temporalmente por intentos fallidos reiterados (CL-13). Espera "
                    + segundosRestantes + " segundos.";
            LOGGER.warning(mensaje);
            throw new IllegalStateException(mensaje);
        }

        if (usuario == null || usuario.trim().isEmpty() || passwordPlano == null || passwordPlano.isEmpty()) {
            registrarFallo();
            return false;
        }

        // 2. Buscar usuario en base de datos
        Administrador admin = administradorDAO.findByUsuario(usuario.trim());
        if (admin == null || admin.getPasswordHash() == null) {
            LOGGER.log(Level.WARNING, "Intento de inicio de sesión con usuario inexistente: {0}", usuario);
            registrarFallo();
            return false;
        }

        // 3. Comprobar password con BCrypt (RNF-05)
        try {
            boolean passwordCorrecta = BCrypt.checkpw(passwordPlano, admin.getPasswordHash());
            if (passwordCorrecta) {
                // Éxito: restablecer contadores de seguridad
                intentosFallidosConsecutivos = 0;
                bloqueoHastaTimestamp = 0L;
                LOGGER.log(Level.INFO, "Autenticación exitosa para el administrador: {0}", usuario);
                return true;
            } else {
                LOGGER.log(Level.WARNING, "Contraseña incorrecta para el administrador: {0}", usuario);
                registrarFallo();
                return false;
            }
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Error al verificar hash BCrypt para usuario: " + usuario, e);
            registrarFallo();
            return false;
        }
    }

    /**
     * Incrementa el contador de fallos y activa el temporizador de bloqueo si se alcanzan 3 intentos (CL-13).
     */
    private void registrarFallo() {
        intentosFallidosConsecutivos++;
        if (intentosFallidosConsecutivos >= MAX_INTENTOS_FALLIDOS) {
            bloqueoHastaTimestamp = System.currentTimeMillis() + TIEMPO_BLOQUEO_MS;
            intentosFallidosConsecutivos = 0;
            LOGGER.warning("Se ha alcanzado el límite de 3 intentos fallidos consecutivos. Sistema bloqueado durante 60 segundos (CL-13).");
        }
    }

    /**
     * Indica si el sistema de autenticación está bloqueado actualmente por fallos reiterados.
     */
    public synchronized boolean estaBloqueado() {
        return System.currentTimeMillis() < bloqueoHastaTimestamp;
    }

    /**
     * Devuelve el número de segundos restantes de bloqueo.
     */
    public synchronized long getSegundosBloqueoRestantes() {
        long ahora = System.currentTimeMillis();
        if (ahora >= bloqueoHastaTimestamp) {
            return 0;
        }
        return Math.max(1, (bloqueoHastaTimestamp - ahora) / 1000);
    }

    /** @return número de intentos de login fallidos seguidos desde el último acierto */
    public synchronized int getIntentosFallidosConsecutivos() {
        return intentosFallidosConsecutivos;
    }
}
