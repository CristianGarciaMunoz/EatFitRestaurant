package com.eatfit.view;

import com.eatfit.controller.KioscoController;

import javax.swing.*;
import java.awt.*;

/**
 * Pantalla del Menú Principal de Mesa (Hub de Navegación, P02).
 * Presenta el banner a Carta Fija, tarjetas a Boles e IA con iconos vectoriales Graphics2D,
 * y muestra el widget "En tu mesa" con el importe actual y el acumulado ya enviado a cocina (RN-10).
 */
public class P02MenuPrincipalPanel extends JPanel {

    private final MainFrame mainFrame;
    private final KioscoController kioscoController;

    private JLabel lblItemsCount;
    private JLabel lblCaloriasTotal;
    private JLabel lblPrecioCesta;
    private JLabel lblEnviadoCocina;
    private JLabel lblTotalMesa;
    private UITheme.RoundedButton btnRevisarPedido;

    /**
     * Crea la pantalla P02 (menú principal): el cliente elige entre carta fija, crear bol o asistente IA.
     *
     * @param mainFrame        ventana principal, para navegar
     * @param kioscoController controlador del kiosco (resumen del pedido)
     */
    public P02MenuPrincipalPanel(MainFrame mainFrame, KioscoController kioscoController) {
        this.mainFrame = mainFrame;
        this.kioscoController = kioscoController;
        setLayout(new BorderLayout());
        setOpaque(false);

        initUI();
        UITheme.addThemeChangeListener(this::refrescarTema);
    }

