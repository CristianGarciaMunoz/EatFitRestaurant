package com.eatfit.view;

import com.eatfit.controller.BolBuilderController;
import com.eatfit.controller.KioscoController;
import com.eatfit.model.Alergeno;
import com.eatfit.model.Ingrediente;
import com.eatfit.model.LineaBol;

import javax.swing.*;
import java.awt.*;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Pantalla interactiva del diseñador de boles personalizados en split-screen (P04 / CU-02, CU-03).
 * Implementa pestañas de categorías, pesaje con JSpinner (RN-02), recálculo dinámico en tiempo real (RN-04),
 * límite de 8 ingredientes (RN-01), bandeja inferior de eliminación (FA-01), alertas preventivas (CL-04, CL-07)
 * y propagación de alérgenos (RN-05).
 */
public class P04BolBuilderPanel extends JPanel {

    private final MainFrame mainFrame;
    private final KioscoController kioscoController;
    private final BolBuilderController bolBuilderController;

    private String categoriaActiva = "Base";
    private JPanel gridIngredientes;
    private JPanel bandejaEnTuBol;

    // Métricas en vivo (Panel derecho)
    private JLabel lblContadorIngredientes;
    private JLabel lblCaloriasGrandes;
    private JProgressBar barProteinas;
    private JProgressBar barCarbos;
    private JProgressBar barGrasas;
    private JLabel lblValProteinas;
    private JLabel lblValCarbos;
    private JLabel lblValGrasas;
    private JPanel panelAlergenosVivo;
    private UITheme.RoundedPanel bannerAlerta;
    private JLabel lblMensajeAlerta;
    private Timer timerAlerta;
    private UITheme.RoundedButton btnAnadirBol;

    // Caché de pesajes seleccionados en UI para cada ingrediente (JSpinner)
    private final Map<Integer, Integer> pesajesTemporales = new HashMap<>();

    /**
     * Crea la pantalla P04 (creador de bol personalizado).
     *
     * @param mainFrame            ventana principal, para navegar
     * @param kioscoController     controlador del kiosco (comanda y límites de cantidad)
     * @param bolBuilderController controlador del bol que se está creando
     */
    public P04BolBuilderPanel(MainFrame mainFrame, KioscoController kioscoController, BolBuilderController bolBuilderController) {
        this.mainFrame = mainFrame;
        this.kioscoController = kioscoController;
        this.bolBuilderController = bolBuilderController;
        setLayout(new BorderLayout());
        setOpaque(false);

        initUI();
        UITheme.addThemeChangeListener(this::refrescarTema);
    }

