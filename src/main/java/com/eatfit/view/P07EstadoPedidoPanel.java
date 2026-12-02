package com.eatfit.view;

import com.eatfit.controller.KioscoController;
import com.eatfit.model.BolPersonalizado;
import com.eatfit.model.Comanda;
import com.eatfit.model.LineaBol;
import com.eatfit.model.PlatoFijo;

import javax.swing.*;
import java.awt.*;
import java.util.List;

/**
 * Pantalla de Seguimiento de Pedidos de la Mesa y Cuenta Acumulada (P07 / RN-10).
 * Muestra todas las comandas enviadas a cocina durante la sesión de la mesa con su estado real en BD
 * (PENDIENTE -> EN_PREPARACION -> SERVIDO), desglose de ítems, cuenta acumulada y acciones de mesa.
 */
public class P07EstadoPedidoPanel extends JPanel {

    private final MainFrame mainFrame;
    private final KioscoController kioscoController;

    private JPanel listaComandasPanel;
    private JPanel resumenCuentaPanel;
    private JLabel lblMesaCabecera;
    private JLabel lblTotalAcumuladoMesa;
    private JLabel lblCantidadRondas;

    /**
     * Crea la pantalla P07 (estado de los pedidos de la mesa).
     *
     * @param mainFrame        ventana principal, para navegar
     * @param kioscoController controlador del kiosco (comandas de la mesa)
     */
    public P07EstadoPedidoPanel(MainFrame mainFrame, KioscoController kioscoController) {
        this.mainFrame = mainFrame;
        this.kioscoController = kioscoController;
        setLayout(new BorderLayout());
        setOpaque(false);

        initUI();
        UITheme.addThemeChangeListener(this::refrescarTema);
    }

