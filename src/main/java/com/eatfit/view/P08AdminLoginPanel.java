package com.eatfit.view;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagLayout;
import java.awt.GridLayout;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.Timer;

import com.eatfit.controller.AdminController;

/**
 * Pantalla de inicio de sesión administrativo con teclado táctil numérico (P08
 * / CU-06, RNF-05, CL-13).
 * Incluye visualización de PIN enmascarado y temporizador visual de bloqueo
 * tras 3 intentos fallidos.
 */
public class P08AdminLoginPanel extends JPanel {

    private final MainFrame mainFrame;
    private final AdminController adminController;

    private JComboBox<String> cmbUsuario;
    private JLabel lblPinDisplay;
    private JLabel lblError;
    private JPanel keypadGrid;
    private final StringBuilder pinIngresado = new StringBuilder();

    private Timer timerBloqueo;

    /**
     * Crea la pantalla P08 (acceso del personal con PIN).
     *
     * @param mainFrame       ventana principal, para navegar
     * @param adminController controlador de administración (login y bloqueo)
     */
    public P08AdminLoginPanel(MainFrame mainFrame, AdminController adminController) {
        this.mainFrame = mainFrame;
        this.adminController = adminController;
        setLayout(new BorderLayout());
        setOpaque(false);

        initUI();
        UITheme.addThemeChangeListener(this::refrescarTema);
    }

    /**
     * Construye la pantalla: barra lateral verde con el logo a la izquierda; a la derecha el selector de usuario, los puntos del PIN, el teclado numérico y el botón volver.
     */
    private void initUI() {
        removeAll();

        JPanel split = new JPanel(new BorderLayout());
        split.setOpaque(false);

        // ==========================================
        // 1. Sidebar Izquierda (Verde Bosque)
        // ==========================================
        JPanel sidebar = new JPanel();
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBackground(UITheme.getBrandPrimary());
        sidebar.setPreferredSize(new Dimension(340, 720));
        sidebar.setBorder(BorderFactory.createEmptyBorder(48, 36, 40, 36));

        // Logo
        JPanel logoRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        logoRow.setOpaque(false);
        logoRow.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel logoIcon = new JPanel() {
            /**
             * Pinta el componente a mano con Graphics2D (fondo, formas redondeadas o logo) usando los colores del tema actual.
             *
             * @param g contexto gráfico de Swing
             */
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                UITheme.drawEatFitLogo((Graphics2D) g, 0, 0, 44);
            }
        };
        logoIcon.setPreferredSize(new Dimension(44, 44));
        logoIcon.setOpaque(false);
        logoRow.add(logoIcon);

        JLabel lblTitLogo = new JLabel("  EatFit Admin");
        lblTitLogo.setFont(new Font("Segoe UI", Font.BOLD, 22));
        lblTitLogo.setForeground(Color.WHITE);
        logoRow.add(lblTitLogo);
        sidebar.add(logoRow);

        sidebar.add(Box.createVerticalStrut(28));

        JLabel lblTitSide = new JLabel("Módulo de Personal");
        lblTitSide.setFont(UITheme.FONT_TITLE_MD);
        lblTitSide.setForeground(UITheme.getAccentLime());
        lblTitSide.setAlignmentX(Component.LEFT_ALIGNMENT);
        sidebar.add(lblTitSide);

        sidebar.add(Box.createVerticalStrut(10));

        JLabel lblDescSide = new JLabel(
                "<html>Acceso restringido para el control de inventario, stock en almacén, edición de platos fijos y supervisión de comandas en cocina.</html>");
        lblDescSide.setFont(UITheme.FONT_SMALL);
        lblDescSide.setForeground(new Color(255, 255, 255, 200));
        lblDescSide.setAlignmentX(Component.LEFT_ALIGNMENT);
        sidebar.add(lblDescSide);

        sidebar.add(Box.createVerticalGlue());

        // Botón Volver al modo mesa
        UITheme.RoundedButton btnVolver = new UITheme.RoundedButton("← Volver al modo mesa",
                UITheme.RoundedButton.ButtonStyle.SECONDARY, 18);
        btnVolver.setAlignmentX(Component.LEFT_ALIGNMENT);
        btnVolver.setPreferredSize(new Dimension(260, 46));
        btnVolver.setMaximumSize(new Dimension(270, 46));
        btnVolver.addActionListener(e -> {
            limpiarPin();
            mainFrame.mostrarPantalla("P01");
        });
        sidebar.add(btnVolver);

        split.add(sidebar, BorderLayout.WEST);

        // ==========================================
        // 2. Panel Central: Formulario y Teclado Táctil
        // ==========================================
        JPanel center = new JPanel(new GridBagLayout());
        center.setOpaque(false);

