package com.eatfit.view;

import com.eatfit.controller.KioscoController;

import javax.swing.*;
import java.awt.*;

/**
 * Pantalla de bienvenida y espera activa en modo kiosco táctil (P01).
 * Implementa centrado vertical armónico en la tarjeta izquierda e iconos vectoriales Graphics2D.
 */
public class P01BienvenidaPanel extends JPanel {

    private final MainFrame mainFrame;
    private final KioscoController kioscoController;

    private UITheme.RoundedPanel cardIzquierda;
    private UITheme.RoundedPanel cardDerecha;
    private JLabel lblTitulo;
    private JLabel lblSubtitulo;
    private UITheme.RoundedButton btnEmpezar;
    private JButton btnAdminAcceso;
    private JLabel lblMesaBadge;

    /**
     * Crea la pantalla P01 (bienvenida): la primera que ve el cliente al sentarse.
     *
     * @param mainFrame        ventana principal, para navegar
     * @param kioscoController controlador del kiosco (número de mesa)
     */
    public P01BienvenidaPanel(MainFrame mainFrame, KioscoController kioscoController) {
        this.mainFrame = mainFrame;
        this.kioscoController = kioscoController;
        setLayout(new BorderLayout());
        setOpaque(false);

        initUI();
        UITheme.addThemeChangeListener(this::refrescarTema);
    }