    /**
     * Construye la pantalla: a la izquierda la lista de comandas de la mesa; a la derecha el resumen de la cuenta y los botones "Pedir algo más" y "Finalizar comida".
     */
    private void initUI() {
        removeAll();
        setBorder(BorderFactory.createEmptyBorder(20, 32, 20, 32));

        JPanel split = new JPanel(new BorderLayout(24, 0));
        split.setOpaque(false);

        // ==========================================
        // 1. Panel Izquierdo: Lista de todas las comandas enviadas
        // ==========================================
        UITheme.RoundedPanel cardLeft = new UITheme.RoundedPanel(22, UITheme.getBgSurface());
        cardLeft.setLayout(new BorderLayout(0, 14));
        cardLeft.setBorder(BorderFactory.createEmptyBorder(24, 26, 24, 26));

        JPanel leftHeader = new JPanel(new BorderLayout(12, 0));
        leftHeader.setOpaque(false);

        JPanel titleBox = new JPanel();
        titleBox.setLayout(new BoxLayout(titleBox, BoxLayout.Y_AXIS));
        titleBox.setOpaque(false);

        JLabel lblTitIzq = new JLabel("Mis Pedidos en Cocina");
        lblTitIzq.setFont(UITheme.FONT_TITLE_LG);
        lblTitIzq.setForeground(UITheme.getTextPrimary());
        titleBox.add(lblTitIzq);

        JLabel lblSubIzq = new JLabel("Seguimiento en tiempo real de todas las rondas enviadas desde esta mesa.");
        lblSubIzq.setFont(UITheme.FONT_SMALL);
        lblSubIzq.setForeground(UITheme.getTextSecondary());
        titleBox.add(lblSubIzq);
        leftHeader.add(titleBox, BorderLayout.WEST);

        UITheme.RoundedButton btnActualizar = new UITheme.RoundedButton(
                "Actualizar estados",
                UITheme.createRefreshIcon(14, UITheme.getTextPrimary()),
                UITheme.RoundedButton.ButtonStyle.SECONDARY,
                14);
        btnActualizar.setPreferredSize(new Dimension(170, 38));
        btnActualizar.setFont(UITheme.FONT_SMALL_BOLD);
        btnActualizar.addActionListener(e -> iniciarPantallaEstado());
        leftHeader.add(btnActualizar, BorderLayout.EAST);

        cardLeft.add(leftHeader, BorderLayout.NORTH);

        listaComandasPanel = new JPanel();
        listaComandasPanel.setLayout(new BoxLayout(listaComandasPanel, BoxLayout.Y_AXIS));
        listaComandasPanel.setOpaque(false);

        JPanel wrapperLista = new JPanel(new BorderLayout());
        wrapperLista.setOpaque(false);
        wrapperLista.add(listaComandasPanel, BorderLayout.NORTH);

        JScrollPane scrollComandas = new JScrollPane(wrapperLista);
        scrollComandas.setOpaque(false);
        scrollComandas.getViewport().setOpaque(false);
        scrollComandas.setBorder(null);
        scrollComandas.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        scrollComandas.setVerticalScrollBarPolicy(ScrollPaneConstants.VERTICAL_SCROLLBAR_AS_NEEDED);
        scrollComandas.getVerticalScrollBar().setUnitIncrement(16);

        cardLeft.add(scrollComandas, BorderLayout.CENTER);
        split.add(cardLeft, BorderLayout.CENTER);

        // ==========================================
        // 2. Panel Derecho: Cuenta Acumulada de la Mesa
        // ==========================================
        UITheme.RoundedPanel cardRight = new UITheme.RoundedPanel(22, UITheme.getBgSurface());
        cardRight.setLayout(new BoxLayout(cardRight, BoxLayout.Y_AXIS));
        cardRight.setBorder(BorderFactory.createEmptyBorder(26, 26, 24, 26));
        cardRight.setPreferredSize(new Dimension(410, 0));

        JLabel lblTitDer = new JLabel("Cuenta Acumulada de la Mesa");
        lblTitDer.setFont(UITheme.FONT_TITLE_MD);
        lblTitDer.setForeground(UITheme.getTextPrimary());
        lblTitDer.setAlignmentX(Component.LEFT_ALIGNMENT);
        cardRight.add(lblTitDer);

        cardRight.add(Box.createVerticalStrut(14));

        lblMesaCabecera = crearFilaResumen(cardRight, "Mesa asignada", "Mesa 01");
        cardRight.add(Box.createVerticalStrut(8));
        lblCantidadRondas = crearFilaResumen(cardRight, "Comandas enviadas", "0");

        cardRight.add(Box.createVerticalStrut(14));

        // Desglose compacto de comandas enviadas
        resumenCuentaPanel = new JPanel();
        resumenCuentaPanel.setLayout(new BoxLayout(resumenCuentaPanel, BoxLayout.Y_AXIS));
        resumenCuentaPanel.setOpaque(false);

        JPanel wrapperResumen = new JPanel(new BorderLayout());
        wrapperResumen.setOpaque(false);
        wrapperResumen.add(resumenCuentaPanel, BorderLayout.NORTH);

        JScrollPane scrollResumen = new JScrollPane(wrapperResumen);
        scrollResumen.setOpaque(false);
        scrollResumen.getViewport().setOpaque(false);
        scrollResumen.setBorder(BorderFactory.createMatteBorder(1, 0, 1, 0, UITheme.getBorderSubtle()));
        scrollResumen.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        scrollResumen.setAlignmentX(Component.LEFT_ALIGNMENT);
        scrollResumen.setMaximumSize(new Dimension(360, 210));
        scrollResumen.setPreferredSize(new Dimension(360, 180));
        cardRight.add(scrollResumen);

        cardRight.add(Box.createVerticalStrut(16));

        // Total acumulado destacado
        UITheme.RoundedPanel totalBox = new UITheme.RoundedPanel(14, UITheme.getBgSageSoft());
        totalBox.setLayout(new BorderLayout(8, 0));
        totalBox.setBorder(BorderFactory.createEmptyBorder(14, 16, 14, 16));
        totalBox.setAlignmentX(Component.LEFT_ALIGNMENT);
        totalBox.setMaximumSize(new Dimension(360, 62));

        JLabel lblTotalTexto = new JLabel("<html><b>Total acumulado</b><br><span style='font-size:10px;'>A pagar en mostrador</span></html>");
        lblTotalTexto.setFont(UITheme.FONT_SMALL);
        lblTotalTexto.setForeground(UITheme.getTextPrimary());

        lblTotalAcumuladoMesa = new JLabel("0.00 €");
        lblTotalAcumuladoMesa.setFont(new Font("Segoe UI", Font.BOLD, 24));
        lblTotalAcumuladoMesa.setForeground(UITheme.getBrandPrimary());

        totalBox.add(lblTotalTexto, BorderLayout.WEST);
        totalBox.add(lblTotalAcumuladoMesa, BorderLayout.EAST);
        cardRight.add(totalBox);

        cardRight.add(Box.createVerticalGlue());

        // Botones de acción
        JPanel btnColumn = new JPanel();
        btnColumn.setLayout(new BoxLayout(btnColumn, BoxLayout.Y_AXIS));
        btnColumn.setOpaque(false);
        btnColumn.setMaximumSize(new Dimension(360, 108));
        btnColumn.setAlignmentX(Component.LEFT_ALIGNMENT);

        UITheme.RoundedButton btnPedirMas = new UITheme.RoundedButton("Pedir algo más (Volver al menú)", UITheme.RoundedButton.ButtonStyle.SECONDARY, 16);
        btnPedirMas.setPreferredSize(new Dimension(358, 46));
        btnPedirMas.setMaximumSize(new Dimension(360, 46));
        btnPedirMas.setAlignmentX(Component.CENTER_ALIGNMENT);
        btnPedirMas.addActionListener(e -> mainFrame.mostrarPantalla("P02"));
        btnColumn.add(btnPedirMas);

        btnColumn.add(Box.createVerticalStrut(10));

        UITheme.RoundedButton btnFinalizar = new UITheme.RoundedButton("Finalizar comida e ir a pagar en mostrador", UITheme.RoundedButton.ButtonStyle.PRIMARY, 16);
        btnFinalizar.setPreferredSize(new Dimension(358, 46));
        btnFinalizar.setMaximumSize(new Dimension(360, 46));
        btnFinalizar.setAlignmentX(Component.CENTER_ALIGNMENT);
        btnFinalizar.addActionListener(e -> confirmarFinalizarMesa());
        btnColumn.add(btnFinalizar);

        cardRight.add(btnColumn);
        split.add(cardRight, BorderLayout.EAST);

        add(split, BorderLayout.CENTER);
    }