    /**
     * Construye la pantalla: pestañas de categorías y rejilla de ingredientes a la izquierda; a la derecha las métricas en vivo (calorías, macros, alérgenos), la bandeja "En tu bol" y el botón para añadirlo al pedido.
     * Si el creador está desactivado (CL-08), muestra el aviso de mantenimiento.
     */
    private void initUI() {
        removeAll();
        setBorder(BorderFactory.createEmptyBorder(16, 28, 16, 28));

        // Control operativo CL-08
        if (!bolBuilderController.isCreadorOperativo()) {
            mostrarAvisoMantenimiento();
            return;
        }

        JPanel split = new JPanel(new BorderLayout(24, 0));
        split.setOpaque(false);

        // ==========================================
        // 1. Panel Izquierdo (Categorías, Grid y Bandeja)
        // ==========================================
        JPanel leftPanel = new JPanel(new BorderLayout(0, 14));
        leftPanel.setOpaque(false);

        // Pestañas de categorías
        JPanel tabsPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        tabsPanel.setOpaque(false);

        String[] categorias = {"Base", "Proteína", "Vegetal", "Topping", "Salsa"};
        for (String cat : categorias) {
            boolean activa = cat.equals(categoriaActiva);
            UITheme.RoundedButton btnTab = new UITheme.RoundedButton(cat,
                    activa ? UITheme.RoundedButton.ButtonStyle.PRIMARY : UITheme.RoundedButton.ButtonStyle.SECONDARY, 16);
            btnTab.setPreferredSize(new Dimension(115, 36));
            btnTab.addActionListener(e -> {
                categoriaActiva = cat;
                initUI();
            });
            tabsPanel.add(btnTab);
        }
        leftPanel.add(tabsPanel, BorderLayout.NORTH);

        // Grid de tarjetas de ingredientes de la categoría activa (3 columnas compactas, envuelto en BorderLayout.NORTH)
        gridIngredientes = new JPanel(new GridLayout(0, 3, 12, 12));
        gridIngredientes.setOpaque(false);

        JPanel wrapperGrid = new JPanel(new BorderLayout());
        wrapperGrid.setOpaque(false);
        wrapperGrid.add(gridIngredientes, BorderLayout.NORTH);

        JScrollPane scrollGrid = new JScrollPane(wrapperGrid);
        scrollGrid.setOpaque(false);
        scrollGrid.getViewport().setOpaque(false);
        scrollGrid.setBorder(null);
        scrollGrid.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        scrollGrid.getVerticalScrollBar().setUnitIncrement(16);
        leftPanel.add(scrollGrid, BorderLayout.CENTER);

        // Bandeja inferior "En tu bol"
        UITheme.RoundedPanel bandejaPanel = new UITheme.RoundedPanel(16, UITheme.getBgSurface());
        bandejaPanel.setPreferredSize(new Dimension(750, 72));
        bandejaPanel.setLayout(new BorderLayout(12, 0));
        bandejaPanel.setBorder(BorderFactory.createEmptyBorder(8, 16, 8, 16));

        JLabel lblTitBandeja = new JLabel("En tu bol:");
        lblTitBandeja.setFont(UITheme.FONT_SMALL_BOLD);
        lblTitBandeja.setForeground(UITheme.getTextSecondary());
        bandejaPanel.add(lblTitBandeja, BorderLayout.WEST);

        bandejaEnTuBol = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 6));
        bandejaEnTuBol.setOpaque(false);
        bandejaPanel.add(bandejaEnTuBol, BorderLayout.CENTER);

        leftPanel.add(bandejaPanel, BorderLayout.SOUTH);
        split.add(leftPanel, BorderLayout.CENTER);

        // ==========================================
        // 2. Panel Derecho: "Tu bol en vivo"
        // ==========================================
        UITheme.RoundedPanel rightPanel = new UITheme.RoundedPanel(20, UITheme.getBgSurface());
        rightPanel.setPreferredSize(new Dimension(380, 560));
        rightPanel.setLayout(new BoxLayout(rightPanel, BoxLayout.Y_AXIS));
        rightPanel.setBorder(BorderFactory.createEmptyBorder(22, 24, 22, 24));

        // Header: Título y Badge x/8
        JPanel headerLive = new JPanel(new BorderLayout());
        headerLive.setOpaque(false);
        headerLive.setMaximumSize(new Dimension(340, 32));

        JLabel lblTitLive = new JLabel("Tu bol en vivo");
        lblTitLive.setFont(UITheme.FONT_TITLE_MD);
        lblTitLive.setForeground(UITheme.getTextPrimary());
        headerLive.add(lblTitLive, BorderLayout.WEST);

        lblContadorIngredientes = new JLabel("0 / 8 ingredientes");
        lblContadorIngredientes.setFont(UITheme.FONT_SMALL_BOLD);
        lblContadorIngredientes.setForeground(UITheme.getBrandPrimary());
        headerLive.add(lblContadorIngredientes, BorderLayout.EAST);
        rightPanel.add(headerLive);

        rightPanel.add(Box.createVerticalStrut(14));

        // Contador circular / grande de calorías
        JPanel calsPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        calsPanel.setOpaque(false);
        calsPanel.setMaximumSize(new Dimension(340, 48));

        lblCaloriasGrandes = new JLabel("0 kcal");
        lblCaloriasGrandes.setFont(new Font("Segoe UI", Font.BOLD, 34));
        lblCaloriasGrandes.setForeground(UITheme.getTextPrimary());
        calsPanel.add(lblCaloriasGrandes);
        rightPanel.add(calsPanel);

        rightPanel.add(Box.createVerticalStrut(16));

        // Barras de progreso de macronutrientes
        barProteinas = crearBarraMacro(UITheme.getMacroProtein());
        lblValProteinas = new JLabel("0.0g");
        rightPanel.add(crearFilaBarraMacro("Proteínas", barProteinas, lblValProteinas, UITheme.getMacroProtein()));
        rightPanel.add(Box.createVerticalStrut(10));

        barCarbos = crearBarraMacro(UITheme.getMacroCarbs());
        lblValCarbos = new JLabel("0.0g");
        rightPanel.add(crearFilaBarraMacro("Carbohidratos", barCarbos, lblValCarbos, UITheme.getMacroCarbs()));
        rightPanel.add(Box.createVerticalStrut(10));

        barGrasas = crearBarraMacro(UITheme.getMacroFats());
        lblValGrasas = new JLabel("0.0g");
        rightPanel.add(crearFilaBarraMacro("Grasas", barGrasas, lblValGrasas, UITheme.getMacroFats()));

        rightPanel.add(Box.createVerticalStrut(14));

        // Alérgenos acumulados en vivo
        JLabel lblTitAl = new JLabel("Alérgenos en este bol:");
        lblTitAl.setFont(UITheme.FONT_SMALL_BOLD);
        lblTitAl.setForeground(UITheme.getTextSecondary());
        lblTitAl.setAlignmentX(Component.LEFT_ALIGNMENT);
        rightPanel.add(lblTitAl);
        rightPanel.add(Box.createVerticalStrut(4));

        panelAlergenosVivo = new JPanel(new FlowLayout(FlowLayout.LEFT, 4, 4));
        panelAlergenosVivo.setOpaque(false);
        panelAlergenosVivo.setMaximumSize(new Dimension(340, 52));
        panelAlergenosVivo.setAlignmentX(Component.LEFT_ALIGNMENT);
        rightPanel.add(panelAlergenosVivo);

        rightPanel.add(Box.createVerticalStrut(8));

        // Banner de Alerta (CL-04 o CL-07)
        bannerAlerta = new UITheme.RoundedPanel(12, UITheme.getAlertWarnBg());
        bannerAlerta.setLayout(new BorderLayout());
        bannerAlerta.setBorder(BorderFactory.createEmptyBorder(8, 12, 8, 12));
        bannerAlerta.setMaximumSize(new Dimension(340, 48));
        bannerAlerta.setVisible(false);

        lblMensajeAlerta = new JLabel("");
        lblMensajeAlerta.setFont(UITheme.FONT_MICRO);
        lblMensajeAlerta.setForeground(UITheme.getAlertWarnFg());
        bannerAlerta.add(lblMensajeAlerta, BorderLayout.CENTER);
        rightPanel.add(bannerAlerta);

        rightPanel.add(Box.createVerticalGlue());

        // Botón principal "Añadir Bol al Pedido · X.XX €"
        btnAnadirBol = new UITheme.RoundedButton("Añadir Bol al Pedido · 2.50 €", UITheme.RoundedButton.ButtonStyle.PRIMARY, 18);
        btnAnadirBol.setPreferredSize(new Dimension(330, 50));
        btnAnadirBol.setMaximumSize(new Dimension(340, 50));
        btnAnadirBol.addActionListener(e -> confirmarBolAPedido());
        rightPanel.add(btnAnadirBol);

        split.add(rightPanel, BorderLayout.EAST);
        add(split, BorderLayout.CENTER);

        cargarIngredientesCategoria();
        actualizarMetricasEnVivo();
    }

    /**
     * Muestra el aviso de "Creador de boles temporalmente no disponible" en lugar de la pantalla normal (CL-08).
     */
    private void mostrarAvisoMantenimiento() {
        UITheme.RoundedPanel aviso = new UITheme.RoundedPanel(24, UITheme.getAlertWarnBg());
        aviso.setLayout(new BoxLayout(aviso, BoxLayout.Y_AXIS));
        aviso.setBorder(BorderFactory.createEmptyBorder(60, 60, 60, 60));

        JLabel lblTit = new JLabel("Creador de boles temporalmente no disponible");
        lblTit.setIcon(UITheme.createAlertIcon(20, UITheme.getAlertWarnFg()));
        lblTit.setFont(UITheme.FONT_TITLE_MD);
        lblTit.setForeground(UITheme.getAlertWarnFg());
        lblTit.setAlignmentX(Component.CENTER_ALIGNMENT);
        aviso.add(lblTit);

        aviso.add(Box.createVerticalStrut(16));
        JLabel lblDesc = new JLabel("<html>Se han agotado más de 10 ingredientes del almacén. Por favor, consulta nuestra carta de platos fijos mientras reponemos existencias.</html>");
        lblDesc.setFont(UITheme.FONT_BODY);
        lblDesc.setForeground(UITheme.getTextPrimary());
        lblDesc.setAlignmentX(Component.CENTER_ALIGNMENT);
        aviso.add(lblDesc);

        aviso.add(Box.createVerticalStrut(24));
        UITheme.RoundedButton btnCarta = new UITheme.RoundedButton("Ver Carta de Platos Fijos  →", UITheme.RoundedButton.ButtonStyle.PRIMARY, 16);
        btnCarta.setAlignmentX(Component.CENTER_ALIGNMENT);
        btnCarta.addActionListener(e -> mainFrame.mostrarPantalla("P03"));
        aviso.add(btnCarta);

        add(aviso, BorderLayout.CENTER);
    }

    /**
     * Rellena la rejilla con las tarjetas de los ingredientes de la categoría seleccionada (Base, Proteína, Vegetal...).
     */
    private void cargarIngredientesCategoria() {
        gridIngredientes.removeAll();
        Map<String, List<Ingrediente>> agrupados = bolBuilderController.obtenerIngredientesAgrupadosPorCategoria();
        List<Ingrediente> lista = agrupados.get(categoriaActiva);

        if (lista != null) {
            for (Ingrediente ing : lista) {
                gridIngredientes.add(crearTarjetaIngrediente(ing));
            }
        }
        gridIngredientes.revalidate();
        gridIngredientes.repaint();
    }

    /**
     * Crea la tarjeta de un ingrediente: icono, nombre, datos nutricionales, selector de gramos y botón para añadirlo.
     * Si no hay stock, la tarjeta sale en gris y desactivada. El selector no deja pasar del máximo permitido.
     *
     * @param ing ingrediente a mostrar
     * @return tarjeta del ingrediente
     */
    private JPanel crearTarjetaIngrediente(Ingrediente ing) {
        boolean agotado = (ing.getStockDisponibleG() <= 0);
        Color bg = agotado ? UITheme.getBgSurfaceAlt() : UITheme.getBgSurface();

        UITheme.RoundedPanel card = new UITheme.RoundedPanel(16, bg);
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBorder(BorderFactory.createEmptyBorder(14, 14, 14, 14));

        // Cabecera: Icono vectorial por categoría + Nombre (16px, multi-línea sin solapar) + Precio/kcal (13px)
        JPanel topRow = new JPanel(new BorderLayout(10, 0));
        topRow.setOpaque(false);
        topRow.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lblIcono = new JLabel(UITheme.crearIconoCategoriaIngrediente(ing.getCategoria(), 40));
        lblIcono.setPreferredSize(new Dimension(40, 40));
        lblIcono.setVerticalAlignment(SwingConstants.TOP);
        topRow.add(lblIcono, BorderLayout.WEST);

        JPanel infoPanel = new JPanel();
        infoPanel.setLayout(new BoxLayout(infoPanel, BoxLayout.Y_AXIS));
        infoPanel.setOpaque(false);

        JLabel lblNom = new JLabel("<html><div style='width:165px;'>" + ing.getNombre() + "</div></html>");
        lblNom.setFont(new Font("Segoe UI", Font.BOLD, 15));
        lblNom.setForeground(agotado ? UITheme.getTextMuted() : UITheme.getTextPrimary());
        lblNom.setAlignmentX(Component.LEFT_ALIGNMENT);
        infoPanel.add(lblNom);

        infoPanel.add(Box.createVerticalStrut(4));

        JLabel lblPrecio = new JLabel(String.format("%.2f €/100g · %.0f kcal", ing.getPrecio100g(), ing.getCalorias100g()));
        lblPrecio.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        lblPrecio.setForeground(UITheme.getTextSecondary());
        lblPrecio.setAlignmentX(Component.LEFT_ALIGNMENT);
        infoPanel.add(lblPrecio);

        topRow.add(infoPanel, BorderLayout.CENTER);
        card.add(topRow);

        card.add(Box.createVerticalStrut(8));

        // Macros (13px) separados limpiamente
        JLabel lblMacros = new JLabel(String.format("P: %.0fg · C: %.0fg · G: %.0fg",
                ing.getProteinas100g(), ing.getCarbohidratos100g(), ing.getGrasas100g()));
        lblMacros.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lblMacros.setForeground(UITheme.getTextSecondary());
        lblMacros.setAlignmentX(Component.LEFT_ALIGNMENT);
        card.add(lblMacros);

        card.add(Box.createVerticalGlue());
        card.add(Box.createVerticalStrut(10));

        JPanel east = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
        east.setOpaque(false);
        east.setAlignmentX(Component.LEFT_ALIGNMENT);

        if (agotado) {
            JLabel lblAg = new JLabel("Agotado");
            lblAg.setFont(UITheme.FONT_SMALL_BOLD);
            lblAg.setForeground(UITheme.getAlertErrFg());
            east.add(lblAg);
        } else {
            int gramosActuales = obtenerGramosIngredienteEnBol(ing);
            int maxPermitido = Math.min(500, Math.max(1, ing.getStockDisponibleG()));
            int gramosTmp = Math.min(maxPermitido,
                    pesajesTemporales.getOrDefault(ing.getIdIngrediente(), gramosActuales > 0 ? gramosActuales : Math.min(50, maxPermitido)));

            SpinnerNumberModel model = new SpinnerNumberModel(gramosTmp, 1, maxPermitido, 10);
            JSpinner spinnerGramos = new JSpinner(model);
            spinnerGramos.setPreferredSize(new Dimension(74, 34));
            spinnerGramos.setFont(UITheme.FONT_BODY_BOLD);
            UITheme.estilizarSpinner(spinnerGramos);

            // Ajustar el editor del spinner para mostrar los gramos centrados
            JSpinner.DefaultEditor editor = (JSpinner.DefaultEditor) spinnerGramos.getEditor();
            editor.getTextField().setFont(UITheme.FONT_BODY_BOLD);
            editor.getTextField().setHorizontalAlignment(JTextField.CENTER);

            JButton btnUp = buscarBotonSpinner(spinnerGramos, "▲");
            Runnable actualizarEstadoBtnUp = () -> {
                if (btnUp != null) {
                    int valActual = (Integer) spinnerGramos.getValue();
                    boolean enTope = valActual >= maxPermitido;
                    btnUp.setEnabled(!enTope);
                    btnUp.setForeground(enTope ? UITheme.getTextMuted() : UITheme.getTextPrimary());
                    btnUp.setBackground(enTope ? UITheme.getBgSurface() : UITheme.getBgSurfaceAlt());
                }
            };
            actualizarEstadoBtnUp.run();

            if (btnUp != null) {
                btnUp.addMouseListener(new java.awt.event.MouseAdapter() {
                    /**
                     * Si se pulsa la flecha de subir estando ya en el máximo de gramos, muestra el aviso del límite.
                     *
                     * @param e evento de ratón
                     */
                    @Override
                    public void mousePressed(java.awt.event.MouseEvent e) {
                        int valActual = (Integer) spinnerGramos.getValue();
                        if (valActual >= maxPermitido) {
                            String aviso = kioscoController.validarLimiteCantidadIngrediente(ing, valActual + 10);
                            if (aviso != null) {
                                mostrarAlertaTemporal(aviso, false);
                            }
                        }
                    }
                });
            }

            editor.getTextField().addActionListener(e -> {
                try {
                    int tecleado = Integer.parseInt(editor.getTextField().getText().trim());
                    String aviso = kioscoController.validarLimiteCantidadIngrediente(ing, tecleado);
                    if (aviso != null) {
                        mostrarAlertaTemporal(aviso, false);
                        spinnerGramos.setValue(maxPermitido);
                    }
                } catch (NumberFormatException ignored) {
                }
            });

            spinnerGramos.addChangeListener(e -> {
                int val = (Integer) spinnerGramos.getValue();
                pesajesTemporales.put(ing.getIdIngrediente(), val);
                actualizarEstadoBtnUp.run();
                if (val >= maxPermitido) {
                    String aviso = kioscoController.validarLimiteCantidadIngrediente(ing, val + 1);
                    if (aviso != null) {
                        mostrarAlertaTemporal(aviso, false);
                    }
                }
            });

            UITheme.RoundedButton btnAdd = new UITheme.RoundedButton(
                    gramosActuales > 0 ? "Actualizar" : "Añadir",
                    gramosActuales > 0 ? UITheme.RoundedButton.ButtonStyle.ACCENT_LIME : UITheme.RoundedButton.ButtonStyle.PRIMARY,
                    12
            );
            btnAdd.setPreferredSize(new Dimension(86, 32));
            btnAdd.setFont(UITheme.FONT_SMALL_BOLD);

            btnAdd.addActionListener(e -> {
                try {
                    int g = (Integer) spinnerGramos.getValue();
                    String aviso = kioscoController.validarLimiteCantidadIngrediente(ing, g);
                    if (aviso != null) {
                        mostrarAlertaTemporal(aviso, true);
                        return;
                    }
                    pesajesTemporales.put(ing.getIdIngrediente(), g);
                    bolBuilderController.agregarOActualizarIngrediente(ing, g);
                    actualizarMetricasEnVivo();
                    cargarIngredientesCategoria();
                } catch (IllegalStateException ex) {
                    mostrarAlertaTemporal(ex.getMessage(), true);
                } catch (IllegalArgumentException ex) {
                    mostrarAlertaTemporal(ex.getMessage(), false);
                }
            });

            east.add(spinnerGramos);
            east.add(btnAdd);
        }

        card.add(east);
        return card;
    }

    /**
     * Busca cuántos gramos de un ingrediente hay ya en el bol.
     *
     * @param ing ingrediente a buscar
     * @return gramos en el bol, o 0 si no está
     */
    private int obtenerGramosIngredienteEnBol(Ingrediente ing) {
        if (bolBuilderController.getBolEnCurso() != null && bolBuilderController.getBolEnCurso().getLineasIngredientes() != null) {
            for (LineaBol lb : bolBuilderController.getBolEnCurso().getLineasIngredientes()) {
                if (lb.getIngrediente().equals(ing)) {
                    return lb.getCantidadGramos();
                }
            }
        }
        return 0;
    }

    /**
     * Recalcula y muestra los datos del bol en curso: número de ingredientes, calorías, barras de proteínas, carbohidratos y grasas, alérgenos y precio.
     * También muestra el aviso si el bol supera el volumen recomendado.
     */
    private void actualizarMetricasEnVivo() {
        Map<String, Double> macros = bolBuilderController.obtenerResumenNutricionalActual();
        int numIng = bolBuilderController.getCantidadIngredientesActuales();

        if (lblContadorIngredientes != null) {
            lblContadorIngredientes.setText(numIng + " / 8 ingredientes");
            lblContadorIngredientes.setForeground(numIng == 8 ? UITheme.getAlertErrFg() : UITheme.getBrandPrimary());
        }

        if (lblCaloriasGrandes != null) {
            lblCaloriasGrandes.setText(String.format("%.0f kcal", macros.get("calorias")));
        }

        double prot = macros.get("proteinas");
        double carb = macros.get("carbohidratos");
        double gras = macros.get("grasas");

        if (barProteinas != null) {
            barProteinas.setValue((int) Math.min(100, prot));
            lblValProteinas.setText(String.format("%.1fg", prot));
        }
        if (barCarbos != null) {
            barCarbos.setValue((int) Math.min(100, carb));
            lblValCarbos.setText(String.format("%.1fg", carb));
        }
        if (barGrasas != null) {
            barGrasas.setValue((int) Math.min(100, gras));
            lblValGrasas.setText(String.format("%.1fg", gras));
        }

        // Actualizar alérgenos acumulados
        if (panelAlergenosVivo != null) {
            panelAlergenosVivo.removeAll();
            Set<Alergeno> alers = bolBuilderController.obtenerAlergenosActuales();
            if (alers.isEmpty()) {
                JLabel l = new JLabel("Ninguno detectado");
                l.setFont(UITheme.FONT_MICRO);
                l.setForeground(UITheme.getTextMuted());
                panelAlergenosVivo.add(l);
            } else {
                for (Alergeno a : alers) {
                    UITheme.RoundedPanel p = new UITheme.RoundedPanel(10, UITheme.getAlertWarnBg(), UITheme.getAlertWarnFg(), true);
                    p.setLayout(new FlowLayout(FlowLayout.CENTER, 6, 2));
                    JLabel la = new JLabel(a.getNombre());
                    la.setFont(UITheme.FONT_MICRO);
                    la.setForeground(UITheme.getAlertWarnFg());
                    p.add(la);
                    panelAlergenosVivo.add(p);
                }
            }
            panelAlergenosVivo.revalidate();
            panelAlergenosVivo.repaint();
        }

        // Alerta de volumen elevado (CL-07)
        if (bolBuilderController.superaUmbralVolumenElevado()) {
            mostrarAlerta("Aviso: Volumen o calorías muy elevados (>1000g o >1500 kcal).", false);
        } else if (numIng < 8 && bannerAlerta != null && !bannerAlerta.isVisible()) {
            bannerAlerta.setVisible(false);
        }

        // Precio total en botón
        if (btnAnadirBol != null) {
            double precio = bolBuilderController.getPrecioActual();
            btnAnadirBol.setText(String.format("Añadir Bol al Pedido · %.2f €", precio));
            btnAnadirBol.setEnabled(numIng > 0);
        }

        // Actualizar bandeja "En tu bol"
        actualizarBandejaEnTuBol();
    }

    /** Redibuja la lista "En tu bol" con cada ingrediente añadido y sus gramos. */
    private void actualizarBandejaEnTuBol() {
        if (bandejaEnTuBol == null) return;
        bandejaEnTuBol.removeAll();

        List<LineaBol> lineas = bolBuilderController.getBolEnCurso().getLineasIngredientes();
        if (lineas == null || lineas.isEmpty()) {
            JLabel vacio = new JLabel("Selecciona ingredientes arriba para armar tu bol.");
            vacio.setFont(UITheme.FONT_SMALL);
            vacio.setForeground(UITheme.getTextMuted());
            bandejaEnTuBol.add(vacio);
        } else {
            for (LineaBol lb : lineas) {
                UITheme.RoundedPanel chip = new UITheme.RoundedPanel(12, UITheme.getBgSageSoft());
                chip.setLayout(new FlowLayout(FlowLayout.LEFT, 6, 2));

                JLabel lblText = new JLabel(lb.getIngrediente().getNombre() + " (" + lb.getCantidadGramos() + "g)");
                lblText.setFont(UITheme.FONT_MICRO);
                lblText.setForeground(UITheme.getTextPrimary());
                chip.add(lblText);

                JButton btnX = new JButton();
                btnX.setIcon(UITheme.createTrashIcon(12, UITheme.getAlertErrFg()));
                btnX.setBorderPainted(false);
                btnX.setContentAreaFilled(false);
                btnX.setFocusPainted(false);
                btnX.setCursor(new Cursor(Cursor.HAND_CURSOR));
                btnX.setMargin(new Insets(0, 2, 0, 2));

                btnX.addActionListener(e -> {
                    bolBuilderController.eliminarIngrediente(lb.getIngrediente());
                    actualizarMetricasEnVivo();
                    cargarIngredientesCategoria();
                });
                chip.add(btnX);
                bandejaEnTuBol.add(chip);
            }
        }
        bandejaEnTuBol.revalidate();
        bandejaEnTuBol.repaint();
    }

    /**
     * Busca dentro de un {@code JSpinner} su botón de flecha (▲ o ▼).
     *
     * @param spinner selector numérico
     * @param texto   "▲" o "▼"
     * @return el botón, o {@code null} si no se encuentra
     */
    private JButton buscarBotonSpinner(JSpinner spinner, String texto) {
        for (Component c : spinner.getComponents()) {
            if (c instanceof JButton btn && texto.equals(btn.getText())) {
                return btn;
            }
        }
        return null;
    }

    /**
     * Muestra el banner de aviso o error de la parte derecha.
     *
     * @param mensaje texto del aviso
     * @param esError {@code true} para color de error, {@code false} para aviso
     */
    private void mostrarAlerta(String mensaje, boolean esError) {
        if (bannerAlerta == null || lblMensajeAlerta == null) return;
        if (timerAlerta != null && timerAlerta.isRunning()) {
            timerAlerta.stop();
        }
        lblMensajeAlerta.setText("<html>" + mensaje + "</html>");
        bannerAlerta.setCustomBg(esError ? UITheme.getAlertErrBg() : UITheme.getAlertWarnBg());
        lblMensajeAlerta.setForeground(esError ? UITheme.getAlertErrFg() : UITheme.getAlertWarnFg());
        bannerAlerta.setVisible(true);
        revalidate();
        repaint();
    }

    /**
     * Muestra el banner de aviso durante 3 segundos y luego lo oculta (salvo que siga activo el aviso de volumen).
     *
     * @param mensaje texto del aviso
     * @param esError {@code true} para color de error
     */
    private void mostrarAlertaTemporal(String mensaje, boolean esError) {
        mostrarAlerta(mensaje, esError);
        timerAlerta = new Timer(3000, e -> {
            if (bannerAlerta != null && !bolBuilderController.superaUmbralVolumenElevado()) {
                bannerAlerta.setVisible(false);
                revalidate();
                repaint();
            }
        });
        timerAlerta.setRepeats(false);
        timerAlerta.start();
    }

    /**
     * Añade el bol en curso a la comanda de la mesa, empieza un bol nuevo y pasa al resumen del pedido (P06).
     * Si el bol está vacío, avisa y no hace nada.
     */
    private void confirmarBolAPedido() {
        if (bolBuilderController.getCantidadIngredientesActuales() == 0) {
            UITheme.mostrarMensaje(this, "Añade al menos un ingrediente a tu bol.", "Aviso", JOptionPane.WARNING_MESSAGE);
            return;
        }

        kioscoController.agregarBolAComanda(bolBuilderController.getBolEnCurso());
        mainFrame.actualizarBarraSuperior();

        // Reinicio completo del constructor de boles y estado visual
        bolBuilderController.iniciarNuevoBol();
        pesajesTemporales.clear();
        actualizarMetricasEnVivo();
        cargarIngredientesCategoria();

        UITheme.mostrarMensaje(this,
                "¡Tu bol personalizado se ha añadido a la comanda de la mesa!",
                "Bol Añadido",
                JOptionPane.INFORMATION_MESSAGE);

        mainFrame.mostrarPantalla("P06");
    }

    /**
     * Crea una barra de progreso fina para un macronutriente.
     *
     * @param c color de la barra
     * @return barra de progreso (0-100)
     */
    private JProgressBar crearBarraMacro(Color c) {
        JProgressBar bar = new JProgressBar(0, 100);
        bar.setValue(0);
        bar.setPreferredSize(new Dimension(170, 8));
        bar.setUI(new javax.swing.plaf.basic.BasicProgressBarUI());
        bar.setMaximumSize(new Dimension(180, 8));
        bar.setForeground(c);
        bar.setBackground(UITheme.getBgSurfaceAlt());
        bar.setBorderPainted(false);
        return bar;
    }

    /**
     * Crea la fila "Proteínas [barra] 25 g" del panel de métricas.
     *
     * @param etiqueta nombre del macronutriente
     * @param bar      barra de progreso
     * @param lblVal   etiqueta del valor en gramos
     * @param c        color del macronutriente
     * @return fila completa
     */
    private JPanel crearFilaBarraMacro(String etiqueta, JProgressBar bar, JLabel lblVal, Color c) {
        JPanel p = new JPanel(new BorderLayout(8, 0));
        p.setOpaque(false);
        p.setMaximumSize(new Dimension(340, 22));

        JLabel lblEtiq = new JLabel(etiqueta);
        lblEtiq.setFont(UITheme.FONT_SMALL_BOLD);
        lblEtiq.setForeground(UITheme.getTextSecondary());
        lblEtiq.setPreferredSize(new Dimension(95, 20));

        lblVal.setFont(UITheme.FONT_SMALL_BOLD);
        lblVal.setForeground(c);
        lblVal.setPreferredSize(new Dimension(48, 20));
        lblVal.setHorizontalAlignment(SwingConstants.RIGHT);

        p.add(lblEtiq, BorderLayout.WEST);
        p.add(bar, BorderLayout.CENTER);
        p.add(lblVal, BorderLayout.EAST);
        return p;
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