    /**
     * Construye la pantalla: las tres tarjetas de opciones (carta, bol, asistente) y el resumen de la mesa (productos, calorías, cesta, enviado a cocina y total) con el botón "Revisar Cesta / Pedir".
     */
    private void initUI() {
        removeAll();
        setBorder(BorderFactory.createEmptyBorder(20, 36, 20, 36));

        JPanel split = new JPanel(new BorderLayout(24, 0));
        split.setOpaque(false);

        // ==========================================
        // 1. Panel Izquierdo: Módulos de interacción
        // ==========================================
        JPanel leftPanel = new JPanel();
        leftPanel.setLayout(new BoxLayout(leftPanel, BoxLayout.Y_AXIS));
        leftPanel.setOpaque(false);

        // Tarjeta grande superior: Carta de Platos Fijos
        UITheme.RoundedPanel cardCarta = new UITheme.RoundedPanel(20, UITheme.getBgSurface());
        cardCarta.setLayout(new BorderLayout(20, 0));
        cardCarta.setBorder(BorderFactory.createEmptyBorder(24, 28, 24, 28));
        cardCarta.setMaximumSize(new Dimension(850, 190));

        JPanel cartaTextPanel = new JPanel();
        cartaTextPanel.setLayout(new BoxLayout(cartaTextPanel, BoxLayout.Y_AXIS));
        cartaTextPanel.setOpaque(false);

        JLabel lblBadgeCarta = new JLabel("MENÚ DE LA CASA");
        lblBadgeCarta.setFont(UITheme.FONT_SMALL_BOLD);
        lblBadgeCarta.setForeground(UITheme.getBrandPrimary());
        cartaTextPanel.add(lblBadgeCarta);
        cartaTextPanel.add(Box.createVerticalStrut(6));

        JLabel lblTitCarta = new JLabel("Ver Carta de Platos Fijos");
        lblTitCarta.setFont(new Font("Segoe UI", Font.BOLD, 24));
        lblTitCarta.setForeground(UITheme.getTextPrimary());
        cartaTextPanel.add(lblTitCarta);
        cartaTextPanel.add(Box.createVerticalStrut(8));

        JLabel lblDescCarta = new JLabel("<html>Explora nuestros boles equilibrados y combinaciones preparadas de la casa, con desglose de macronutrientes y alérgenos listos para servir.</html>");
        lblDescCarta.setFont(UITheme.FONT_BODY);
        lblDescCarta.setForeground(UITheme.getTextSecondary());
        cartaTextPanel.add(lblDescCarta);
        cartaTextPanel.add(Box.createVerticalStrut(14));

        UITheme.RoundedButton btnCarta = new UITheme.RoundedButton("Ver Carta Completa  →", UITheme.RoundedButton.ButtonStyle.PRIMARY, 16);
        btnCarta.setPreferredSize(new Dimension(210, 42));
        btnCarta.setMaximumSize(new Dimension(210, 42));
        btnCarta.addActionListener(e -> mainFrame.mostrarPantalla("P03"));
        cartaTextPanel.add(btnCarta);

        cardCarta.add(cartaTextPanel, BorderLayout.CENTER);
        leftPanel.add(cardCarta);

        leftPanel.add(Box.createVerticalStrut(20));

        // Fila inferior con 2 tarjetas: Bol a medida y Asistente IA
        JPanel bottomRow = new JPanel(new GridLayout(1, 2, 20, 0));
        bottomRow.setOpaque(false);
        bottomRow.setMaximumSize(new Dimension(850, 260));

        // Tarjeta Bol a Medida
        UITheme.RoundedPanel cardBol = new UITheme.RoundedPanel(20, UITheme.getBgSurface());
        cardBol.setLayout(new BoxLayout(cardBol, BoxLayout.Y_AXIS));
        cardBol.setBorder(BorderFactory.createEmptyBorder(22, 24, 22, 24));

        JPanel headerBol = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        headerBol.setOpaque(false);
        headerBol.setAlignmentX(Component.LEFT_ALIGNMENT);
        headerBol.add(new JLabel(UITheme.createBowlIcon(18, UITheme.getMacroCarbs())));
        JLabel lblBadgeBol = new JLabel("TÚ ELIGES LOS GRAMOS");
        lblBadgeBol.setFont(UITheme.FONT_SMALL_BOLD);
        lblBadgeBol.setForeground(UITheme.getMacroCarbs());
        headerBol.add(lblBadgeBol);
        cardBol.add(headerBol);
        cardBol.add(Box.createVerticalStrut(6));

        JLabel lblTitBol = new JLabel("Crear mi Bol Personalizado");
        lblTitBol.setFont(UITheme.FONT_TITLE_MD);
        lblTitBol.setForeground(UITheme.getTextPrimary());
        lblTitBol.setAlignmentX(Component.LEFT_ALIGNMENT);
        cardBol.add(lblTitBol);
        cardBol.add(Box.createVerticalStrut(8));

        JLabel lblDescBol = new JLabel("<html>Configura tu plato desde cero: elige bases, proteínas, vegetales, toppings y salsas con pesaje al gramo y recálculo instantáneo.</html>");
        lblDescBol.setFont(UITheme.FONT_SMALL);
        lblDescBol.setForeground(UITheme.getTextSecondary());
        lblDescBol.setAlignmentX(Component.LEFT_ALIGNMENT);
        cardBol.add(lblDescBol);
        cardBol.add(Box.createVerticalGlue());

        UITheme.RoundedButton btnCrearBol = new UITheme.RoundedButton("Diseñar mi Bol  →", UITheme.RoundedButton.ButtonStyle.ACCENT_LIME, 16);
        btnCrearBol.setPreferredSize(new Dimension(180, 40));
        btnCrearBol.setMaximumSize(new Dimension(180, 40));
        btnCrearBol.setAlignmentX(Component.LEFT_ALIGNMENT);
        btnCrearBol.addActionListener(e -> mainFrame.mostrarPantalla("P04"));
        cardBol.add(btnCrearBol);
        bottomRow.add(cardBol);

        // Tarjeta Asistente IA
        UITheme.RoundedPanel cardIA = new UITheme.RoundedPanel(20, UITheme.getBgSurface());
        cardIA.setLayout(new BoxLayout(cardIA, BoxLayout.Y_AXIS));
        cardIA.setBorder(BorderFactory.createEmptyBorder(22, 24, 22, 24));

        JPanel headerIA = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        headerIA.setOpaque(false);
        headerIA.setAlignmentX(Component.LEFT_ALIGNMENT);
        headerIA.add(new JLabel(UITheme.createChipAiIcon(18, UITheme.getBrandPrimary())));
        JLabel lblBadgeIA = new JLabel("GEMINI 2.5 FLASH");
        lblBadgeIA.setFont(UITheme.FONT_SMALL_BOLD);
        lblBadgeIA.setForeground(UITheme.getBrandPrimary());
        headerIA.add(lblBadgeIA);
        cardIA.add(headerIA);
        cardIA.add(Box.createVerticalStrut(6));

        JLabel lblTitIA = new JLabel("Asistente Nutricional IA");
        lblTitIA.setFont(UITheme.FONT_TITLE_MD);
        lblTitIA.setForeground(UITheme.getTextPrimary());
        lblTitIA.setAlignmentX(Component.LEFT_ALIGNMENT);
        cardIA.add(lblTitIA);
        cardIA.add(Box.createVerticalStrut(8));

        JLabel lblDescIA = new JLabel("<html>¿Tienes dudas con tus macronutrientes o alérgenos? Pide recomendaciones a nuestro asistente basadas en nuestro menú real.</html>");
        lblDescIA.setFont(UITheme.FONT_SMALL);
        lblDescIA.setForeground(UITheme.getTextSecondary());
        lblDescIA.setAlignmentX(Component.LEFT_ALIGNMENT);
        cardIA.add(lblDescIA);
        cardIA.add(Box.createVerticalGlue());

        UITheme.RoundedButton btnConsultarIA = new UITheme.RoundedButton("Abrir Chat  →", UITheme.RoundedButton.ButtonStyle.SECONDARY, 16);
        btnConsultarIA.setPreferredSize(new Dimension(160, 40));
        btnConsultarIA.setMaximumSize(new Dimension(160, 40));
        btnConsultarIA.setAlignmentX(Component.LEFT_ALIGNMENT);
        btnConsultarIA.addActionListener(e -> mainFrame.mostrarPantalla("P05"));
        cardIA.add(btnConsultarIA);
        bottomRow.add(cardIA);

        leftPanel.add(bottomRow);
        split.add(leftPanel, BorderLayout.CENTER);

        // ==========================================
        // 2. Panel Derecho: Widget "En tu mesa"
        // ==========================================
        UITheme.RoundedPanel cardMesa = new UITheme.RoundedPanel(22, UITheme.getBgSurface());
        cardMesa.setPreferredSize(new Dimension(360, 490));
        cardMesa.setLayout(new BoxLayout(cardMesa, BoxLayout.Y_AXIS));
        cardMesa.setBorder(BorderFactory.createEmptyBorder(28, 28, 28, 28));

        JLabel lblTitResumen = new JLabel("En tu mesa");
        lblTitResumen.setFont(new Font("Segoe UI", Font.BOLD, 22));
        lblTitResumen.setForeground(UITheme.getTextPrimary());
        cardMesa.add(lblTitResumen);

        JLabel lblSubMesa = new JLabel("Comanda activa · Mesa " + String.format("%02d", kioscoController.getNumeroMesa()));
        lblSubMesa.setFont(UITheme.FONT_SMALL);
        lblSubMesa.setForeground(UITheme.getTextMuted());
        cardMesa.add(lblSubMesa);

        cardMesa.add(Box.createVerticalStrut(20));

        // Métricas de la ronda en curso
        lblItemsCount = crearFilaMetrica(cardMesa, "Platos en cesta actual", "0 platos");
        cardMesa.add(Box.createVerticalStrut(10));
        lblCaloriasTotal = crearFilaMetrica(cardMesa, "Calorías en cesta", "0 kcal");
        cardMesa.add(Box.createVerticalStrut(10));
        lblPrecioCesta = crearFilaMetrica(cardMesa, "Subtotal ronda actual", "0.00 €");

        cardMesa.add(Box.createVerticalStrut(16));
        JSeparator sep = new JSeparator();
        sep.setForeground(UITheme.getBorderSubtle());
        sep.setMaximumSize(new Dimension(320, 2));
        cardMesa.add(sep);
        cardMesa.add(Box.createVerticalStrut(14));

        // Acumulado de la mesa (Evolución RN-10)
        lblEnviadoCocina = crearFilaMetrica(cardMesa, "Ya enviado a cocina", "0.00 €");
        cardMesa.add(Box.createVerticalStrut(10));
        lblTotalMesa = crearFilaMetrica(cardMesa, "Total mesa (a pagar)", "0.00 €");
        lblTotalMesa.setForeground(UITheme.getBrandPrimary());
        lblTotalMesa.setFont(new Font("Segoe UI", Font.BOLD, 17));

        cardMesa.add(Box.createVerticalGlue());

        btnRevisarPedido = new UITheme.RoundedButton("Revisar Cesta / Pedir  →", UITheme.RoundedButton.ButtonStyle.PRIMARY, 18);
        btnRevisarPedido.setPreferredSize(new Dimension(300, 48));
        btnRevisarPedido.setMaximumSize(new Dimension(320, 48));
        btnRevisarPedido.addActionListener(e -> mainFrame.mostrarPantalla("P06"));
        cardMesa.add(btnRevisarPedido);

        split.add(cardMesa, BorderLayout.EAST);
        add(split, BorderLayout.CENTER);

        actualizarResumenMesa();
    }