    /**
     * Carga las comandas enviadas por la mesa (con su estado actual en cocina) y actualiza el número de mesa, las rondas y el total acumulado.
     */
    public void iniciarPantallaEstado() {
        List<Comanda> comandas = kioscoController.obtenerComandasMesaActualizadas();

        if (lblMesaCabecera != null) {
            lblMesaCabecera.setText("Mesa " + String.format("%02d", kioscoController.getNumeroMesa()));
        }
        if (lblCantidadRondas != null) {
            lblCantidadRondas.setText(String.valueOf(kioscoController.getCantidadComandasActivasMesa()));
        }
        if (lblTotalAcumuladoMesa != null) {
            lblTotalAcumuladoMesa.setText(String.format("%.2f €", kioscoController.getTotalAcumuladoMesa()));
        }

        if (listaComandasPanel != null) {
            listaComandasPanel.removeAll();
            if (comandas.isEmpty()) {
                listaComandasPanel.add(crearEstadoVacio());
            } else {
                for (int i = comandas.size() - 1; i >= 0; i--) {
                    listaComandasPanel.add(crearTarjetaComanda(comandas.get(i)));
                    if (i > 0) {
                        listaComandasPanel.add(Box.createVerticalStrut(12));
                    }
                }
            }
            listaComandasPanel.revalidate();
            listaComandasPanel.repaint();
        }

        if (resumenCuentaPanel != null) {
            resumenCuentaPanel.removeAll();
            if (comandas.isEmpty()) {
                JLabel lblVacio = new JLabel("Aún no has enviado comandas a cocina.");
                lblVacio.setFont(UITheme.FONT_SMALL);
                lblVacio.setForeground(UITheme.getTextMuted());
                lblVacio.setBorder(BorderFactory.createEmptyBorder(12, 0, 12, 0));
                resumenCuentaPanel.add(lblVacio);
            } else {
                for (Comanda c : comandas) {
                    JPanel fila = new JPanel(new BorderLayout(8, 0));
                    fila.setOpaque(false);
                    fila.setBorder(BorderFactory.createEmptyBorder(6, 2, 6, 2));

                    boolean cancelada = "CANCELADO".equalsIgnoreCase(c.getEstado());
                    JLabel lblId = new JLabel("Comanda #" + c.getIdComanda() + " (" + formatearEstadoCorto(c.getEstado()) + ")");
                    lblId.setFont(UITheme.FONT_SMALL);
                    lblId.setForeground(cancelada ? UITheme.getAlertErrFg() : UITheme.getTextSecondary());

                    JLabel lblImp = new JLabel(cancelada ? "0.00 €" : String.format("%.2f €", c.calcularPrecioTotalComanda()));
                    lblImp.setFont(UITheme.FONT_SMALL_BOLD);
                    lblImp.setForeground(cancelada ? UITheme.getTextMuted() : UITheme.getTextPrimary());

                    fila.add(lblId, BorderLayout.WEST);
                    fila.add(lblImp, BorderLayout.EAST);
                    resumenCuentaPanel.add(fila);
                }
            }
            resumenCuentaPanel.revalidate();
            resumenCuentaPanel.repaint();
        }
    }

