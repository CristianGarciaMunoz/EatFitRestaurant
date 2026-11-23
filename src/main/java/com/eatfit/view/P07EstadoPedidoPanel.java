package com.eatfit.view;

import com.eatfit.controller.KioscoController;
import com.eatfit.model.Comanda;

import javax.swing.*;
import java.awt.*;

/**
 * Pantalla de Estado del Pedido y Notificación de Cocina (P07 / RN-10).
 * Muestra el éxito del envío a cocina, stepper visual de preparación (iniciando en PENDIENTE),
 * desglose de importe de comanda y acumulado de la mesa, y opciones para seguir pidiendo o finalizar la estancia.
 */
public class P07EstadoPedidoPanel extends JPanel {

    private final MainFrame mainFrame;
    private final KioscoController kioscoController;

    private JLabel lblComandaId;
    private JLabel lblMesa;
    private JLabel lblTotalPedido;
    private JLabel lblTotalAcumuladoMesa;
    private JLabel lblEstadoActual;

    public P07EstadoPedidoPanel(MainFrame mainFrame, KioscoController kioscoController) {
        this.mainFrame = mainFrame;
        this.kioscoController = kioscoController;
        setLayout(new BorderLayout());
        setOpaque(false);

        initUI();
        UITheme.addThemeChangeListener(this::refrescarTema);
    }

