package com.eatfit.view;

import com.eatfit.controller.AdminController;
import com.eatfit.model.Comanda;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * Pestaña de Resumen del Día / Caja y Registro Diario (P11).
 * Muestra las métricas agregadas de facturación y comandas de la fecha actual (CURDATE()),
 * incluyendo mesas activas y cerradas, junto al listado detallado de comandas de hoy.
 */
public class P11ResumenDiarioPanel extends JPanel {

    private final AdminController adminController;

    private JLabel lblKpiFacturacion;
    private JLabel lblKpiComandas;
    private JLabel lblKpiTicketMedio;
    private JLabel lblKpiMasPedido;
    private JLabel lblFecha;

    private JTable tablaHoy;
    private DefaultTableModel modeloHoy;

    /**
     * Crea la pestaña de resumen diario del panel de administración (facturación y comandas de hoy).
     *
     * @param adminController controlador de administración (datos del día)
     */
    public P11ResumenDiarioPanel(AdminController adminController) {
        this.adminController = adminController;
        setLayout(new BorderLayout(0, 16));
        setOpaque(false);
        setBorder(BorderFactory.createEmptyBorder(20, 24, 20, 24));

        initUI();
        UITheme.addThemeChangeListener(this::refrescarTema);
    }

    /**
     * Construye la pestaña: cabecera con fecha y botón actualizar, cuatro tarjetas de resumen y la tabla de comandas de hoy.
     */
    private void initUI() {
        removeAll();

        // 1. Cabecera con título, fecha actual y botón Actualizar
        JPanel header = new JPanel(new BorderLayout(12, 0));
        header.setOpaque(false);

        JPanel titleBox = new JPanel();
        titleBox.setLayout(new BoxLayout(titleBox, BoxLayout.Y_AXIS));
        titleBox.setOpaque(false);

        JLabel lblTit = new JLabel("Registro y Facturación del Día");
        lblTit.setFont(UITheme.FONT_TITLE_LG);
        lblTit.setForeground(UITheme.getTextPrimary());
        titleBox.add(lblTit);

        String fechaStr = new SimpleDateFormat("dd/MM/yyyy").format(new Date());
        lblFecha = new JLabel("Fecha operativa: " + fechaStr + " (incluye mesas activas y cerradas)");
        lblFecha.setFont(UITheme.FONT_SMALL);
        lblFecha.setForeground(UITheme.getTextSecondary());
        titleBox.add(lblFecha);
        header.add(titleBox, BorderLayout.WEST);

        UITheme.RoundedButton btnRefresh = new UITheme.RoundedButton(
                "Actualizar",
                UITheme.createRefreshIcon(14, UITheme.getTextPrimary()),
                UITheme.RoundedButton.ButtonStyle.SECONDARY,
                14);
        btnRefresh.setPreferredSize(new Dimension(130, 36));
        btnRefresh.addActionListener(e -> refrescarDatos());
        header.add(btnRefresh, BorderLayout.EAST);

        // 2. Fila superior de 4 tarjetas KPI
        JPanel northWrapper = new JPanel(new BorderLayout(0, 16));
        northWrapper.setOpaque(false);
        northWrapper.add(header, BorderLayout.NORTH);

        JPanel kpiGrid = new JPanel(new GridLayout(1, 4, 14, 0));
        kpiGrid.setOpaque(false);
        kpiGrid.setPreferredSize(new Dimension(960, 88));

        lblKpiFacturacion = new JLabel("0.00 €");
        lblKpiComandas = new JLabel("0");
        lblKpiTicketMedio = new JLabel("0.00 €");
        lblKpiMasPedido = new JLabel("Sin ventas hoy");

        kpiGrid.add(crearKpiCard("FACTURACIÓN HOY (€)", lblKpiFacturacion, UITheme.getAlertOkFg()));
        kpiGrid.add(crearKpiCard("COMANDAS TOTALES", lblKpiComandas, UITheme.getTextPrimary()));
        kpiGrid.add(crearKpiCard("TICKET MEDIO (€)", lblKpiTicketMedio, UITheme.getBrandPrimary()));
        kpiGrid.add(crearKpiCard("MÁS PEDIDO HOY", lblKpiMasPedido, UITheme.getMacroCarbs(), 16));

        northWrapper.add(kpiGrid, BorderLayout.CENTER);
        add(northWrapper, BorderLayout.NORTH);

        // 3. Tabla inferior con todas las comandas de hoy
        String[] columnas = {"ID", "Hora", "Mesa", "Estado", "Total (€)"};
        modeloHoy = new DefaultTableModel(columnas, 0) {
            /**
             * Impide editar las celdas directamente en la tabla: los cambios se hacen con los botones y formularios.
             *
             * @param r fila
             * @param c columna
             * @return siempre {@code false}
             */
            @Override
            public boolean isCellEditable(int r, int c) {
                return false;
            }
        };
        tablaHoy = new JTable(modeloHoy);
        P09AdminWorkspacePanel.configurarEstiloTabla(tablaHoy);

        JScrollPane scroll = new JScrollPane(tablaHoy);
        scroll.setOpaque(true);
        scroll.setBackground(UITheme.getBgSurface());
        scroll.getViewport().setOpaque(true);
        scroll.getViewport().setBackground(UITheme.getBgSurface());
        scroll.setBorder(BorderFactory.createLineBorder(UITheme.getBorderSubtle(), 1, true));

        add(scroll, BorderLayout.CENTER);
        revalidate();
        repaint();
    }