    /**
     * Construye la pantalla de bienvenida: logo, título, lista de ventajas, botón para empezar, dibujo decorativo, número de mesa y botón de acceso de personal (siempre pegado a la derecha).
     */
    private void initUI() {
        removeAll();
        setBorder(BorderFactory.createEmptyBorder(28, 40, 28, 40));

        JPanel container = new JPanel(new GridLayout(1, 2, 28, 0));
        container.setOpaque(false);

        // ==========================================
        // 1. Tarjeta Izquierda (Con Centrado Vertical)
        // ==========================================
        cardIzquierda = new UITheme.RoundedPanel(24);
        cardIzquierda.setLayout(new BoxLayout(cardIzquierda, BoxLayout.Y_AXIS));
        cardIzquierda.setBorder(BorderFactory.createEmptyBorder(36, 44, 32, 44));

        // Cabecera superior: Logo
        JPanel logoRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        logoRow.setOpaque(false);
        logoRow.setAlignmentX(Component.LEFT_ALIGNMENT);
        logoRow.setMaximumSize(new Dimension(500, 50));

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

        JLabel lblBrand = new JLabel("  EatFit Restaurant");
        lblBrand.setFont(new Font("Segoe UI", Font.BOLD, 22));
        lblBrand.setForeground(UITheme.getBrandPrimary());
        logoRow.add(lblBrand);
        cardIzquierda.add(logoRow);

        // Espaciador flexible superior para centrado
        cardIzquierda.add(Box.createVerticalGlue());

        // Bloque Central: Titular, Subtítulo y Botón
        JPanel centerBlock = new JPanel();
        centerBlock.setLayout(new BoxLayout(centerBlock, BoxLayout.Y_AXIS));
        centerBlock.setOpaque(false);
        centerBlock.setAlignmentX(Component.LEFT_ALIGNMENT);

        lblTitulo = new JLabel("<html>Comida saludable y<br>nutrición a tu medida</html>");
        lblTitulo.setFont(new Font("Segoe UI", Font.BOLD, 36));
        lblTitulo.setForeground(UITheme.getTextPrimary());
        centerBlock.add(lblTitulo);

        centerBlock.add(Box.createVerticalStrut(16));

        lblSubtitulo = new JLabel("<html>Diseña tus propios boles con cálculo de calorías y macronutrientes en tiempo real o elige entre las recetas de nuestra carta. Asistente con IA para tus objetivos.</html>");
        lblSubtitulo.setFont(UITheme.FONT_BODY);
        lblSubtitulo.setForeground(UITheme.getTextSecondary());
        centerBlock.add(lblSubtitulo);

        centerBlock.add(Box.createVerticalStrut(28));

        btnEmpezar = new UITheme.RoundedButton("Empezar a pedir  →", UITheme.RoundedButton.ButtonStyle.PRIMARY, 22);
        btnEmpezar.setPreferredSize(new Dimension(340, 56));
        btnEmpezar.setMaximumSize(new Dimension(360, 56));
        btnEmpezar.setFont(new Font("Segoe UI", Font.BOLD, 18));
        btnEmpezar.addActionListener(e -> mainFrame.mostrarPantalla("P02"));
        centerBlock.add(btnEmpezar);

        cardIzquierda.add(centerBlock);

        // Espaciador flexible inferior para centrado
        cardIzquierda.add(Box.createVerticalGlue());

        // Fila inferior con indicador de mesa y acceso de personal
        JPanel footerRow = new JPanel(new BorderLayout());
        footerRow.setOpaque(false);
        footerRow.setAlignmentX(Component.LEFT_ALIGNMENT);
        // Ocupa todo el ancho de la tarjeta para que "Acceso personal" quede siempre a la derecha
        footerRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 30));

        lblMesaBadge = new JLabel("● Mesa " + String.format("%02d", kioscoController.getNumeroMesa()) + " · Tablet Kiosco");
        lblMesaBadge.setFont(UITheme.FONT_SMALL_BOLD);
        lblMesaBadge.setForeground(UITheme.getTextMuted());
        footerRow.add(lblMesaBadge, BorderLayout.WEST);

        btnAdminAcceso = new JButton("Acceso personal", UITheme.createLockIcon(14, UITheme.getTextSecondary()));
        btnAdminAcceso.setIconTextGap(6);
        btnAdminAcceso.setFont(UITheme.FONT_SMALL_BOLD);
        btnAdminAcceso.setForeground(UITheme.getTextSecondary());
        btnAdminAcceso.setBorderPainted(false);
        btnAdminAcceso.setContentAreaFilled(false);
        btnAdminAcceso.setFocusPainted(false);
        btnAdminAcceso.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnAdminAcceso.addActionListener(e -> mainFrame.mostrarPantalla("P08"));
        footerRow.add(btnAdminAcceso, BorderLayout.EAST);

        cardIzquierda.add(footerRow);
        container.add(cardIzquierda);

        // ==========================================
        // 2. Tarjeta Derecha (Hero visual e Iconos Vectoriales)
        // ==========================================
        cardDerecha = new UITheme.RoundedPanel(24, UITheme.getBgSageSoft(), UITheme.getBorderSubtle(), true);
        cardDerecha.setLayout(new BorderLayout());
        cardDerecha.setBorder(BorderFactory.createEmptyBorder(36, 36, 36, 36));

        JPanel visualCenter = new JPanel() {
            /**
             * Pinta el componente a mano con Graphics2D (fondo, formas redondeadas o logo) usando los colores del tema actual.
             *
             * @param g contexto gráfico de Swing
             */
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                int w = getWidth();
                int h = getHeight();

                int circleSize = Math.min(w, h) - 50;
                int cx = (w - circleSize) / 2;
                int cy = (h - circleSize) / 2 - 15;

                g2.setColor(UITheme.isDarkMode() ? new Color(46, 125, 91, 50) : new Color(221, 240, 147, 140));
                g2.fill(new java.awt.geom.Ellipse2D.Float(cx, cy, circleSize, circleSize));

                UITheme.drawEatFitLogo(g2, cx + circleSize / 4, cy + circleSize / 4, circleSize / 2);
                g2.dispose();
            }
        };
        visualCenter.setOpaque(false);
        cardDerecha.add(visualCenter, BorderLayout.CENTER);

        // Badges inferiores con iconos vectoriales Graphics2D
        JPanel badgesPanel = new JPanel(new GridLayout(3, 1, 0, 8));
        badgesPanel.setOpaque(false);

        badgesPanel.add(crearItemBeneficio(UITheme.createBowlIcon(20, UITheme.getBrandPrimary()), "100% Ingredientes Frescos y de Proximidad"));
        badgesPanel.add(crearItemBeneficio(UITheme.createBoltIcon(20, UITheme.getMacroCarbs()), "Cálculo Dinámico de Calorías y Macronutrientes (<=200ms)"));
        badgesPanel.add(crearItemBeneficio(UITheme.createChipAiIcon(20, UITheme.getBrandPrimary()), "Asesor Nutricional con IA Gemini 2.5 integrado"));

        cardDerecha.add(badgesPanel, BorderLayout.SOUTH);
        container.add(cardDerecha);

        add(container, BorderLayout.CENTER);
        revalidate();
        repaint();
    }

    /**
     * Crea una fila de ventaja (icono + texto) de la lista de la izquierda.
     *
     * @param icon  icono de la ventaja
     * @param texto texto de la ventaja
     * @return panel redondeado con la fila
     */
    private JPanel crearItemBeneficio(Icon icon, String texto) {
        UITheme.RoundedPanel p = new UITheme.RoundedPanel(12, UITheme.getBgSurface());
        p.setLayout(new FlowLayout(FlowLayout.LEFT, 12, 10));

        JLabel lblIcon = new JLabel(icon);
        JLabel lblTxt = new JLabel(texto);
        lblTxt.setFont(UITheme.FONT_BODY_BOLD);
        lblTxt.setForeground(UITheme.getTextPrimary());

        p.add(lblIcon);
        p.add(lblTxt);
        return p;
    }

    /**
     * Vuelve a construir la pantalla con los colores del tema actual. Se llama al cambiar entre modo claro y oscuro.
     */
    public void refrescarTema() {
        initUI();
        revalidate();
        repaint();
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
