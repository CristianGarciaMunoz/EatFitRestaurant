package com.eatfit;

import java.util.logging.Level;
import java.util.logging.Logger;

import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;

import com.eatfit.util.DatabaseConnection;
import com.eatfit.view.MainFrame;

/**
 * Punto de entrada principal de EatFit Restaurant.
 * Comprueba la conectividad con MySQL (mostrando un diálogo amigable sin
 * provocar crash RNF-10)
 * y lanza la interfaz gráfica Swing en el hilo de despacho de eventos (EDT).
 */
public class Main {

    /** Registro de mensajes (java.util.logging) de esta clase. */
    private static final Logger LOGGER = Logger.getLogger(Main.class.getName());

    /**
     * Punto de entrada de la aplicación.
     * <ol>
     * <li>Aplica el aspecto visual del sistema operativo.</li>
     * <li>Comprueba la conexión con MySQL; si falla, avisa pero abre igualmente la interfaz.</li>
     * <li>Crea y muestra la ventana principal ({@link com.eatfit.view.MainFrame}) en el hilo de Swing (EDT).</li>
     * </ol>
     *
     * @param args argumentos de línea de comandos (no se usan)
     */
    public static void main(String[] args) {
        // Configurar Look & Feel del sistema para una integración nativa limpia
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            LOGGER.log(Level.FINE, "No se pudo establecer el Look and Feel nativo", e);
        }

        // Comprobación de conectividad con MySQL 8.x
        boolean conexionOk = DatabaseConnection.testConnection();
        if (!conexionOk) {
            LOGGER.log(Level.WARNING, "No se pudo establecer conexión con el servidor MySQL ('eatfit_db').");
            JOptionPane.showMessageDialog(null,
                    "No se pudo conectar a la base de datos MySQL ('eatfit_db').\n\n" +
                            "Asegúrate de que el servidor MySQL está en ejecución en el puerto 3306\n" +
                            "y de haber ejecutado el script 'docs/modelo-datos/BD.sql'.\n\n" +
                            "La aplicación se abrirá en modo de interfaz gráfica para su revisión.",
                    "Aviso de Base de Datos (EatFit Restaurant)",
                    JOptionPane.WARNING_MESSAGE);
        } else {
            LOGGER.info("Conexión con la base de datos MySQL verificada con éxito.");
        }

        // Lanzar interfaz gráfica en el Event Dispatch Thread (EDT)
        SwingUtilities.invokeLater(() -> {
            try {
                MainFrame frame = new MainFrame();
                frame.setVisible(true);
                LOGGER.info("EatFit Restaurant iniciado correctamente en resolución 1280x720.");
            } catch (Exception e) {
                LOGGER.log(Level.SEVERE, "Error crítico al iniciar la interfaz gráfica", e);
            }
        });
    }
}