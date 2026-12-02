package com.eatfit.view;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridLayout;

import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;

import com.eatfit.controller.KioscoController;

/**
 * Barra superior persistente para la tablet kiosco en Modo Cliente.
 * Contiene el logotipo, navegación por pestañas, pill interactivo de mesa,
 * botón de cambio de tema Claro/Oscuro con icono vectorial y acceso a
 * administración.
 */
public class BarraSuperiorKiosco extends JPanel {

    private final MainFrame mainFrame;
    private final KioscoController kioscoController;

    private UITheme.RoundedButton btnCarta;
    private UITheme.RoundedButton btnBol;
    private UITheme.RoundedButton btnIA;
    private UITheme.RoundedButton btnPedido;
    private UITheme.RoundedButton btnMisPedidos;
    private UITheme.RoundedButton btnMesa;
    private UITheme.RoundedButton btnTema;
    private UITheme.RoundedButton btnAdmin;

    /**
     * Crea la barra superior del kiosco, que se ve encima de las pantallas del cliente.
     *
     * @param mainFrame        ventana principal, para navegar entre pantallas
     * @param kioscoController controlador del kiosco (número de mesa y comanda)
     */
    public BarraSuperiorKiosco(MainFrame mainFrame, KioscoController kioscoController) {
        this.mainFrame = mainFrame;
        this.kioscoController = kioscoController;
        setLayout(new BorderLayout());
        setPreferredSize(new Dimension(1280, 68));
        setOpaque(false);

        initUI();
        UITheme.addThemeChangeListener(this::refrescarTema);
    }

