package com.eatfit.view;

import com.eatfit.controller.KioscoController;
import com.eatfit.model.Alergeno;
import com.eatfit.model.BolPersonalizado;
import com.eatfit.model.Comanda;
import com.eatfit.model.LineaBol;
import com.eatfit.model.PlatoFijo;

import javax.swing.*;
import java.awt.*;
import java.util.LinkedHashSet;
import java.util.Set;

/**
 * Pantalla de Resumen de Comanda de Mesa (Carrito / P06 / CU-05).
 * Permite revisar boles y platos de la ronda actual, visualizar importes acumulados de la mesa,
 * desglosar alérgenos acumulados (RN-05), eliminar ítems (FA-01) y confirmar el pedido
 * enviándolo a cocina (CL-05, CL-10, RN-06).
 */
public class P06ResumenComandaPanel extends JPanel {

    private final MainFrame mainFrame;
    private final KioscoController kioscoController;

    private JPanel listaItemsPanel;
    private JPanel bannerAlergenosMesa;
    private JLabel lblTotalEuros;
    private JLabel lblTotalCalorias;
    private JLabel lblTotalMacros;
    private JLabel lblYaEnviadoMesa;
    private JPanel filaYaEnviado;
    private UITheme.RoundedButton btnConfirmar;

    /**
     * Crea la pantalla P06 (resumen del pedido antes de enviarlo a cocina).
     *
     * @param mainFrame        ventana principal, para navegar
     * @param kioscoController controlador del kiosco (comanda actual)
     */
    public P06ResumenComandaPanel(MainFrame mainFrame, KioscoController kioscoController) {
        this.mainFrame = mainFrame;
        this.kioscoController = kioscoController;
        setLayout(new BorderLayout());
        setOpaque(false);

        initUI();
        UITheme.addThemeChangeListener(this::refrescarTema);
    }