    /**
     * Crea el mensaje que se ve cuando la mesa todavía no ha enviado ningún pedido.
     *
     * @return panel del estado vacío
     */
    private JPanel crearEstadoVacio() {
        UITheme.RoundedPanel empty = new UITheme.RoundedPanel(16, UITheme.getBgSurfaceAlt());
        empty.setLayout(new BoxLayout(empty, BoxLayout.Y_AXIS));
        empty.setBorder(BorderFactory.createEmptyBorder(28, 24, 28, 24));
        empty.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lblIcon = new JLabel(UITheme.crearIconoBolSaludable(48));
        lblIcon.setAlignmentX(Component.CENTER_ALIGNMENT);
        empty.add(lblIcon);

        empty.add(Box.createVerticalStrut(12));

        JLabel lblMsg = new JLabel("Todavía no hay pedidos enviados a cocina en esta mesa.");
        lblMsg.setFont(UITheme.FONT_BODY_BOLD);
        lblMsg.setForeground(UITheme.getTextPrimary());
        lblMsg.setAlignmentX(Component.CENTER_ALIGNMENT);
        empty.add(lblMsg);

        empty.add(Box.createVerticalStrut(6));

        JLabel lblHint = new JLabel("Añade platos o crea tu bol personalizado y confírmalo en 'Tu Pedido'.");
        lblHint.setFont(UITheme.FONT_SMALL);
        lblHint.setForeground(UITheme.getTextSecondary());
        lblHint.setAlignmentX(Component.CENTER_ALIGNMENT);
        empty.add(lblHint);

        return empty;
    }

    /**
     * Crea la tarjeta de una comanda: número, importe, productos y barra de pasos (pendiente, en preparación, servido).
     * Si sigue pendiente, muestra el botón para cancelarla.
     *
     * @param c comanda a mostrar
     * @return tarjeta de la comanda
     */
    private JPanel crearTarjetaComanda(Comanda c) {
        UITheme.RoundedPanel card = new UITheme.RoundedPanel(16, UITheme.getBgSurfaceAlt());
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBorder(BorderFactory.createEmptyBorder(16, 18, 16, 18));
        card.setAlignmentX(Component.LEFT_ALIGNMENT);

        // Cabecera: Comanda #ID a la izq, Importe + Botón Cancelar a la der
        JPanel topRow = new JPanel(new BorderLayout(8, 0));
        topRow.setOpaque(false);
        topRow.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lblId = new JLabel("Comanda #" + c.getIdComanda() + "  ·  Mesa " + String.format("%02d", c.getNumeroMesa()));
        lblId.setFont(UITheme.FONT_TITLE_MD);
        lblId.setForeground(UITheme.getTextPrimary());

        JPanel rightTop = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        rightTop.setOpaque(false);

        boolean esPendiente = "PENDIENTE".equalsIgnoreCase(c.getEstado());
        boolean esCancelado = "CANCELADO".equalsIgnoreCase(c.getEstado());

        JLabel lblImp = new JLabel(esCancelado ? "0.00 €" : String.format("%.2f €", c.calcularPrecioTotalComanda()));
        lblImp.setFont(new Font("Segoe UI", Font.BOLD, 18));
        lblImp.setForeground(esCancelado ? UITheme.getTextMuted() : UITheme.getBrandPrimary());
        rightTop.add(lblImp);

        if (esPendiente) {
            UITheme.RoundedButton btnCancelar = new UITheme.RoundedButton(
                    "Cancelar pedido",
                    UITheme.RoundedButton.ButtonStyle.DANGER,
                    12);
            btnCancelar.setPreferredSize(new Dimension(132, 32));
            btnCancelar.setFont(UITheme.FONT_SMALL_BOLD);
            btnCancelar.addActionListener(e -> confirmarCancelacionComanda(c));
            rightTop.add(btnCancelar);
        }

        topRow.add(lblId, BorderLayout.WEST);
        topRow.add(rightTop, BorderLayout.EAST);
        card.add(topRow);

        card.add(Box.createVerticalStrut(8));

        // Listado de platos/boles incluidos
        StringBuilder itemsHtml = new StringBuilder("<html>");
        if (c.getPlatosFijos() != null) {
            for (PlatoFijo p : c.getPlatosFijos()) {
                itemsHtml.append("• ").append(p.getNombre()).append("<br>");
            }
        }
        if (c.getBoles() != null) {
            int idx = 1;
            for (BolPersonalizado b : c.getBoles()) {
                int numIng = (b.getLineasIngredientes() != null) ? b.getLineasIngredientes().size() : 0;
                int pesoTotal = 0;
                if (b.getLineasIngredientes() != null) {
                    for (LineaBol lb : b.getLineasIngredientes()) {
                        pesoTotal += lb.getCantidadGramos();
                    }
                }
                itemsHtml.append("• Bol Personalizado #").append(idx++)
                        .append(" (").append(numIng).append(" ingr., ")
                        .append(pesoTotal).append("g)<br>");
            }
        }
        itemsHtml.append("</html>");

        JLabel lblItems = new JLabel(itemsHtml.toString());
        lblItems.setFont(UITheme.FONT_SMALL);
        lblItems.setForeground(UITheme.getTextSecondary());
        lblItems.setAlignmentX(Component.LEFT_ALIGNMENT);
        card.add(lblItems);

        card.add(Box.createVerticalStrut(12));

        // Stepper visual de 3 pasos sincronizado con el estado real en BD (o badge Cancelado)
        if (esCancelado) {
            UITheme.RoundedPanel badgeCancelado = new UITheme.RoundedPanel(10, UITheme.getAlertErrBg());
            badgeCancelado.setLayout(new FlowLayout(FlowLayout.CENTER, 8, 8));
            badgeCancelado.setAlignmentX(Component.LEFT_ALIGNMENT);
            badgeCancelado.setMaximumSize(new Dimension(720, 38));
            JLabel lblCanc = new JLabel("CANCELADO · Stock restaurado e importe excluido de la cuenta");
            lblCanc.setFont(UITheme.FONT_SMALL_BOLD);
            lblCanc.setForeground(UITheme.getAlertErrFg());
            badgeCancelado.add(lblCanc);
            card.add(badgeCancelado);
        } else {
            JPanel stepper = crearStepperVisual(c.getEstado());
            stepper.setAlignmentX(Component.LEFT_ALIGNMENT);
            card.add(stepper);
        }

        return card;
    }