    /**
     * Construye la barra: logo a la izquierda; pestañas de navegación (carta, bol, asistente, pedido) en el centro; mesa, botón de tema y acceso de personal a la derecha.
     */
    private void initUI() {
        removeAll();

        // 1. Logo a la izquierda
        JPanel leftPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 16, 12));
        leftPanel.setOpaque(false);

        JPanel logoIcon = new JPanel() {
            /**
             * Pinta el componente a mano con Graphics2D (fondo, formas redondeadas o logo) usando los colores del tema actual.
             *
             * @param g contexto gráfico de Swing
             */
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                UITheme.drawEatFitLogo((Graphics2D) g, 0, 0, 40);
            }
        };
        logoIcon.setPreferredSize(new Dimension(40, 40));
        logoIcon.setOpaque(false);
        leftPanel.add(logoIcon);

        JPanel logoTextPanel = new JPanel(new GridLayout(2, 1, 0, 0));
        logoTextPanel.setOpaque(false);
        JLabel lblBrand = new JLabel("EatFit");
        lblBrand.setFont(new Font("Segoe UI", Font.BOLD, 20));
        lblBrand.setForeground(UITheme.getBrandPrimary());
        JLabel lblSub = new JLabel("RESTAURANT");
        lblSub.setFont(new Font("Segoe UI", Font.BOLD, 9));
        lblSub.setForeground(UITheme.getTextMuted());
        logoTextPanel.add(lblBrand);
        logoTextPanel.add(lblSub);
        leftPanel.add(logoTextPanel);

        add(leftPanel, BorderLayout.WEST);

        // 2. Botones centrales de navegación (Pestañas)
        JPanel centerPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 8, 14));
        centerPanel.setOpaque(false);

        btnCarta = crearBotonTab("Carta Fija", "P03");
        btnBol = crearBotonTab("Crear mi Bol", "P04");
        btnIA = crearBotonTab("Asistente IA", "P05");
        btnPedido = crearBotonTab("Tu Pedido (0)", "P06");
        btnMisPedidos = crearBotonTab("Mis Pedidos (0)", "P07");

        centerPanel.add(btnCarta);
        centerPanel.add(btnBol);
        centerPanel.add(btnIA);
        centerPanel.add(btnPedido);
        centerPanel.add(btnMisPedidos);
        add(centerPanel, BorderLayout.CENTER);

        // 3. Acciones a la derecha: Mesa, Tema y Admin (con iconos vectoriales)
        JPanel rightPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 14));
        rightPanel.setOpaque(false);

        // Pill interactivo de Mesa
        btnMesa = new UITheme.RoundedButton("Mesa " + String.format("%02d", kioscoController.getNumeroMesa()),
                UITheme.RoundedButton.ButtonStyle.SECONDARY, 20);
        btnMesa.setPreferredSize(new Dimension(100, 38));
        btnMesa.setFont(UITheme.FONT_BODY_BOLD);
        btnMesa.setToolTipText("Pulsa para cambiar de mesa");
        btnMesa.addActionListener(e -> cambiarMesa());
        rightPanel.add(btnMesa);

        // Botón cambio de tema Claro / Oscuro (Icono vectorial)
        btnTema = new UITheme.RoundedButton("",
                UITheme.createSunMoonIcon(20, UITheme.isDarkMode()),
                UITheme.RoundedButton.ButtonStyle.SECONDARY, 20);
        btnTema.setPreferredSize(new Dimension(46, 38));
        btnTema.setToolTipText("Alternar modo Claro / Oscuro");
        btnTema.addActionListener(e -> mainFrame.alternarTema());
        rightPanel.add(btnTema);

        // Acceso discreto de administración (Icono vectorial de candado)
        btnAdmin = new UITheme.RoundedButton("",
                UITheme.createLockIcon(18, UITheme.getTextSecondary()),
                UITheme.RoundedButton.ButtonStyle.SECONDARY, 20);
        btnAdmin.setPreferredSize(new Dimension(46, 38));
        btnAdmin.setToolTipText("Acceso a Administración");
        btnAdmin.addActionListener(e -> mainFrame.mostrarPantalla("P08"));
        rightPanel.add(btnAdmin);

        add(rightPanel, BorderLayout.EAST);
        revalidate();
        repaint();
    }

    private UITheme.RoundedButton crearBotonTab(String texto, String pantallaDestino) {
        UITheme.RoundedButton btn = new UITheme.RoundedButton(texto, UITheme.RoundedButton.ButtonStyle.SECONDARY, 18);
        btn.setPreferredSize(new Dimension(128, 38));
        btn.setFont(UITheme.FONT_SMALL_BOLD);
        btn.addActionListener(e -> mainFrame.mostrarPantalla(pantallaDestino));
        return btn;
    }

    /**
     * Pide el número de mesa (1-99) y lo guarda en el controlador. Si no es un número válido, muestra un aviso.
     */
    private void cambiarMesa() {
        String input = UITheme.mostrarEntrada(this,
                "Introduce el número de mesa (1-99):",
                "Configurar Mesa");
        if (input != null && !input.trim().isEmpty()) {
            try {
                int num = Integer.parseInt(input.trim());
                if (num > 0 && num <= 99) {
                    kioscoController.setNumeroMesa(num);
                    actualizarEstado();
                    mainFrame.mostrarPantalla(mainFrame.getPantallaActual());
                } else {
                    UITheme.mostrarMensaje(this, "El número de mesa debe estar entre 1 y 99.", "Aviso",
                            JOptionPane.WARNING_MESSAGE);
                }
            } catch (NumberFormatException ex) {
                UITheme.mostrarMensaje(this, "Por favor, introduce un número válido.", "Error",
                        JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    /** Marca como activa la pestaña de la pantalla actual y actualiza el número de mesa mostrado. */
    public void actualizarEstado() {
        String actual = (mainFrame != null) ? mainFrame.getPantallaActual() : "";

        if (btnCarta != null) {
            btnCarta.setStyle("P03".equals(actual)
                    ? UITheme.RoundedButton.ButtonStyle.TAB_ACTIVE
                    : UITheme.RoundedButton.ButtonStyle.SECONDARY);
        }
        if (btnBol != null) {
            btnBol.setStyle("P04".equals(actual)
                    ? UITheme.RoundedButton.ButtonStyle.TAB_ACTIVE
                    : UITheme.RoundedButton.ButtonStyle.SECONDARY);
        }
        if (btnIA != null) {
            btnIA.setStyle("P05".equals(actual)
                    ? UITheme.RoundedButton.ButtonStyle.TAB_ACTIVE
                    : UITheme.RoundedButton.ButtonStyle.SECONDARY);
        }
        if (btnMesa != null) {
            btnMesa.setText("Mesa " + String.format("%02d", kioscoController.getNumeroMesa()));
        }
        if (btnPedido != null) {
            int totalItems = kioscoController.getCantidadTotalItems();
            btnPedido.setText("Tu Pedido (" + totalItems + ")");
            if ("P06".equals(actual)) {
                btnPedido.setStyle(UITheme.RoundedButton.ButtonStyle.TAB_ACTIVE);
            } else if (totalItems > 0) {
                btnPedido.setStyle(UITheme.RoundedButton.ButtonStyle.ACCENT_LIME);
            } else {
                btnPedido.setStyle(UITheme.RoundedButton.ButtonStyle.SECONDARY);
            }
        }
        if (btnMisPedidos != null) {
            int numEnviados = kioscoController.getCantidadComandasActivasMesa();
            btnMisPedidos.setText("Mis Pedidos (" + numEnviados + ")");
            if ("P07".equals(actual)) {
                btnMisPedidos.setStyle(UITheme.RoundedButton.ButtonStyle.TAB_ACTIVE);
            } else if (numEnviados > 0) {
                btnMisPedidos.setStyle(UITheme.RoundedButton.ButtonStyle.OUTLINE);
            } else {
                btnMisPedidos.setStyle(UITheme.RoundedButton.ButtonStyle.SECONDARY);
            }
        }
        if (btnTema != null) {
            btnTema.setIcon(UITheme.createSunMoonIcon(20, UITheme.isDarkMode()));
        }
        if (btnAdmin != null) {
            btnAdmin.setIcon(UITheme.createLockIcon(18, UITheme.getTextSecondary()));
        }
        repaint();
    }

    /**
     * Vuelve a construir la pantalla con los colores del tema actual. Se llama al cambiar entre modo claro y oscuro.
     */
    public void refrescarTema() {
        actualizarEstado();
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
        g2.setColor(UITheme.getBgSurface());
        g2.fillRect(0, 0, getWidth(), getHeight());
        g2.setColor(UITheme.getBorderSubtle());
        g2.drawLine(0, getHeight() - 1, getWidth(), getHeight() - 1);
        g2.dispose();
    }
}