    /**
     * Construye la pantalla: a la izquierda la lista de productos y el aviso de alérgenos; a la derecha los totales (precio, calorías, macros, ya enviado) y el botón confirmar.
     */
    private void initUI() {
        removeAll();
        setBorder(BorderFactory.createEmptyBorder(18, 32, 18, 32));

        JPanel split = new JPanel(new BorderLayout(24, 0));
        split.setOpaque(false);

        // ==========================================
        // 1. Columna Izquierda: Lista de Ítems y Alérgenos
        // ==========================================
        JPanel leftPanel = new JPanel(new BorderLayout(0, 14));
        leftPanel.setOpaque(false);

        JPanel headerLeft = new JPanel();
        headerLeft.setLayout(new BoxLayout(headerLeft, BoxLayout.Y_AXIS));
        headerLeft.setOpaque(false);

        JLabel lblTit = new JLabel("Resumen de tu Pedido");
        lblTit.setFont(UITheme.FONT_TITLE_LG);
        lblTit.setForeground(UITheme.getTextPrimary());
        headerLeft.add(lblTit);

        JLabel lblSub = new JLabel("Revisa los boles y platos antes de confirmar y enviar tu pedido a cocina.");
        lblSub.setFont(UITheme.FONT_SMALL);
        lblSub.setForeground(UITheme.getTextSecondary());
        headerLeft.add(lblSub);
        leftPanel.add(headerLeft, BorderLayout.NORTH);

        // Lista de ítems con Scroll
        listaItemsPanel = new JPanel();
        listaItemsPanel.setLayout(new BoxLayout(listaItemsPanel, BoxLayout.Y_AXIS));
        listaItemsPanel.setOpaque(false);

        JScrollPane scrollItems = new JScrollPane(listaItemsPanel);
        scrollItems.setOpaque(false);
        scrollItems.getViewport().setOpaque(false);
        scrollItems.setBorder(null);
        scrollItems.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        scrollItems.getVerticalScrollBar().setUnitIncrement(16);
        leftPanel.add(scrollItems, BorderLayout.CENTER);

        // Banner inferior de alérgenos acumulados en la mesa (RN-05)
        bannerAlergenosMesa = new UITheme.RoundedPanel(16, UITheme.getAlertWarnBg());
        bannerAlergenosMesa.setLayout(new FlowLayout(FlowLayout.LEFT, 10, 8));
        bannerAlergenosMesa.setPreferredSize(new Dimension(740, 48));
        leftPanel.add(bannerAlergenosMesa, BorderLayout.SOUTH);

        split.add(leftPanel, BorderLayout.CENTER);

        // ==========================================
        // 2. Columna Derecha: Totales y Confirmación (360px)
        // ==========================================
        UITheme.RoundedPanel cardTotal = new UITheme.RoundedPanel(22, UITheme.getBgSurface());
        cardTotal.setPreferredSize(new Dimension(360, 540));
        cardTotal.setMinimumSize(new Dimension(360, 500));
        cardTotal.setMaximumSize(new Dimension(360, 620));
        cardTotal.setLayout(new BoxLayout(cardTotal, BoxLayout.Y_AXIS));
        cardTotal.setBorder(BorderFactory.createEmptyBorder(26, 24, 26, 24));

        JLabel lblTitTot = new JLabel("Total de tu mesa");
        lblTitTot.setFont(new Font("Segoe UI", Font.BOLD, 22));
        lblTitTot.setForeground(UITheme.getTextPrimary());
        cardTotal.add(lblTitTot);

        JLabel lblMesa = new JLabel("Mesa " + String.format("%02d", kioscoController.getNumeroMesa()) + " · Servicio en sala");
        lblMesa.setFont(UITheme.FONT_SMALL);
        lblMesa.setForeground(UITheme.getTextMuted());
        cardTotal.add(lblMesa);

        cardTotal.add(Box.createVerticalStrut(20));

        lblTotalCalorias = crearFilaDetalle(cardTotal, "Calorías comanda activa:", "0 kcal");
        cardTotal.add(Box.createVerticalStrut(14));

        // Desglose de macronutrientes en dos líneas independientes para evitar colisiones
        JLabel lblMacroTit = new JLabel("Macronutrientes (P / C / G):");
        lblMacroTit.setFont(UITheme.FONT_SMALL);
        lblMacroTit.setForeground(UITheme.getTextSecondary());
        lblMacroTit.setAlignmentX(Component.LEFT_ALIGNMENT);
        cardTotal.add(lblMacroTit);

        cardTotal.add(Box.createVerticalStrut(4));

        lblTotalMacros = new JLabel("P: 0g  ·  C: 0g  ·  G: 0g");
        lblTotalMacros.setFont(UITheme.FONT_BODY_BOLD);
        lblTotalMacros.setForeground(UITheme.getTextPrimary());
        lblTotalMacros.setAlignmentX(Component.LEFT_ALIGNMENT);
        cardTotal.add(lblTotalMacros);

        cardTotal.add(Box.createVerticalStrut(16));

        // Fila condicional para importes ya enviados previamente a cocina en esta mesa
        filaYaEnviado = new JPanel(new BorderLayout());
        filaYaEnviado.setOpaque(false);
        filaYaEnviado.setMaximumSize(new Dimension(320, 24));
        filaYaEnviado.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lblEtiqEnviado = new JLabel("Ya enviado a cocina:");
        lblEtiqEnviado.setFont(UITheme.FONT_SMALL);
        lblEtiqEnviado.setForeground(UITheme.getTextSecondary());
        lblYaEnviadoMesa = new JLabel("0.00 €");
        lblYaEnviadoMesa.setFont(UITheme.FONT_BODY_BOLD);
        lblYaEnviadoMesa.setForeground(UITheme.getTextPrimary());
        filaYaEnviado.add(lblEtiqEnviado, BorderLayout.WEST);
        filaYaEnviado.add(lblYaEnviadoMesa, BorderLayout.EAST);
        filaYaEnviado.setVisible(false);
        cardTotal.add(filaYaEnviado);

        cardTotal.add(Box.createVerticalStrut(16));

        // Separador
        JSeparator sep = new JSeparator();
        sep.setForeground(UITheme.getBorderSubtle());
        sep.setMaximumSize(new Dimension(320, 2));
        sep.setAlignmentX(Component.LEFT_ALIGNMENT);
        cardTotal.add(sep);

        cardTotal.add(Box.createVerticalStrut(16));

        // Importe total destacado
        JPanel precioBox = new JPanel(new BorderLayout());
        precioBox.setOpaque(false);
        precioBox.setMaximumSize(new Dimension(320, 48));
        precioBox.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lblEtiqTot = new JLabel("Esta comanda:");
        lblEtiqTot.setFont(UITheme.FONT_TITLE_MD);
        lblEtiqTot.setForeground(UITheme.getTextPrimary());

        lblTotalEuros = new JLabel("0.00 €");
        lblTotalEuros.setFont(new Font("Segoe UI", Font.BOLD, 26));
        lblTotalEuros.setForeground(UITheme.getBrandPrimary());

        precioBox.add(lblEtiqTot, BorderLayout.WEST);
        precioBox.add(lblTotalEuros, BorderLayout.EAST);
        cardTotal.add(precioBox);

        cardTotal.add(Box.createVerticalGlue());

        // Botón Confirmar y Enviar a Cocina
        btnConfirmar = new UITheme.RoundedButton("Confirmar y Enviar a Cocina  →", UITheme.RoundedButton.ButtonStyle.PRIMARY, 18);
        btnConfirmar.setPreferredSize(new Dimension(312, 50));
        btnConfirmar.setMaximumSize(new Dimension(320, 50));
        btnConfirmar.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btnConfirmar.setAlignmentX(Component.LEFT_ALIGNMENT);
        btnConfirmar.addActionListener(e -> confirmarPedido());
        cardTotal.add(btnConfirmar);

        split.add(cardTotal, BorderLayout.EAST);
        add(split, BorderLayout.CENTER);

        cargarContenidoComanda();
    }