    /**
     * Crea una tarjeta de resumen con el tamaño de número por defecto (22 px).
     *
     * @param titulo   texto de la tarjeta
     * @param lblValor etiqueta del valor
     * @param fgValor  color del número
     * @return tarjeta
     */
    private JPanel crearKpiCard(String titulo, JLabel lblValor, Color fgValor) {
        return crearKpiCard(titulo, lblValor, fgValor, 22);
    }

    /**
     * Crea una tarjeta de resumen con un título y un número grande.
     *
     * @param titulo   texto de la tarjeta
     * @param lblValor etiqueta del valor
     * @param fgValor  color del número
     * @param fontSize tamaño del número
     * @return tarjeta
     */
    private JPanel crearKpiCard(String titulo, JLabel lblValor, Color fgValor, int fontSize) {
        UITheme.RoundedPanel card = new UITheme.RoundedPanel(16, UITheme.getBgSurface());
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBorder(BorderFactory.createEmptyBorder(12, 16, 12, 16));

        JLabel t = new JLabel(titulo);
        t.setFont(UITheme.FONT_MICRO);
        t.setForeground(UITheme.getTextSecondary());
        card.add(t);

        card.add(Box.createVerticalStrut(6));

        lblValor.setFont(new Font("Segoe UI", Font.BOLD, fontSize));
        lblValor.setForeground(fgValor);
        card.add(lblValor);

        return card;
    }

    /**
     * Carga los datos de hoy: facturación, número de comandas, ticket medio, plato más vendido y la tabla de comandas.
     * Solo funciona con la sesión de admin iniciada.
     */
    public void refrescarDatos() {
        if (!adminController.isSesionAdminActiva()) {
            return;
        }
        if (lblFecha != null) {
            String fechaStr = new SimpleDateFormat("dd/MM/yyyy").format(new Date());
            lblFecha.setText("Fecha operativa: " + fechaStr + " (incluye mesas activas y cerradas)");
        }

        Map<String, Object> resumen = adminController.obtenerResumenDiario();
        if (resumen != null) {
            double facturacion = ((Number) resumen.getOrDefault("facturacionTotal", 0.0)).doubleValue();
            int totalComandas = ((Number) resumen.getOrDefault("totalComandas", 0)).intValue();
            double ticketMedio = ((Number) resumen.getOrDefault("ticketMedio", 0.0)).doubleValue();
            String masPedido = String.valueOf(resumen.getOrDefault("productoMasVendido", "Sin ventas hoy"));

            if (lblKpiFacturacion != null) lblKpiFacturacion.setText(String.format("%.2f €", facturacion));
            if (lblKpiComandas != null) lblKpiComandas.setText(String.valueOf(totalComandas));
            if (lblKpiTicketMedio != null) lblKpiTicketMedio.setText(String.format("%.2f €", ticketMedio));
            if (lblKpiMasPedido != null) {
                lblKpiMasPedido.setText(masPedido);
                lblKpiMasPedido.setToolTipText(masPedido);
            }
        }

        if (modeloHoy != null) {
            modeloHoy.setRowCount(0);
            List<Comanda> comandasHoy = adminController.listarComandasDeHoy();
            SimpleDateFormat fmtHora = new SimpleDateFormat("HH:mm:ss");

            for (Comanda c : comandasHoy) {
                String hora = (c.getFechaHora() != null) ? fmtHora.format(c.getFechaHora()) : "--:--:--";
                modeloHoy.addRow(new Object[]{
                        "#" + c.getIdComanda(),
                        hora,
                        "Mesa " + String.format("%02d", c.getNumeroMesa()),
                        c.getEstado(),
                        String.format("%.2f €", c.calcularPrecioTotalComanda())
                });
            }
        }
    }

    /**
     * Vuelve a construir la pantalla con los colores del tema actual. Se llama al cambiar entre modo claro y oscuro.
     */
    public void refrescarTema() {
        initUI();
        refrescarDatos();
    }
}
