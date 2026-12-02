package com.eatfit.view;

import com.eatfit.controller.KioscoController;
import com.eatfit.model.Alergeno;
import com.eatfit.model.PlatoFijo;

import javax.swing.*;
import java.awt.*;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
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
    private final Map<String, UITheme.RoundedButton> botonesFiltro = new LinkedHashMap<>();

    /**
     * Crea la pantalla P03 (carta de platos fijos).
     *
     * @param mainFrame        ventana principal, para navegar
     * @param kioscoController controlador del kiosco (carta y comanda)
     */
    public P03CartaFijaPanel(MainFrame mainFrame, KioscoController kioscoController) {
        this.mainFrame = mainFrame;
        this.kioscoController = kioscoController;
        setLayout(new BorderLayout());
        setOpaque(false);

        initUI();
        UITheme.addThemeChangeListener(this::refrescarTema);
    }

    /**
     * Construye la pantalla: cabecera con título, filtros (Todos, Altos en Proteína, Bajos en Grasa) y botón volver, y debajo la rejilla de tarjetas de platos.
     */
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

        botonesFiltro.clear();
        String[] filtros = {"Todos", "Altos en Proteína", "Bajos en Grasa"};
        for (String f : filtros) {
            UITheme.RoundedButton btnF = new UITheme.RoundedButton(f,
                    f.equals(filtroActual) ? UITheme.RoundedButton.ButtonStyle.TAB_ACTIVE : UITheme.RoundedButton.ButtonStyle.SECONDARY, 16);
            btnF.setPreferredSize(new Dimension(138, 36));
            btnF.addActionListener(e -> {
                filtroActual = f;
                actualizarEstilosFiltros();
                cargarTarjetasPlatos();
            });
            botonesFiltro.put(f, btnF);
            rightHeader.add(btnF);
        }

        UITheme.RoundedButton btnVolver = new UITheme.RoundedButton("← Volver", UITheme.RoundedButton.ButtonStyle.SECONDARY, 16);
        btnVolver.setPreferredSize(new Dimension(100, 36));
        btnVolver.addActionListener(e -> mainFrame.mostrarPantalla("P02"));
        rightHeader.add(btnVolver);

        headerPanel.add(rightHeader, BorderLayout.EAST);
        add(headerPanel, BorderLayout.NORTH);

        // 2. Contenedor de Tarjetas Compactas en 3 columnas con Scroll Exclusivamente Vertical
        gridContainer = new JPanel(new GridLayout(0, 3, 14, 14));
        gridContainer.setOpaque(false);

        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.setOpaque(false);
        wrapper.add(gridContainer, BorderLayout.NORTH);

        JScrollPane scroll = new JScrollPane(wrapper);
        scroll.setOpaque(false);
        scroll.getViewport().setOpaque(false);
        scroll.setBorder(null);
        scroll.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        scroll.setVerticalScrollBarPolicy(ScrollPaneConstants.VERTICAL_SCROLLBAR_AS_NEEDED);
        scroll.getVerticalScrollBar().setUnitIncrement(16);

        add(scroll, BorderLayout.CENTER);
        actualizarEstilosFiltros();
        cargarTarjetasPlatos();
    }

    /** Resalta el botón del filtro seleccionado y deja los demás normales. */
    private void actualizarEstilosFiltros() {
        for (Map.Entry<String, UITheme.RoundedButton> entry : botonesFiltro.entrySet()) {
            boolean activo = entry.getKey().equals(filtroActual);
            entry.getValue().setStyle(activo
                    ? UITheme.RoundedButton.ButtonStyle.TAB_ACTIVE
                    : UITheme.RoundedButton.ButtonStyle.SECONDARY);
        }
    }

    /**
     * Rellena la rejilla con una tarjeta por plato aplicando el filtro actual.
     * Si el plato no se puede pedir ({@link com.eatfit.model.PlatoFijo#isDisponibleParaPedir()}: apagado por el admin
     * o sin stock de algún ingrediente), la tarjeta sale en gris con "Agotado temporalmente" y sin botón "Añadir".
     */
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
     * Construye una tarjeta compacta (3 columnas, altura ~210px) según especificación:
     * - Icono vectorial de bol saludable en cabecera junto al título y precio en €
     * - Descripción breve (2 líneas)
     * - Badges de kcal/macros y etiquetas de alérgenos
     * - Botón "Añadir +"
     */
    private JPanel crearTarjetaPlatoCompacta(PlatoFijo plato) {
        // Disponible = activo en carta y con stock de todos sus ingredientes (si falta alguno, sale "Agotado")
        boolean disponible = plato.isDisponibleParaPedir();
        Color bg = disponible ? UITheme.getBgSurface() : UITheme.getBgSurfaceAlt();

        UITheme.RoundedPanel card = new UITheme.RoundedPanel(16, bg);
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBorder(BorderFactory.createEmptyBorder(14, 16, 14, 16));

        // 1. Cabecera: Icono vectorial bol saludable + Título + Precio en €
        JPanel topRow = new JPanel(new BorderLayout(10, 0));
        topRow.setOpaque(false);
        topRow.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lblIcono = new JLabel(UITheme.crearIconoBolSaludable(42));
        lblIcono.setPreferredSize(new Dimension(42, 42));
        lblIcono.setVerticalAlignment(SwingConstants.TOP);
        topRow.add(lblIcono, BorderLayout.WEST);

        JPanel titlePricePanel = new JPanel(new BorderLayout(6, 0));
        titlePricePanel.setOpaque(false);

        JLabel lblNombre = new JLabel("<html><div style='width:175px;'>" + plato.getNombre() + "</div></html>");
        lblNombre.setFont(new Font("Segoe UI", Font.BOLD, 16));
        lblNombre.setForeground(disponible ? UITheme.getTextPrimary() : UITheme.getTextMuted());

        JLabel lblPrecio = new JLabel(String.format("%.2f €", plato.getPrecioBase()));
        lblPrecio.setFont(new Font("Segoe UI", Font.BOLD, 18));
        lblPrecio.setForeground(disponible ? UITheme.getBrandPrimary() : UITheme.getTextMuted());
        lblPrecio.setHorizontalAlignment(SwingConstants.RIGHT);
        lblPrecio.setVerticalAlignment(SwingConstants.TOP);

        titlePricePanel.add(lblNombre, BorderLayout.CENTER);
        titlePricePanel.add(lblPrecio, BorderLayout.EAST);
        topRow.add(titlePricePanel, BorderLayout.CENTER);

        card.add(topRow);
        card.add(Box.createVerticalStrut(8));

        // 2. Centro: Descripción breve (sin recorte/solapamiento) + Badges de kcal/macros y alérgenos
        JLabel lblDesc = new JLabel("<html><div style='width:310px;'>"
                + plato.getDescripcion() + "</div></html>");
        lblDesc.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        lblDesc.setForeground(UITheme.getTextSecondary());
        lblDesc.setAlignmentX(Component.LEFT_ALIGNMENT);
        card.add(lblDesc);

        card.add(Box.createVerticalStrut(8));

        JPanel pillsBox = new JPanel(new FlowLayout(FlowLayout.LEFT, 4, 3));
        pillsBox.setOpaque(false);
        pillsBox.setAlignmentX(Component.LEFT_ALIGNMENT);

        pillsBox.add(crearBadgeMacro(String.format("%.0f kcal", plato.getCaloriasTotales()), UITheme.getBgCanvas(), UITheme.getTextPrimary()));
        pillsBox.add(crearBadgeMacro(String.format("P: %.0fg", plato.getProteinasTotales()), UITheme.getBgSageSoft(), UITheme.getMacroProtein()));
        pillsBox.add(crearBadgeMacro(String.format("C: %.0fg", plato.getCarbohidratosTotales()), UITheme.getBgSurfaceAlt(), UITheme.getMacroCarbs()));
        pillsBox.add(crearBadgeMacro(String.format("G: %.0fg", plato.getGrasasTotales()), UITheme.getBgSurfaceAlt(), UITheme.getMacroFats()));

        Set<Alergeno> alers = plato.getAlergenosAcumulados();
        for (Alergeno a : alers) {
            pillsBox.add(crearBadgeMacro(a.getNombre(), UITheme.getAlertWarnBg(), UITheme.getAlertWarnFg()));
        }
        card.add(pillsBox);

        card.add(Box.createVerticalGlue());
        card.add(Box.createVerticalStrut(10));

        // 3. Pie: Botón "Añadir +" o estado agotado
        JPanel bottomRow = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        bottomRow.setOpaque(false);
        bottomRow.setAlignmentX(Component.LEFT_ALIGNMENT);

        if (disponible) {
            UITheme.RoundedButton btnAdd = new UITheme.RoundedButton("Añadir +", UITheme.RoundedButton.ButtonStyle.PRIMARY, 14);
            btnAdd.setPreferredSize(new Dimension(100, 32));
            btnAdd.setFont(UITheme.FONT_SMALL_BOLD);
            btnAdd.addActionListener(e -> {
                try {
                    kioscoController.agregarPlatoFijoAComanda(plato);
                    mainFrame.actualizarBarraSuperior();
                    UITheme.mostrarMensaje(this,
                            "¡" + plato.getNombre() + " añadido a tu comanda!",
                            "Plato Añadido",
                            JOptionPane.INFORMATION_MESSAGE);
                } catch (Exception ex) {
                    UITheme.mostrarMensaje(this, ex.getMessage(), "Aviso", JOptionPane.WARNING_MESSAGE);
                }
            });
            bottomRow.add(btnAdd);
        } else {
            bottomRow.add(crearBadgeMacro("Agotado temporalmente", UITheme.getAlertErrBg(), UITheme.getAlertErrFg()));
        }

        card.add(bottomRow);
        return card;
    }

    /**
     * Crea una etiqueta pequeña redondeada (por ejemplo, proteínas o "Agotado temporalmente").
     *
     * @param texto texto de la etiqueta
     * @param bg    color de fondo
     * @param fg    color del texto
     * @return panel con la etiqueta
     */
    private JPanel crearBadgeMacro(String texto, Color bg, Color fg) {
        UITheme.RoundedPanel p = new UITheme.RoundedPanel(8, bg, UITheme.getBorderSubtle(), true);
        p.setLayout(new FlowLayout(FlowLayout.CENTER, 6, 3));
        JLabel l = new JLabel(texto);
        l.setFont(new Font("Segoe UI", Font.BOLD, 12));
        l.setForeground(fg);
        p.add(l);
        return p;
    }

    /**
     * Saca las iniciales del nombre del plato para el avatar circular (por ejemplo, "Bol Ternera" → "BT").
     *
     * @param nombre nombre del plato
     * @return dos letras en mayúsculas, o "EF" si no hay nombre
     */
    private String obtenerIniciales(String nombre) {
        if (nombre == null || nombre.isEmpty()) return "EF";
        String[] partes = nombre.split("\\s+");
        if (partes.length >= 2) {
            return (partes[0].substring(0, 1) + partes[1].substring(0, 1)).toUpperCase();
        }
        return nombre.substring(0, Math.min(2, nombre.length())).toUpperCase();
    }

    /**
     * Vuelve a construir la pantalla con los colores del tema actual. Se llama al cambiar entre modo claro y oscuro.
     */
    public void refrescarTema() {
        initUI();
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