    /**
     * Añade al panel de totales una fila "etiqueta ... valor".
     *
     * @param parent     panel donde se añade
     * @param label      texto de la izquierda
     * @param initialVal valor inicial
     * @return etiqueta del valor, para actualizarla después
     */
    private JLabel crearFilaDetalle(JPanel parent, String label, String initialVal) {
        JPanel row = new JPanel(new BorderLayout());
        row.setOpaque(false);
        row.setMaximumSize(new Dimension(320, 24));
        row.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel l = new JLabel(label);
        l.setFont(UITheme.FONT_SMALL);
        l.setForeground(UITheme.getTextSecondary());

        JLabel v = new JLabel(initialVal);
        v.setFont(UITheme.FONT_BODY_BOLD);
        v.setForeground(UITheme.getTextPrimary());

        row.add(l, BorderLayout.WEST);
        row.add(v, BorderLayout.EAST);
        parent.add(row);
        return v;
    }

    /**
     * Rellena la lista con los boles y platos de la comanda actual, junta todos sus alérgenos y actualiza los totales.
     * Si la comanda está vacía, muestra un mensaje y desactiva el botón confirmar.
     */
    public void cargarContenidoComanda() {
        if (listaItemsPanel == null) return;
        listaItemsPanel.removeAll();

        Comanda comanda = kioscoController.getComandaActual();
        int totalItems = kioscoController.getCantidadTotalItems();
        Set<Alergeno> alersTotales = new LinkedHashSet<>();

        double sumCalorias = 0.0;
        double sumProt = 0.0;
        double sumCarb = 0.0;
        double sumGras = 0.0;

        if (totalItems == 0) {
            JPanel vacioPanel = new JPanel();
            vacioPanel.setLayout(new BoxLayout(vacioPanel, BoxLayout.Y_AXIS));
            vacioPanel.setOpaque(false);
            vacioPanel.setBorder(BorderFactory.createEmptyBorder(60, 40, 40, 40));

            JLabel lblVacio = new JLabel("Tu comanda está vacía");
            lblVacio.setFont(UITheme.FONT_TITLE_MD);
            lblVacio.setForeground(UITheme.getTextMuted());
            lblVacio.setAlignmentX(Component.CENTER_ALIGNMENT);
            vacioPanel.add(lblVacio);

            vacioPanel.add(Box.createVerticalStrut(12));
            JLabel lblVacioSub = new JLabel("Añade platos de la carta fija o crea tu propio bol para continuar.");
            lblVacioSub.setFont(UITheme.FONT_BODY);
            lblVacioSub.setForeground(UITheme.getTextSecondary());
            lblVacioSub.setAlignmentX(Component.CENTER_ALIGNMENT);
            vacioPanel.add(lblVacioSub);

            listaItemsPanel.add(vacioPanel);
        } else {
            // 1. Listar Boles Personalizados
            if (comanda.getBoles() != null) {
                for (int i = 0; i < comanda.getBoles().size(); i++) {
                    BolPersonalizado bol = comanda.getBoles().get(i);
                    final int idx = i;

                    sumCalorias += bol.getCaloriasTotales();
                    sumProt += bol.getProteinasTotales();
                    sumCarb += bol.getCarbohidratosTotales();
                    sumGras += bol.getGrasasTotales();
                    alersTotales.addAll(bol.getAlergenosAcumulados());

                    listaItemsPanel.add(crearFilaBol(bol, idx));
                    listaItemsPanel.add(Box.createVerticalStrut(12));
                }
            }

            // 2. Listar Platos Fijos
            if (comanda.getPlatosFijos() != null) {
                for (int i = 0; i < comanda.getPlatosFijos().size(); i++) {
                    PlatoFijo plato = comanda.getPlatosFijos().get(i);
                    final int idx = i;

                    sumCalorias += plato.getCaloriasTotales();
                    sumProt += plato.getProteinasTotales();
                    sumCarb += plato.getCarbohidratosTotales();
                    sumGras += plato.getGrasasTotales();
                    alersTotales.addAll(plato.getAlergenosAcumulados());

                    listaItemsPanel.add(crearFilaPlato(plato, idx));
                    listaItemsPanel.add(Box.createVerticalStrut(12));
                }
            }
        }

        // Actualizar banner de alérgenos
        actualizarBannerAlergenos(alersTotales);

        // Actualizar métricas del panel derecho
        if (lblTotalCalorias != null) {
            lblTotalCalorias.setText(String.format("%.0f kcal", sumCalorias));
        }
        if (lblTotalMacros != null) {
            lblTotalMacros.setText(String.format("P: %.0fg  ·  C: %.0fg  ·  G: %.0fg", sumProt, sumCarb, sumGras));
        }

        double totalActiva = kioscoController.calcularPrecioTotalComanda();
        double totalAcumuladoMesa = kioscoController.getTotalAcumuladoMesa();

        if (totalAcumuladoMesa > 0 && filaYaEnviado != null && lblYaEnviadoMesa != null) {
            filaYaEnviado.setVisible(true);
            lblYaEnviadoMesa.setText(String.format("%.2f €", totalAcumuladoMesa));
        } else if (filaYaEnviado != null) {
            filaYaEnviado.setVisible(false);
        }

        if (lblTotalEuros != null) {
            lblTotalEuros.setText(String.format("%.2f €", totalActiva));
        }

        if (btnConfirmar != null) {
            btnConfirmar.setEnabled(totalItems > 0);
        }

        listaItemsPanel.revalidate();
        listaItemsPanel.repaint();
    }