    /**
     * Añade al panel una fila "etiqueta ... valor" del resumen de la mesa.
     *
     * @param parent       panel donde se añade la fila
     * @param etiqueta     texto de la izquierda
     * @param valorInicial valor inicial de la derecha
     * @return etiqueta del valor, para actualizarla después
     */
    private JLabel crearFilaMetrica(JPanel parent, String etiqueta, String valorInicial) {
        JPanel row = new JPanel(new BorderLayout());
        row.setOpaque(false);
        row.setMaximumSize(new Dimension(320, 26));

        JLabel lblEtiq = new JLabel(etiqueta);
        lblEtiq.setFont(UITheme.FONT_BODY);
        lblEtiq.setForeground(UITheme.getTextSecondary());

        JLabel lblVal = new JLabel(valorInicial);
        lblVal.setFont(UITheme.FONT_BODY_BOLD);
        lblVal.setForeground(UITheme.getTextPrimary());

        row.add(lblEtiq, BorderLayout.WEST);
        row.add(lblVal, BorderLayout.EAST);
        parent.add(row);
        return lblVal;
    }

    /**
     * Recalcula y muestra el resumen de la mesa: número de productos, calorías, precio de la cesta, lo ya enviado a cocina y el total.
     */
    public void actualizarResumenMesa() {
        int items = kioscoController.getCantidadTotalItems();
        double cals = kioscoController.calcularCaloriasTotalesComanda();
        double precioCesta = kioscoController.calcularPrecioTotalComanda();
        double enviado = kioscoController.getTotalAcumuladoMesa();
        double totalGeneral = kioscoController.getTotalGeneralMesa();

        if (lblItemsCount != null) {
            lblItemsCount.setText(items + (items == 1 ? " plato" : " platos"));
        }
        if (lblCaloriasTotal != null) {
            lblCaloriasTotal.setText(String.format("%.0f kcal", cals));
        }
        if (lblPrecioCesta != null) {
            lblPrecioCesta.setText(String.format("%.2f €", precioCesta));
        }
        if (lblEnviadoCocina != null) {
            lblEnviadoCocina.setText(String.format("%.2f €", enviado));
        }
        if (lblTotalMesa != null) {
            lblTotalMesa.setText(String.format("%.2f €", totalGeneral));
        }
        if (btnRevisarPedido != null) {
            btnRevisarPedido.setEnabled(items > 0 || enviado > 0);
        }
        repaint();
    }

    /**
     * Vuelve a construir la pantalla con los colores del tema actual. Se llama al cambiar entre modo claro y oscuro.
     */
    public void refrescarTema() {
        initUI();
        actualizarResumenMesa();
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