    private void initUI() {
        removeAll();
        setBorder(BorderFactory.createEmptyBorder(24, 36, 24, 36));

        JPanel split = new JPanel(new GridLayout(1, 2, 28, 0));
        split.setOpaque(false);

        // ==========================================
        // 1. Tarjeta Hero Izquierda (Éxito y Stepper)
        // ==========================================
        UITheme.RoundedPanel cardHero = new UITheme.RoundedPanel(24, UITheme.getBgSurface());
        cardHero.setLayout(new BoxLayout(cardHero, BoxLayout.Y_AXIS));
        cardHero.setBorder(BorderFactory.createEmptyBorder(36, 36, 32, 36));

        // Icono de Check en Círculo Verde Vectorial
        JPanel iconRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        iconRow.setOpaque(false);
        iconRow.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel checkCircle = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(UITheme.getAlertOkBg());
                g2.fillOval(0, 0, 52, 52);

                Icon checkIcon = UITheme.createCheckIcon(26, UITheme.getAlertOkFg());
                checkIcon.paintIcon(this, g2, 13, 13);
                g2.dispose();
            }
        };
        checkCircle.setPreferredSize(new Dimension(52, 52));
        checkCircle.setOpaque(false);
        iconRow.add(checkCircle);

        JLabel lblTagExito = new JLabel("  ¡PEDIDO CONFIRMADO!");
        lblTagExito.setFont(UITheme.FONT_TITLE_MD);
        lblTagExito.setForeground(UITheme.getAlertOkFg());
        iconRow.add(lblTagExito);
        cardHero.add(iconRow);

        cardHero.add(Box.createVerticalStrut(20));

        JLabel lblTitHero = new JLabel("¡Tu comanda ya está en cocina!");
        lblTitHero.setFont(new Font("Segoe UI", Font.BOLD, 26));
        lblTitHero.setForeground(UITheme.getTextPrimary());
        lblTitHero.setAlignmentX(Component.LEFT_ALIGNMENT);
        cardHero.add(lblTitHero);

        cardHero.add(Box.createVerticalStrut(10));

        JLabel lblDescHero = new JLabel("<html>El equipo de cocina ha recibido tu pedido y los ingredientes ya se han descontado de almacén de forma atómica.</html>");
        lblDescHero.setFont(UITheme.FONT_BODY);
        lblDescHero.setForeground(UITheme.getTextSecondary());
        lblDescHero.setAlignmentX(Component.LEFT_ALIGNMENT);
        cardHero.add(lblDescHero);

        cardHero.add(Box.createVerticalStrut(24));

        // Stepper visual de estados (Recibido [Activo] -> En preparación -> Servido)
        JPanel stepperPanel = crearStepperVisual();
        stepperPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
        cardHero.add(stepperPanel);

        cardHero.add(Box.createVerticalGlue());

        // Tarjeta informativa de estancia de mesa
        UITheme.RoundedPanel cardEstancia = new UITheme.RoundedPanel(16, UITheme.getBgSageSoft());
        cardEstancia.setLayout(new BorderLayout(14, 0));
        cardEstancia.setBorder(BorderFactory.createEmptyBorder(14, 18, 14, 18));
        cardEstancia.setAlignmentX(Component.LEFT_ALIGNMENT);
        cardEstancia.setMaximumSize(new Dimension(540, 72));

        JLabel iconEstancia = new JLabel();
        iconEstancia.setIcon(UITheme.createBowlIcon(28, UITheme.getBrandPrimary()));
        cardEstancia.add(iconEstancia, BorderLayout.WEST);

        JLabel lblEstanciaDesc = new JLabel("<html><b>Sesión de mesa activa:</b> Puedes seguir pidiendo más rondas de boles o platos en cualquier momento desde esta misma pantalla o pagar al terminar.</html>");
        lblEstanciaDesc.setFont(UITheme.FONT_MICRO);
        lblEstanciaDesc.setForeground(UITheme.getTextPrimary());
        cardEstancia.add(lblEstanciaDesc, BorderLayout.CENTER);

        cardHero.add(cardEstancia);
        split.add(cardHero);

        // ==========================================
        // 2. Tarjeta Derecha (Resumen y Botones de acción)
        // ==========================================
        UITheme.RoundedPanel cardRight = new UITheme.RoundedPanel(24, UITheme.getBgSurface());
        cardRight.setLayout(new BoxLayout(cardRight, BoxLayout.Y_AXIS));
        cardRight.setBorder(BorderFactory.createEmptyBorder(36, 36, 32, 36));

        JLabel lblTitDer = new JLabel("Detalles del Servicio");
        lblTitDer.setFont(UITheme.FONT_TITLE_MD);
        lblTitDer.setForeground(UITheme.getTextPrimary());
        lblTitDer.setAlignmentX(Component.LEFT_ALIGNMENT);
        cardRight.add(lblTitDer);

        cardRight.add(Box.createVerticalStrut(20));

        lblComandaId = crearFilaResumen(cardRight, "Número de comanda", "#---");
        cardRight.add(Box.createVerticalStrut(14));
        lblMesa = crearFilaResumen(cardRight, "Mesa asignada", "Mesa 01");
        cardRight.add(Box.createVerticalStrut(14));
        lblTotalPedido = crearFilaResumen(cardRight, "Importe de esta comanda", "0.00 €");
        cardRight.add(Box.createVerticalStrut(14));
        lblTotalAcumuladoMesa = crearFilaResumen(cardRight, "Total acumulado mesa (a pagar)", "0.00 €");
        cardRight.add(Box.createVerticalStrut(14));
        lblEstadoActual = crearFilaResumen(cardRight, "Estado en cocina", "PENDIENTE");

        cardRight.add(Box.createVerticalStrut(24));

        // Mensaje de permanencia
        UITheme.RoundedPanel avisoPermanencia = new UITheme.RoundedPanel(14, UITheme.getBgSurfaceAlt());
        avisoPermanencia.setLayout(new BorderLayout());
        avisoPermanencia.setBorder(BorderFactory.createEmptyBorder(14, 16, 14, 16));
        avisoPermanencia.setMaximumSize(new Dimension(460, 68));
        avisoPermanencia.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lblPerm = new JLabel("<html>Por favor, toma asiento en tu mesa. El personal del restaurante te servirá los platos en cuanto estén listos.</html>");
        lblPerm.setFont(UITheme.FONT_SMALL);
        lblPerm.setForeground(UITheme.getTextSecondary());
        avisoPermanencia.add(lblPerm, BorderLayout.CENTER);
        cardRight.add(avisoPermanencia);

        cardRight.add(Box.createVerticalGlue());

        // Botones de acción de la mesa: Seguir en la mesa vs Finalizar e ir a pagar en mostrador
        JPanel btnColumn = new JPanel();
        btnColumn.setLayout(new BoxLayout(btnColumn, BoxLayout.Y_AXIS));
        btnColumn.setOpaque(false);
        btnColumn.setMaximumSize(new Dimension(460, 105));
        btnColumn.setAlignmentX(Component.LEFT_ALIGNMENT);

        UITheme.RoundedButton btnSeguir = new UITheme.RoundedButton("Seguir en la mesa / Pedir más  →", UITheme.RoundedButton.ButtonStyle.SECONDARY, 16);
        btnSeguir.setPreferredSize(new Dimension(450, 46));
        btnSeguir.setMaximumSize(new Dimension(460, 46));
        btnSeguir.setAlignmentX(Component.CENTER_ALIGNMENT);
        btnSeguir.addActionListener(e -> mainFrame.mostrarPantalla("P02"));
        btnColumn.add(btnSeguir);

        btnColumn.add(Box.createVerticalStrut(10));

        UITheme.RoundedButton btnFinalizar = new UITheme.RoundedButton("Finalizar comida e ir a pagar en mostrador", UITheme.RoundedButton.ButtonStyle.PRIMARY, 16);
        btnFinalizar.setPreferredSize(new Dimension(450, 46));
        btnFinalizar.setMaximumSize(new Dimension(460, 46));
        btnFinalizar.setAlignmentX(Component.CENTER_ALIGNMENT);
        btnFinalizar.addActionListener(e -> confirmarFinalizarMesa());
        btnColumn.add(btnFinalizar);

        cardRight.add(btnColumn);
        split.add(cardRight);

        add(split, BorderLayout.CENTER);
    }

    private JPanel crearStepperVisual() {
        JPanel p = new JPanel(new GridLayout(1, 3, 10, 0));
        p.setOpaque(false);
        p.setMaximumSize(new Dimension(540, 52));

        // Recibido activo en verde; los pasos posteriores inactivos al entrar la comanda
        p.add(crearPasoStepper("1. Recibido", true));
        p.add(crearPasoStepper("2. En preparación", false));
        p.add(crearPasoStepper("3. Servido", false));
        return p;
    }

    private JPanel crearPasoStepper(String texto, boolean activo) {
        UITheme.RoundedPanel p = new UITheme.RoundedPanel(12, activo ? UITheme.getBgSageSoft() : UITheme.getBgSurfaceAlt());
        p.setLayout(new FlowLayout(FlowLayout.CENTER, 6, 8));
        JLabel l = new JLabel(texto);
        l.setFont(UITheme.FONT_SMALL_BOLD);
        l.setForeground(activo ? UITheme.getBrandPrimary() : UITheme.getTextMuted());
        p.add(l);
        return p;
    }

    private JLabel crearFilaResumen(JPanel parent, String label, String val) {
        JPanel row = new JPanel(new BorderLayout());
        row.setOpaque(false);
        row.setMaximumSize(new Dimension(460, 24));
        row.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel l = new JLabel(label);
        l.setFont(UITheme.FONT_SMALL);
        l.setForeground(UITheme.getTextSecondary());

        JLabel v = new JLabel(val);
        v.setFont(UITheme.FONT_BODY_BOLD);
        v.setForeground(UITheme.getTextPrimary());

        row.add(l, BorderLayout.WEST);
        row.add(v, BorderLayout.EAST);
        parent.add(row);
        return v;
    }

    public void iniciarPantallaEstado() {
        Comanda ultima = kioscoController.getUltimaComandaEnviada();
        if (lblComandaId != null) {
            lblComandaId.setText(ultima != null ? "#" + ultima.getIdComanda() : "#---");
        }
        if (lblMesa != null) {
            lblMesa.setText("Mesa " + String.format("%02d", kioscoController.getNumeroMesa()));
        }
        if (lblTotalPedido != null) {
            lblTotalPedido.setText(ultima != null ? String.format("%.2f €", ultima.calcularPrecioTotalComanda()) : "0.00 €");
        }
        if (lblTotalAcumuladoMesa != null) {
            lblTotalAcumuladoMesa.setText(String.format("%.2f €", kioscoController.getTotalAcumuladoMesa()));
        }
        if (lblEstadoActual != null) {
            lblEstadoActual.setText("PENDIENTE");
        }
    }

    private void confirmarFinalizarMesa() {
        double totalAcumulado = kioscoController.getTotalAcumuladoMesa();
        int resp = JOptionPane.showConfirmDialog(this,
                "Se cerrará la sesión de la Mesa " + kioscoController.getNumeroMesa() + ".\n"
                        + "Importe total a pagar en mostrador: " + String.format("%.2f €", totalAcumulado) + ".\n"
                        + "¿Deseas finalizar el servicio de la mesa?",
                "Finalizar Servicio de Mesa",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.QUESTION_MESSAGE);

        if (resp == JOptionPane.YES_OPTION) {
            kioscoController.reiniciarSesionMesa();
            mainFrame.actualizarBarraSuperior();
            mainFrame.mostrarPantalla("P01");
        }
    }

    public void refrescarTema() {
        initUI();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setColor(UITheme.getBgCanvas());
        g2.fillRect(0, 0, getWidth(), getHeight());
        g2.dispose();
    }
}