    /**
     * Crea la fila de un bol personalizado: ingredientes, datos nutricionales, precio y botón eliminar.
     *
     * @param bol   bol a mostrar
     * @param index posición en la comanda (para eliminarlo)
     * @return fila del bol
     */
    private JPanel crearFilaBol(BolPersonalizado bol, int index) {
        UITheme.RoundedPanel card = new UITheme.RoundedPanel(16, UITheme.getBgSurface());
        card.setLayout(new BorderLayout(14, 0));
        card.setBorder(BorderFactory.createEmptyBorder(14, 18, 14, 18));
        card.setMaximumSize(new Dimension(800, 95));

        JPanel info = new JPanel();
        info.setLayout(new BoxLayout(info, BoxLayout.Y_AXIS));
        info.setOpaque(false);

        JLabel lblTit = new JLabel("Bol Personalizado #" + (index + 1) + "  ·  " + String.format("%.2f €", bol.getPrecioTotal()));
        lblTit.setIcon(UITheme.createBowlIcon(16, UITheme.getBrandPrimary()));
        lblTit.setFont(UITheme.FONT_BODY_BOLD);
        lblTit.setForeground(UITheme.getTextPrimary());
        info.add(lblTit);

        StringBuilder sb = new StringBuilder();
        if (bol.getLineasIngredientes() != null) {
            for (int j = 0; j < bol.getLineasIngredientes().size(); j++) {
                LineaBol lb = bol.getLineasIngredientes().get(j);
                sb.append(lb.getIngrediente().getNombre()).append(" (").append(lb.getCantidadGramos()).append("g)");
                if (j < bol.getLineasIngredientes().size() - 1) sb.append(", ");
            }
        }
        JLabel lblIngs = new JLabel("<html><div style='width: 480px;'>" + sb.toString() + "</div></html>");
        lblIngs.setFont(UITheme.FONT_MICRO);
        lblIngs.setForeground(UITheme.getTextSecondary());
        info.add(lblIngs);

        JLabel lblMet = new JLabel(String.format("%.0f kcal · P: %.0fg · C: %.0fg · G: %.0fg",
                bol.getCaloriasTotales(), bol.getProteinasTotales(), bol.getCarbohidratosTotales(), bol.getGrasasTotales()));
        lblMet.setFont(UITheme.FONT_MICRO);
        lblMet.setForeground(UITheme.getBrandPrimary());
        info.add(lblMet);

        card.add(info, BorderLayout.CENTER);

        // Botón eliminar con icono vectorial
        UITheme.RoundedButton btnDel = new UITheme.RoundedButton("Eliminar", UITheme.createTrashIcon(14, UITheme.getAlertErrFg()), UITheme.RoundedButton.ButtonStyle.DANGER, 12);
        btnDel.setPreferredSize(new Dimension(105, 34));
        btnDel.setFont(UITheme.FONT_MICRO);
        btnDel.addActionListener(e -> {
            kioscoController.eliminarBolDeComanda(index);
            mainFrame.actualizarBarraSuperior();
            cargarContenidoComanda();
        });
        card.add(btnDel, BorderLayout.EAST);

        return card;
    }