        UITheme.RoundedPanel cardKeypad = new UITheme.RoundedPanel(24, UITheme.getBgSurface());
        cardKeypad.setPreferredSize(new Dimension(420, 560));
        cardKeypad.setLayout(new BoxLayout(cardKeypad, BoxLayout.Y_AXIS));
        cardKeypad.setBorder(BorderFactory.createEmptyBorder(28, 36, 28, 36));

        // Selector de usuario
        JLabel lblUser = new JLabel("Usuario de administración:");
        lblUser.setFont(UITheme.FONT_SMALL_BOLD);
        lblUser.setForeground(UITheme.getTextSecondary());
        lblUser.setAlignmentX(Component.CENTER_ALIGNMENT);
        cardKeypad.add(lblUser);

        cardKeypad.add(Box.createVerticalStrut(6));

        cmbUsuario = new JComboBox<>(new String[] { "admin" });
        cmbUsuario.setFont(UITheme.FONT_BODY_BOLD);
        UITheme.estilizarCombo(cmbUsuario);
        cmbUsuario.setPreferredSize(new Dimension(280, 38));
        cmbUsuario.setMaximumSize(new Dimension(280, 38));
        cmbUsuario.setAlignmentX(Component.CENTER_ALIGNMENT);
        cardKeypad.add(cmbUsuario);

        cardKeypad.add(Box.createVerticalStrut(18));

        // Visualizador de PIN
        JLabel lblPinTitle = new JLabel("Introduce tu PIN / Contraseña:");
        lblPinTitle.setFont(UITheme.FONT_SMALL_BOLD);
        lblPinTitle.setForeground(UITheme.getTextSecondary());
        lblPinTitle.setAlignmentX(Component.CENTER_ALIGNMENT);
        cardKeypad.add(lblPinTitle);

        cardKeypad.add(Box.createVerticalStrut(10));

        JPanel pinDisplayBox = new UITheme.RoundedPanel(14, UITheme.getBgSurfaceAlt());
        pinDisplayBox.setPreferredSize(new Dimension(280, 48));
        pinDisplayBox.setMaximumSize(new Dimension(280, 48));
        pinDisplayBox.setLayout(new FlowLayout(FlowLayout.CENTER, 8, 8));
        pinDisplayBox.setAlignmentX(Component.CENTER_ALIGNMENT);

        lblPinDisplay = new JLabel("○ ○ ○ ○");
        lblPinDisplay.setFont(new Font("Segoe UI", Font.BOLD, 24));
        lblPinDisplay.setForeground(UITheme.getBrandPrimary());
        pinDisplayBox.add(lblPinDisplay);
        cardKeypad.add(pinDisplayBox);

        cardKeypad.add(Box.createVerticalStrut(10));

        lblError = new JLabel(" ");
        lblError.setFont(UITheme.FONT_MICRO);
        lblError.setForeground(UITheme.getAlertErrFg());
        lblError.setAlignmentX(Component.CENTER_ALIGNMENT);
        cardKeypad.add(lblError);

        cardKeypad.add(Box.createVerticalStrut(12));

        // Teclado numérico táctil (3x4)
        keypadGrid = new JPanel(new GridLayout(4, 3, 10, 10));
        keypadGrid.setOpaque(false);
        keypadGrid.setPreferredSize(new Dimension(280, 240));
        keypadGrid.setMaximumSize(new Dimension(280, 240));
        keypadGrid.setAlignmentX(Component.CENTER_ALIGNMENT);

        String[] teclas = {
                "1", "2", "3",
                "4", "5", "6",
                "7", "8", "9",
                "C", "0", "ENTRAR"
        };

        for (String t : teclas) {
            UITheme.RoundedButton btnTecla;
            if ("ENTRAR".equals(t)) {
                btnTecla = new UITheme.RoundedButton(UITheme.createCheckIcon(18, Color.WHITE),
                        UITheme.RoundedButton.ButtonStyle.PRIMARY, 14);
            } else if ("C".equals(t)) {
                btnTecla = new UITheme.RoundedButton(t, UITheme.RoundedButton.ButtonStyle.SECONDARY, 14);
                btnTecla.setFont(new Font("Segoe UI", Font.BOLD, 18));
            } else {
                btnTecla = new UITheme.RoundedButton(t, UITheme.RoundedButton.ButtonStyle.SECONDARY, 14);
                btnTecla.setFont(new Font("Segoe UI", Font.BOLD, 18));
            }
            btnTecla.addActionListener(e -> procesarTecla(t));
            keypadGrid.add(btnTecla);
        }
        cardKeypad.add(keypadGrid);