    /**
     * Pide confirmación y cancela la comanda si cocina aún no la ha empezado. El stock se devuelve.
     *
     * @param c comanda a cancelar
     */
    private void confirmarCancelacionComanda(Comanda c) {
        boolean confirmado = UITheme.mostrarConfirmacion(this,
                "¿Seguro que deseas cancelar la Comanda #" + c.getIdComanda() + "? Esta acción no se puede deshacer.",
                "Confirmar Cancelación",
                true);

        if (confirmado) {
            boolean ok = kioscoController.cancelarComandaSiPendiente(c.getIdComanda());
            if (ok) {
                UITheme.mostrarMensaje(this,
                        "La Comanda #" + c.getIdComanda() + " ha sido cancelada y sus ingredientes se han devuelto al inventario.",
                        "Pedido Cancelado",
                        JOptionPane.INFORMATION_MESSAGE);
            } else {
                UITheme.mostrarMensaje(this,
                        "No se pudo cancelar la Comanda #" + c.getIdComanda() + " porque cocina ya ha comenzado a prepararla.",
                        "No se puede cancelar",
                        JOptionPane.WARNING_MESSAGE);
            }
            iniciarPantallaEstado();
            mainFrame.actualizarBarraSuperior();
        }
    }

    /**
     * Crea la barra de tres pasos (Pendiente → En preparación → Servido) marcando el paso actual.
     *
     * @param estado estado de la comanda
     * @return panel con los tres pasos
     */
    private JPanel crearStepperVisual(String estado) {
        JPanel p = new JPanel(new GridLayout(1, 3, 8, 0));
        p.setOpaque(false);
        p.setMaximumSize(new Dimension(720, 40));

        String est = (estado != null) ? estado.toUpperCase() : "PENDIENTE";
        boolean paso1 = true;
        boolean paso2 = "EN_PREPARACION".equals(est) || "SERVIDO".equals(est);
        boolean paso3 = "SERVIDO".equals(est);

        p.add(crearPasoStepper("1. Pendiente", paso1, "PENDIENTE".equals(est)));
        p.add(crearPasoStepper("2. En preparación", paso2, "EN_PREPARACION".equals(est)));
        p.add(crearPasoStepper("3. Servido", paso3, "SERVIDO".equals(est)));
        return p;
    }