    /**
     * Crea la fila de un plato fijo: nombre, datos nutricionales, precio y botón eliminar.
     *
     * @param plato plato a mostrar
     * @param index posición en la comanda (para eliminarlo)
     * @return fila del plato
     */
    private JPanel crearFilaPlato(PlatoFijo plato, int index) {
        UITheme.RoundedPanel card = new UITheme.RoundedPanel(16, UITheme.getBgSurface());
        card.setLayout(new BorderLayout(14, 0));
        card.setBorder(BorderFactory.createEmptyBorder(14, 18, 14, 18));
        card.setMaximumSize(new Dimension(800, 80));

        JPanel info = new JPanel();
        info.setLayout(new BoxLayout(info, BoxLayout.Y_AXIS));
        info.setOpaque(false);

        JLabel lblTit = new JLabel(plato.getNombre() + "  ·  " + String.format("%.2f €", plato.getPrecioBase()));
        lblTit.setIcon(UITheme.createLeafIcon(16, UITheme.getBrandPrimary()));
        lblTit.setFont(UITheme.FONT_BODY_BOLD);
        lblTit.setForeground(UITheme.getTextPrimary());
        info.add(lblTit);

        JLabel lblDesc = new JLabel(plato.getDescripcion());
        lblDesc.setFont(UITheme.FONT_MICRO);
        lblDesc.setForeground(UITheme.getTextSecondary());
        info.add(lblDesc);

        JLabel lblMet = new JLabel(String.format("%.0f kcal · P: %.0fg · C: %.0fg · G: %.0fg",
                plato.getCaloriasTotales(), plato.getProteinasTotales(), plato.getCarbohidratosTotales(), plato.getGrasasTotales()));
        lblMet.setFont(UITheme.FONT_MICRO);
        lblMet.setForeground(UITheme.getBrandPrimary());
        info.add(lblMet);

        card.add(info, BorderLayout.CENTER);

        // Botón eliminar con icono vectorial
        UITheme.RoundedButton btnDel = new UITheme.RoundedButton("Eliminar", UITheme.createTrashIcon(14, UITheme.getAlertErrFg()), UITheme.RoundedButton.ButtonStyle.DANGER, 12);
        btnDel.setPreferredSize(new Dimension(105, 34));
        btnDel.setFont(UITheme.FONT_MICRO);
        btnDel.addActionListener(e -> {
            kioscoController.eliminarPlatoFijoDeComanda(index);
            mainFrame.actualizarBarraSuperior();
            cargarContenidoComanda();
        });
        card.add(btnDel, BorderLayout.EAST);

        return card;
    }

