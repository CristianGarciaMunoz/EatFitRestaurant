package com.eatfit.view;

import com.eatfit.controller.KioscoController;
import com.eatfit.model.Alergeno;
import com.eatfit.model.PlatoFijo;

import javax.swing.*;
import java.awt.*;
import java.util.List;
import java.util.Set;

/**
 * Pantalla de la Carta de Platos Fijos (P03 / CU-01, RF-08, RN-03, RN-05).
 * Presenta el catálogo en tarjetas compactas (170-190px) con scroll exclusivamente vertical.
 */
public class P03CartaFijaPanel extends JPanel {

    private final MainFrame mainFrame;
    private final KioscoController kioscoController;

    private JPanel gridContainer;
    private String filtroActual = "Todos";

    public P03CartaFijaPanel(MainFrame mainFrame, KioscoController kioscoController) {
        this.mainFrame = mainFrame;
        this.kioscoController = kioscoController;
        setLayout(new BorderLayout());
        setOpaque(false);

        initUI();
        UITheme.addThemeChangeListener(this::refrescarTema);
    }

    private void initUI() {
        removeAll();
        setBorder(BorderFactory.createEmptyBorder(16, 32, 16, 32));

        // 1. Cabecera con título, filtros y botón volver
        JPanel headerPanel = new JPanel(new BorderLayout(16, 0));
        headerPanel.setOpaque(false);

        JPanel leftHeader = new JPanel();
        leftHeader.setLayout(new BoxLayout(leftHeader, BoxLayout.Y_AXIS));
        leftHeader.setOpaque(false);

        JLabel lblTit = new JLabel("Carta de Platos Fijos");
        lblTit.setFont(UITheme.FONT_TITLE_LG);
        lblTit.setForeground(UITheme.getTextPrimary());
        leftHeader.add(lblTit);

        JLabel lblSub = new JLabel("Recetas preparadas de la casa con desglose exacto de calorías, macronutrientes y alérgenos.");
        lblSub.setFont(UITheme.FONT_SMALL);
        lblSub.setForeground(UITheme.getTextSecondary());
        leftHeader.add(lblSub);
        headerPanel.add(leftHeader, BorderLayout.WEST);

        // Filtros y botón volver
        JPanel rightHeader = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 4));
        rightHeader.setOpaque(false);

        String[] filtros = {"Todos", "Altos en Proteína", "Bajos en Grasa"};
        for (String f : filtros) {
            UITheme.RoundedButton btnF = new UITheme.RoundedButton(f,
                    f.equals(filtroActual) ? UITheme.RoundedButton.ButtonStyle.ACCENT_LIME : UITheme.RoundedButton.ButtonStyle.SECONDARY, 16);
            btnF.setPreferredSize(new Dimension(130, 36));
            btnF.addActionListener(e -> {
                filtroActual = f;
                cargarTarjetasPlatos();
            });
            rightHeader.add(btnF);
        }

        UITheme.RoundedButton btnVolver = new UITheme.RoundedButton("← Volver", UITheme.RoundedButton.ButtonStyle.SECONDARY, 16);
        btnVolver.setPreferredSize(new Dimension(100, 36));
        btnVolver.addActionListener(e -> mainFrame.mostrarPantalla("P02"));
        rightHeader.add(btnVolver);

        headerPanel.add(rightHeader, BorderLayout.EAST);
        add(headerPanel, BorderLayout.NORTH);

        // 2. Contenedor de Tarjetas Compactas con Scroll Exclusivamente Vertical
        gridContainer = new JPanel(new GridLayout(0, 2, 16, 16));
        gridContainer.setOpaque(false);

        JScrollPane scroll = new JScrollPane(gridContainer);
        scroll.setOpaque(false);
        scroll.getViewport().setOpaque(false);
        scroll.setBorder(null);
        scroll.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        scroll.setVerticalScrollBarPolicy(ScrollPaneConstants.VERTICAL_SCROLLBAR_AS_NEEDED);
        scroll.getVerticalScrollBar().setUnitIncrement(16);

        add(scroll, BorderLayout.CENTER);
        cargarTarjetasPlatos();
    }

    public void cargarTarjetasPlatos() {
        if (gridContainer == null) return;
        gridContainer.removeAll();

        List<PlatoFijo> platos = kioscoController.obtenerCartaPlatosFijos();

        for (PlatoFijo plato : platos) {
            if ("Altos en Proteína".equals(filtroActual) && plato.getProteinasTotales() < 30) {
                continue;
            }
            if ("Bajos en Grasa".equals(filtroActual) && plato.getGrasasTotales() > 10) {
                continue;
            }
            gridContainer.add(crearTarjetaPlatoCompacta(plato));
        }

        gridContainer.revalidate();
        gridContainer.repaint();
    }

    /**
     * Construye una tarjeta compacta (altura ~170-185px) según especificación:
     * - Avatar a la izquierda
     * - Nombre + precio arriba a la derecha
     * - Descripción en 2 líneas al centro
     * - Pills de kcal/macros y alérgenos abajo a la izquierda
     * - Botón "Añadir +" abajo a la derecha
     */
    private JPanel crearTarjetaPlatoCompacta(PlatoFijo plato) {
        boolean disponible = plato.isDisponible();
        Color bg = disponible ? UITheme.getBgSurface() : UITheme.getBgSurfaceAlt();

        UITheme.RoundedPanel card = new UITheme.RoundedPanel(16, bg);
        card.setLayout(new BorderLayout(14, 0));
        card.setBorder(BorderFactory.createEmptyBorder(14, 16, 14, 16));
        card.setPreferredSize(new Dimension(580, 180));
        card.setMaximumSize(new Dimension(640, 185));

        // 1. Avatar a la izquierda
        String initials = obtenerIniciales(plato.getNombre());
        JPanel avatarPanel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                Color avatarBg = disponible ? UITheme.getBgSageSoft() : UITheme.getBorderSubtle();
                Color avatarFg = disponible ? UITheme.getBrandPrimary() : UITheme.getTextMuted();
                UITheme.drawInitialsAvatar(g2, initials, 0, 0, 52, avatarBg, avatarFg);
                g2.dispose();
            }
        };
        avatarPanel.setPreferredSize(new Dimension(52, 52));
        avatarPanel.setOpaque(false);

        JPanel westBox = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 4));
        westBox.setOpaque(false);
        westBox.add(avatarPanel);
        card.add(westBox, BorderLayout.WEST);

        // 2. Contenido central y derecho
        JPanel contentPanel = new JPanel(new BorderLayout(0, 8));
        contentPanel.setOpaque(false);

        // Arriba: Nombre y Precio
        JPanel topRow = new JPanel(new BorderLayout(8, 0));
        topRow.setOpaque(false);

        JLabel lblNombre = new JLabel(plato.getNombre());
        lblNombre.setFont(UITheme.FONT_TITLE_MD);
        lblNombre.setForeground(disponible ? UITheme.getTextPrimary() : UITheme.getTextMuted());

        JLabel lblPrecio = new JLabel(String.format("%.2f €", plato.getPrecioBase()));
        lblPrecio.setFont(new Font("Segoe UI", Font.BOLD, 18));
        lblPrecio.setForeground(disponible ? UITheme.getBrandPrimary() : UITheme.getTextMuted());

        topRow.add(lblNombre, BorderLayout.WEST);
        topRow.add(lblPrecio, BorderLayout.EAST);
        contentPanel.add(topRow, BorderLayout.NORTH);

        // Centro: Descripción concisa (máximo 2 líneas)
        JLabel lblDesc = new JLabel("<html><div style='width: 440px;'>" + plato.getDescripcion() + "</div></html>");
        lblDesc.setFont(UITheme.FONT_MICRO);
        lblDesc.setForeground(UITheme.getTextSecondary());
        contentPanel.add(lblDesc, BorderLayout.CENTER);

        // Abajo: Fila dividida (Pills de macros y alérgenos a la izq, Botón Añadir a la der)
        JPanel bottomRow = new JPanel(new BorderLayout(8, 0));
        bottomRow.setOpaque(false);

        JPanel pillsBox = new JPanel(new FlowLayout(FlowLayout.LEFT, 4, 0));
        pillsBox.setOpaque(false);

        pillsBox.add(crearBadgeMacro(String.format("%.0f kcal", plato.getCaloriasTotales()), UITheme.getBgCanvas(), UITheme.getTextPrimary()));
        pillsBox.add(crearBadgeMacro(String.format("P: %.0fg", plato.getProteinasTotales()), UITheme.getBgSageSoft(), UITheme.getMacroProtein()));
        pillsBox.add(crearBadgeMacro(String.format("C: %.0fg", plato.getCarbohidratosTotales()), UITheme.getBgSurfaceAlt(), UITheme.getMacroCarbs()));
        pillsBox.add(crearBadgeMacro(String.format("G: %.0fg", plato.getGrasasTotales()), UITheme.getBgSurfaceAlt(), UITheme.getMacroFats()));

        Set<Alergeno> alers = plato.getAlergenosAcumulados();
        for (Alergeno a : alers) {
            pillsBox.add(crearBadgeMacro(a.getNombre(), UITheme.getAlertWarnBg(), UITheme.getAlertWarnFg()));
        }
        bottomRow.add(pillsBox, BorderLayout.CENTER);

        // Botón o estado a la derecha
        if (disponible) {
            UITheme.RoundedButton btnAdd = new UITheme.RoundedButton("Añadir +", UITheme.RoundedButton.ButtonStyle.PRIMARY, 14);
            btnAdd.setPreferredSize(new Dimension(92, 34));
            btnAdd.setFont(UITheme.FONT_SMALL_BOLD);
            btnAdd.addActionListener(e -> {
                try {
                    kioscoController.agregarPlatoFijoAComanda(plato);
                    mainFrame.actualizarBarraSuperior();
                    JOptionPane.showMessageDialog(this,
                            "¡" + plato.getNombre() + " añadido a tu comanda!",
                            "Plato Añadido",
                            JOptionPane.INFORMATION_MESSAGE);
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(this, ex.getMessage(), "Aviso", JOptionPane.WARNING_MESSAGE);
                }
            });
            bottomRow.add(btnAdd, BorderLayout.EAST);
        } else {
            JLabel lblAgotado = new JLabel("Agotado · RN-03");
            lblAgotado.setFont(UITheme.FONT_MICRO);
            lblAgotado.setForeground(UITheme.getAlertErrFg());
            bottomRow.add(lblAgotado, BorderLayout.EAST);
        }

        contentPanel.add(bottomRow, BorderLayout.SOUTH);
        card.add(contentPanel, BorderLayout.CENTER);

        return card;
    }

    private JPanel crearBadgeMacro(String texto, Color bg, Color fg) {
        UITheme.RoundedPanel p = new UITheme.RoundedPanel(8, bg, UITheme.getBorderSubtle(), true);
        p.setLayout(new FlowLayout(FlowLayout.CENTER, 5, 2));
        JLabel l = new JLabel(texto);
        l.setFont(UITheme.FONT_MICRO);
        l.setForeground(fg);
        p.add(l);
        return p;
    }

    private String obtenerIniciales(String nombre) {
        if (nombre == null || nombre.isEmpty()) return "EF";
        String[] partes = nombre.split("\\s+");
        if (partes.length >= 2) {
            return (partes[0].substring(0, 1) + partes[1].substring(0, 1)).toUpperCase();
        }
        return nombre.substring(0, Math.min(2, nombre.length())).toUpperCase();
    }

    public void refrescarTema() {
        cargarTarjetasPlatos();
        repaint();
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