        center.add(cardKeypad);
        split.add(center, BorderLayout.CENTER);
        add(split, BorderLayout.CENTER);

        verificarBloqueo();
    }

    /**
     * Procesa una tecla del teclado numérico: un número lo añade al PIN (máximo 12 cifras), "C" borra el último y "ENTRAR" intenta entrar.
     * Si el acceso está bloqueado, no hace nada.
     *
     * @param t tecla pulsada
     */
    private void procesarTecla(String t) {
        if (adminController.estaBloqueado()) {
            verificarBloqueo();
            return;
        }

        if ("C".equals(t)) {
            if (pinIngresado.length() > 0) {
                pinIngresado.deleteCharAt(pinIngresado.length() - 1);
            }
        } else if ("ENTRAR".equals(t)) {
            ejecutarLogin();
            return;
        } else {
            if (pinIngresado.length() < 12) {
                pinIngresado.append(t);
            }
        }
        actualizarPinDisplay();
    }

    /** Pinta un punto relleno por cada número escrito del PIN (el PIN nunca se muestra). */
    private void actualizarPinDisplay() {
        if (pinIngresado.length() == 0) {
            lblPinDisplay.setText("○ ○ ○ ○");
        } else {
            StringBuilder sb = new StringBuilder();
            for (int i = 0; i < pinIngresado.length(); i++) {
                sb.append("● ");
            }
            lblPinDisplay.setText(sb.toString().trim());
        }
    }

    /**
     * Intenta iniciar sesión con el usuario y el PIN escritos. Si es correcto, abre P09 (panel de administración).
     * Si falla, muestra "Credenciales incorrectas"; tras 3 fallos seguidos, bloquea el teclado durante un tiempo.
     */
    private void ejecutarLogin() {
        if (pinIngresado.length() == 0) {
            lblError.setText("Introduce tu PIN.");
            return;
        }

        String user = (String) cmbUsuario.getSelectedItem();
        String pass = pinIngresado.toString();

        try {
            boolean exito = adminController.iniciarSesion(user, pass);
            if (exito) {
                limpiarPin();
                lblError.setText(" ");
                mainFrame.mostrarPantalla("P09");
            } else {
                limpiarPin();
                lblError.setText("Credenciales incorrectas.");
                verificarBloqueo();
            }
        } catch (IllegalStateException ex) {
            limpiarPin();
            lblError.setText(ex.getMessage());
            iniciarContadorBloqueo();
        }
    }

    /**
     * Comprueba si el acceso está bloqueado por intentos fallidos: si lo está, arranca la cuenta atrás; si no, reactiva el teclado.
     */
    private void verificarBloqueo() {
        if (adminController.estaBloqueado()) {
            iniciarContadorBloqueo();
        } else {
            lblError.setText(" ");
            habilitarTeclado(true);
        }
    }

    /**
     * Desactiva el teclado y muestra cada segundo el tiempo que falta para poder volver a intentarlo.
     */
    private void iniciarContadorBloqueo() {
        habilitarTeclado(false);
        if (timerBloqueo != null && timerBloqueo.isRunning()) {
            timerBloqueo.stop();
        }

        timerBloqueo = new Timer(1000, e -> {
            if (adminController.estaBloqueado()) {
                long segs = adminController.getSegundosBloqueoRestantes();
                lblError.setText("Acceso bloqueado: Espera " + segs + "s.");
            } else {
                ((Timer) e.getSource()).stop();
                lblError.setText("Acceso restablecido. Puedes intentarlo de nuevo.");
                habilitarTeclado(true);
            }
        });
        timerBloqueo.start();
    }

    /**
     * Activa o desactiva todas las teclas del teclado numérico.
     *
     * @param habilitar {@code true} para activarlas
     */
    private void habilitarTeclado(boolean habilitar) {
        if (keypadGrid != null) {
            for (Component c : keypadGrid.getComponents()) {
                c.setEnabled(habilitar);
            }
        }
    }

    /** Borra el PIN escrito (al entrar o salir de la pantalla). */
    public void limpiarPin() {
        pinIngresado.setLength(0);
        actualizarPinDisplay();
    }

    /**
     * Vuelve a construir la pantalla con los colores del tema actual. Se llama al cambiar entre modo claro y oscuro.
     */
    public void refrescarTema() {
        initUI();
    }

    /**
     * Pinta el componente a mano con Graphics2D (fondo, formas redondeadas o logo) usando los colores del tema actual.
     *
     * @param g contexto gráfico de Swing
     */
    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setColor(UITheme.getBgCanvas());
        g2.fillRect(0, 0, getWidth(), getHeight());
        g2.dispose();
    }
}