    /**
     * Muestra la barra "Alérgenos en tu pedido" con todos los alérgenos de la comanda (o la oculta si no hay).
     *
     * @param alers alérgenos de todos los productos
     */
    private void actualizarBannerAlergenos(Set<Alergeno> alers) {
        if (bannerAlergenosMesa == null) return;
        bannerAlergenosMesa.removeAll();

        JLabel lblTag = new JLabel("Alérgenos en tu pedido: ");
        lblTag.setIcon(UITheme.createAlertIcon(14, UITheme.getAlertWarnFg()));
        lblTag.setFont(UITheme.FONT_SMALL_BOLD);
        lblTag.setForeground(UITheme.getAlertWarnFg());
        bannerAlergenosMesa.add(lblTag);

        if (alers.isEmpty()) {
            JLabel lblNinguno = new JLabel("Ninguno detectado");
            lblNinguno.setFont(UITheme.FONT_SMALL);
            lblNinguno.setForeground(UITheme.getAlertWarnFg());
            bannerAlergenosMesa.add(lblNinguno);
        } else {
            for (Alergeno a : alers) {
                JLabel chip = new JLabel("[" + a.getNombre() + "]");
                chip.setFont(UITheme.FONT_SMALL_BOLD);
                chip.setForeground(UITheme.getAlertWarnFg());
                bannerAlergenosMesa.add(chip);
            }
        }
        bannerAlergenosMesa.revalidate();
        bannerAlergenosMesa.repaint();
    }

    /**
     * Pide confirmación y envía la comanda a cocina. Si va bien, pasa a P07 (estado del pedido).
     * Si falta stock u ocurre un error, muestra el mensaje y no cambia de pantalla.
     */
    private void confirmarPedido() {
        if (kioscoController.getCantidadTotalItems() == 0) {
            UITheme.mostrarMensaje(this, "No puedes confirmar una comanda vacía.", "Aviso", JOptionPane.WARNING_MESSAGE);
            return;
        }

        boolean confirmado = UITheme.mostrarConfirmacion(this,
                "Vas a confirmar y enviar este pedido a cocina por un importe de "
                        + String.format("%.2f €", kioscoController.calcularPrecioTotalComanda())
                        + ".\n¿Deseas confirmar y enviar el pedido?",
                "Confirmación de Pedido · Mesa " + kioscoController.getNumeroMesa(),
                false);

        if (confirmado) {
            try {
                boolean exito = kioscoController.confirmarYEnviarPedido();
                if (exito) {
                    mainFrame.actualizarBarraSuperior();
                    mainFrame.mostrarPantalla("P07");
                } else {
                    UITheme.mostrarMensaje(this,
                            "Error al registrar la comanda. Por favor, avisa al personal del restaurante.",
                            "Error de Persistencia",
                            JOptionPane.ERROR_MESSAGE);
                }
            } catch (IllegalStateException ex) {
                UITheme.mostrarMensaje(this,
                        ex.getMessage(),
                        "Stock Insuficiente",
                        JOptionPane.ERROR_MESSAGE);
            } catch (Exception ex) {
                // Seguridad (AUD-03): el detalle técnico va al log, no a la pantalla del cliente
                java.util.logging.Logger.getLogger(P06ResumenComandaPanel.class.getName())
                        .log(java.util.logging.Level.SEVERE, "Error inesperado al enviar la comanda", ex);
                UITheme.mostrarMensaje(this,
                        "No se ha podido enviar el pedido. Por favor, avisa al personal del restaurante.",
                        "Error",
                        JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    /**
     * Vuelve a construir la pantalla con los colores del tema actual. Se llama al cambiar entre modo claro y oscuro.
     */
    public void refrescarTema() {
        initUI();
        cargarContenidoComanda();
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