    /**
     * Crea un paso de la barra de estado.
     *
     * @param texto             texto del paso
     * @param completadoOActivo si el paso ya se alcanzó
     * @param esActual          si es el paso actual (se resalta más)
     * @return panel del paso
     */
    private JPanel crearPasoStepper(String texto, boolean completadoOActivo, boolean esActual) {
        Color bg = esActual
                ? UITheme.getBrandPrimary()
                : (completadoOActivo ? UITheme.getBgSageSoft() : UITheme.getBgSurface());
        Color fg = esActual
                ? Color.WHITE
                : (completadoOActivo ? UITheme.getBrandPrimary() : UITheme.getTextMuted());

        UITheme.RoundedPanel p = new UITheme.RoundedPanel(10, bg);
        p.setLayout(new FlowLayout(FlowLayout.CENTER, 6, 7));
        JLabel l = new JLabel(texto);
        l.setFont(UITheme.FONT_SMALL_BOLD);
        l.setForeground(fg);
        p.add(l);
        return p;
    }

    /**
     * Traduce el estado de la base de datos a texto para el cliente (EN_PREPARACION → "En preparación").
     *
     * @param estado estado en la base de datos
     * @return texto legible
     */
    private String formatearEstadoCorto(String estado) {
        if (estado == null) return "Pendiente";
        return switch (estado.toUpperCase()) {
            case "EN_PREPARACION" -> "En preparación";
            case "SERVIDO" -> "Servido";
            case "CANCELADO" -> "Cancelado";
            default -> "Pendiente";
        };
    }

    /**
     * Añade al resumen de la cuenta una fila "etiqueta ... valor".
     *
     * @param parent panel donde se añade
     * @param label  texto de la izquierda
     * @param val    valor inicial
     * @return etiqueta del valor, para actualizarla después
     */
    private JLabel crearFilaResumen(JPanel parent, String label, String val) {
        JPanel row = new JPanel(new BorderLayout());
        row.setOpaque(false);
        row.setMaximumSize(new Dimension(360, 22));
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

    /**
     * Cierra la sesión de la mesa (RN-10): avisa si hay comandas sin servir, pide confirmación, reinicia la sesión de la mesa
     * (sus comandas se archivan) y vuelve a la bienvenida (P01).
     */
    private void confirmarFinalizarMesa() {
        List<Comanda> comandas = kioscoController.obtenerComandasMesaActualizadas();
        double totalAcumulado = kioscoController.getTotalAcumuladoMesa();

        StringBuilder sinServirDetalle = new StringBuilder();
        int countSinServir = 0;
        for (Comanda c : comandas) {
            String est = (c.getEstado() != null) ? c.getEstado().toUpperCase() : "PENDIENTE";
            if (!"SERVIDO".equals(est) && !"CANCELADO".equals(est)) {
                countSinServir++;
                sinServirDetalle.append("• Comanda #").append(c.getIdComanda())
                        .append(" (").append(formatearEstadoCorto(est)).append(")\n");
            }
        }

        String mensaje;
        String titulo;
        boolean esAdvertencia;

        if (countSinServir > 0) {
            titulo = "Atención: Pedidos sin servir";
            esAdvertencia = true;
            mensaje = "¡Atención! Todavía tienes " + countSinServir
                    + (countSinServir == 1 ? " pedido sin servir en cocina:\n" : " pedidos sin servir en cocina:\n")
                    + sinServirDetalle
                    + "\nSi finalizas ahora, se cerrará la sesión de la Mesa " + kioscoController.getNumeroMesa()
                    + " (Total acumulado: " + String.format("%.2f €", totalAcumulado) + ").\n"
                    + "¿Estás seguro de que deseas finalizar e ir a pagar en mostrador?";
        } else {
            titulo = "Finalizar Servicio de Mesa";
            esAdvertencia = false;
            mensaje = "Se cerrará la sesión de la Mesa " + kioscoController.getNumeroMesa() + ".\n"
                    + "Importe total a pagar en mostrador: " + String.format("%.2f €", totalAcumulado) + ".\n"
                    + "¿Deseas finalizar el servicio de la mesa?";
        }

        if (UITheme.mostrarConfirmacion(this, mensaje, titulo, esAdvertencia)) {
            kioscoController.reiniciarSesionMesa();
            mainFrame.actualizarBarraSuperior();
            mainFrame.mostrarPantalla("P01");
        }
    }

    /**
     * Vuelve a construir la pantalla con los colores del tema actual. Se llama al cambiar entre modo claro y oscuro.
     */
    public void refrescarTema() {
        initUI();
        iniciarPantallaEstado();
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
