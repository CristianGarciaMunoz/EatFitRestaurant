package com.eatfit.view;

import com.eatfit.controller.BolBuilderController;
import com.eatfit.controller.KioscoController;
import com.eatfit.model.Alergeno;
import com.eatfit.model.BolPersonalizado;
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
    /** Caja de la bandeja "En tu bol"; su altura se adapta al número de ingredientes. */
    private UITheme.RoundedPanel bandejaPanel;
    /** Botón "Eliminar todo" de la bandeja: vacía el bol de golpe. */
    private UITheme.RoundedButton btnEliminarTodo;
    /** Ingredientes por fila en la bandeja (8 máximo → 2 filas de 4). */
    private static final int ETIQUETAS_POR_FILA = 4;
    /** Alto de cada etiqueta de ingrediente en la bandeja. */
    private static final int ALTO_ETIQUETA = 58;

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
    /** Indica si el banner está mostrando ahora el aviso de volumen elevado (más de 1000 g o 1500 kcal). */
    private boolean avisoVolumenVisible = false;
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
        // Bandeja inferior "En tu bol": cabecera con título y "Eliminar todo", y debajo las etiquetas (hasta 2 filas de 4)
        bandejaPanel = new UITheme.RoundedPanel(16, UITheme.getBgSurface());
        bandejaPanel.setLayout(new BorderLayout(0, 8));
        bandejaPanel.setBorder(BorderFactory.createEmptyBorder(10, 16, 12, 16));

        JPanel cabeceraBandeja = new JPanel(new BorderLayout());
        cabeceraBandeja.setOpaque(false);

        JLabel lblTitBandeja = new JLabel("En tu bol");
        lblTitBandeja.setFont(UITheme.FONT_BODY_BOLD);
        lblTitBandeja.setForeground(UITheme.getTextPrimary());
        cabeceraBandeja.add(lblTitBandeja, BorderLayout.WEST);

        btnEliminarTodo = new UITheme.RoundedButton("Eliminar todo",
                UITheme.createTrashIcon(14, Color.WHITE), UITheme.RoundedButton.ButtonStyle.DANGER, 12);
        btnEliminarTodo.setFont(UITheme.FONT_SMALL_BOLD);
        btnEliminarTodo.setPreferredSize(new Dimension(140, 30));
        btnEliminarTodo.addActionListener(e -> eliminarTodosLosIngredientes());
        cabeceraBandeja.add(btnEliminarTodo, BorderLayout.EAST);
        bandejaPanel.add(cabeceraBandeja, BorderLayout.NORTH);

        bandejaEnTuBol = new JPanel(new GridLayout(0, ETIQUETAS_POR_FILA, 8, 8));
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
        avisoVolumenVisible = false;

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
     * Si el bol ya tiene 8 ingredientes, los que no están en él se muestran con el botón "Añadir" desactivado.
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

        // Alérgenos del ingrediente (si tiene), visibles antes de añadirlo al bol, igual que en los platos fijos
        if (ing.getAlergenos() != null && !ing.getAlergenos().isEmpty()) {
            card.add(Box.createVerticalStrut(6));
            card.add(crearFilaAlergenosIngrediente(ing, agotado));
        }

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

            // Si se escribe una cantidad no válida, el texto se mantiene al perder el foco (no vuelve a 50 en silencio):
            // así el botón "Añadir" lee lo que el cliente escribió de verdad y puede avisarle
            editor.getTextField().setFocusLostBehavior(JFormattedTextField.PERSIST);

            editor.getTextField().addActionListener(e -> {
                String aviso = validarGramosTecleados(ing, editor.getTextField().getText());
                if (aviso != null) {
                    mostrarAlertaTemporal(aviso, false);
                    restaurarGramosValidos(spinnerGramos);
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
                    // Se valida lo escrito en la caja, no el último valor válido del selector
                    String texto = editor.getTextField().getText();
                    String aviso = validarGramosTecleados(ing, texto);
                    if (aviso != null) {
                        // Aviso no invasivo en el banner de la derecha y NO se añade nada al bol
                        mostrarAlertaTemporal(aviso + " No se ha añadido al bol.", false);
                        restaurarGramosValidos(spinnerGramos);
                        return;
                    }
                    int g = Integer.parseInt(texto.trim());
                    spinnerGramos.setValue(g);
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

            // Bol completo (8 ingredientes): los ingredientes que aún no están en el bol no se pueden añadir.
            // Los que ya están siguen pudiendo cambiar sus gramos con "Actualizar", porque eso no añade nada nuevo.
            boolean bolCompleto = bolBuilderController.getCantidadIngredientesActuales() >= BolPersonalizado.MAX_INGREDIENTES;
            if (bolCompleto && gramosActuales == 0) {
                spinnerGramos.setEnabled(false);
                btnAdd.setEnabled(false);
                String motivo = "Tu bol ya tiene " + BolPersonalizado.MAX_INGREDIENTES
                        + " ingredientes. Quita alguno para añadir otro.";
                btnAdd.setToolTipText(motivo);
                spinnerGramos.setToolTipText(motivo);
            }

            east.add(spinnerGramos);
            east.add(btnAdd);
        }

        card.add(east);
        return card;
    }

    /**
     * Crea la fila de etiquetas naranjas con los alérgenos de un ingrediente (mismo estilo que en la carta de platos fijos).
     * Si no caben en una línea, pasan a la siguiente sin solaparse.
     *
     * @param ing     ingrediente con sus alérgenos
     * @param agotado si el ingrediente está agotado (las etiquetas salen apagadas)
     * @return panel con una etiqueta por alérgeno
     */
    private JPanel crearFilaAlergenosIngrediente(Ingrediente ing, boolean agotado) {
        JPanel fila = new JPanel(new FlowLayout(FlowLayout.LEFT, 4, 3)) {
            /**
             * Calcula el alto necesario repartiendo las etiquetas en varias líneas según el ancho disponible,
             * porque {@code FlowLayout} por sí solo siempre pide una única línea.
             *
             * @return tamaño preferido con todas las líneas de etiquetas
             */
            @Override
            public Dimension getPreferredSize() {
                int ancho = getWidth() > 0 ? getWidth() : 250;
                FlowLayout fl = (FlowLayout) getLayout();
                int x = 0, alto = fl.getVgap(), altoLinea = 0;
                for (Component c : getComponents()) {
                    Dimension d = c.getPreferredSize();
                    if (x > 0 && x + d.width + fl.getHgap() > ancho) {
                        alto += altoLinea + fl.getVgap();
                        x = 0;
                        altoLinea = 0;
                    }
                    x += d.width + fl.getHgap();
                    altoLinea = Math.max(altoLinea, d.height);
                }
                alto += altoLinea + fl.getVgap();
                return new Dimension(ancho, alto);
            }

            /** @return como máximo el alto calculado, para que la tarjeta no estire la fila de alérgenos */
            @Override
            public Dimension getMaximumSize() {
                return new Dimension(Integer.MAX_VALUE, getPreferredSize().height);
            }
        };
        fila.setOpaque(false);
        fila.setAlignmentX(Component.LEFT_ALIGNMENT);
        // Quitar el margen izquierdo del FlowLayout para alinear con el texto de las macros
        fila.setBorder(BorderFactory.createEmptyBorder(0, -4, 0, 0));

        Color fondo = agotado ? UITheme.getBgSurfaceAlt() : UITheme.getAlertWarnBg();
        Color texto = agotado ? UITheme.getTextMuted() : UITheme.getAlertWarnFg();
        for (Alergeno a : ing.getAlergenos()) {
            UITheme.RoundedPanel badge = new UITheme.RoundedPanel(10, fondo, texto, true);
            badge.setLayout(new FlowLayout(FlowLayout.CENTER, 7, 2));
            JLabel lbl = new JLabel(a.getNombre());
            lbl.setFont(UITheme.FONT_SMALL_BOLD);
            lbl.setForeground(texto);
            badge.add(lbl);
            badge.setToolTipText("Contiene " + a.getNombre().toLowerCase());
            fila.add(badge);
        }
        // Al cambiar el ancho de la tarjeta, recalcular cuántas líneas hacen falta
        fila.addComponentListener(new java.awt.event.ComponentAdapter() {
            private int anchoAnterior = -1;

            /**
             * Si cambia el ancho, vuelve a calcular el alto de la fila de alérgenos.
             *
             * @param e evento de cambio de tamaño
             */
            @Override
            public void componentResized(java.awt.event.ComponentEvent e) {
                if (fila.getWidth() != anchoAnterior) {
                    anchoAnterior = fila.getWidth();
                    fila.revalidate();
                }
            }
        });
        return fila;
    }

    /**
     * Comprueba la cantidad que el cliente ha escrito en la caja de gramos antes de añadirla al bol:
     * debe ser un número entero, de al menos 1 g, no más de 500 g y con stock suficiente (RN-02 / RN-03).
     *
     * @param ing   ingrediente que se quiere añadir
     * @param texto texto escrito en la caja de gramos
     * @return mensaje de aviso si la cantidad no es válida, o {@code null} si se puede añadir
     */
    private String validarGramosTecleados(Ingrediente ing, String texto) {
        int gramos;
        try {
            gramos = Integer.parseInt(texto == null ? "" : texto.trim());
        } catch (NumberFormatException ex) {
            return "Introduce una cantidad válida en gramos (entre 1 y 500).";
        }
        if (gramos < 1) {
            return "La cantidad mínima es 1 g.";
        }
        String aviso = kioscoController.validarLimiteCantidadIngrediente(ing, gramos);
        return (aviso == null) ? null : aviso + ".";
    }

    /**
     * Devuelve la caja de gramos al último valor válido del selector, tras descartar una cantidad no permitida.
     *
     * @param spinner selector de gramos de la tarjeta
     */
    private void restaurarGramosValidos(JSpinner spinner) {
        JFormattedTextField campo = ((JSpinner.DefaultEditor) spinner.getEditor()).getTextField();
        campo.setValue(spinner.getValue());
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
            lblContadorIngredientes.setText(numIng >= BolPersonalizado.MAX_INGREDIENTES
                    ? numIng + " / 8 · Bol completo"
                    : numIng + " / 8 ingredientes");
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

        // Alerta de volumen elevado (CL-07): aparece al pasarse y desaparece sola al volver a estar por debajo
        actualizarAvisoVolumen();

        // Precio total en botón
        if (btnAnadirBol != null) {
            double precio = bolBuilderController.getPrecioActual();
            btnAnadirBol.setText(String.format("Añadir Bol al Pedido · %.2f €", precio));
            btnAnadirBol.setEnabled(numIng > 0);
        }

        // Actualizar bandeja "En tu bol"
        actualizarBandejaEnTuBol();
    }

    /**
     * Muestra u oculta el aviso de volumen elevado (CL-07) según el bol actual.
     * Si el bol supera 1000 g o 1500 kcal se muestra; si vuelve a estar por debajo, se quita.
     * No pisa un aviso temporal que se esté mostrando (por ejemplo, el de límite de gramos).
     */
    private void actualizarAvisoVolumen() {
        if (bannerAlerta == null) return;
        boolean avisoTemporalActivo = timerAlerta != null && timerAlerta.isRunning();
        if (bolBuilderController.superaUmbralVolumenElevado()) {
            if (!avisoTemporalActivo) {
                mostrarAlerta("Aviso: Volumen o calorías muy elevados (>1000g o >1500 kcal).", false);
                avisoVolumenVisible = true;
            }
        } else if (avisoVolumenVisible) {
            bannerAlerta.setVisible(false);
            avisoVolumenVisible = false;
            revalidate();
            repaint();
        }
    }

    /**
     * Redibuja la bandeja "En tu bol": una etiqueta por ingrediente (nombre, gramos y botón eliminar),
     * en filas de 4 (como máximo 2 filas, porque el bol admite 8 ingredientes).
     * La bandeja crece o encoge según las filas necesarias y el botón "Eliminar todo" solo se activa si hay algo.
     */
    private void actualizarBandejaEnTuBol() {
        if (bandejaEnTuBol == null) return;
        bandejaEnTuBol.removeAll();

        List<LineaBol> lineas = bolBuilderController.getBolEnCurso().getLineasIngredientes();
        boolean vacio = (lineas == null || lineas.isEmpty());
        int filas;
        if (vacio) {
            bandejaEnTuBol.setLayout(new BorderLayout());
            JLabel lblVacio = new JLabel("Tu bol está vacío. Elige ingredientes arriba para empezar.");
            lblVacio.setFont(UITheme.FONT_SMALL);
            lblVacio.setForeground(UITheme.getTextMuted());
            bandejaEnTuBol.add(lblVacio, BorderLayout.CENTER);
            filas = 0;
        } else {
            bandejaEnTuBol.setLayout(new GridLayout(0, ETIQUETAS_POR_FILA, 8, 8));
            for (LineaBol lb : lineas) {
                bandejaEnTuBol.add(crearEtiquetaIngredienteBol(lb));
            }
            filas = (lineas.size() + ETIQUETAS_POR_FILA - 1) / ETIQUETAS_POR_FILA;
            // Huecos vacíos para que las etiquetas mantengan el mismo ancho aunque la fila no esté completa
            for (int i = lineas.size(); i < filas * ETIQUETAS_POR_FILA; i++) {
                JPanel hueco = new JPanel();
                hueco.setOpaque(false);
                bandejaEnTuBol.add(hueco);
            }
        }

        if (btnEliminarTodo != null) {
            btnEliminarTodo.setEnabled(!vacio);
            btnEliminarTodo.setVisible(!vacio);
        }

        if (bandejaPanel != null) {
            // Cabecera (30) + márgenes (22) + separación (8) + filas de etiquetas
            int altoContenido = (filas == 0) ? 20 : filas * ALTO_ETIQUETA + (filas - 1) * 8;
            bandejaPanel.setPreferredSize(new Dimension(750, 30 + 22 + 8 + altoContenido));
            bandejaPanel.revalidate();
        }
        bandejaEnTuBol.revalidate();
        bandejaEnTuBol.repaint();
    }

    /**
     * Crea la etiqueta de un ingrediente del bol para la bandeja: nombre (hasta 2 líneas), gramos
     * y un botón redondo para quitarlo.
     *
     * @param lb línea del bol (ingrediente y gramos)
     * @return etiqueta del ingrediente
     */
    private JPanel crearEtiquetaIngredienteBol(LineaBol lb) {
        UITheme.RoundedPanel etiqueta = new UITheme.RoundedPanel(14, UITheme.getBgSageSoft(), UITheme.getBorderSubtle(), true);
        etiqueta.setLayout(new BorderLayout(8, 0));
        etiqueta.setBorder(BorderFactory.createEmptyBorder(4, 12, 4, 8));
        etiqueta.setPreferredSize(new Dimension(150, ALTO_ETIQUETA));
        String nombre = lb.getIngrediente().getNombre();
        etiqueta.setToolTipText(nombre + " · " + lb.getCantidadGramos() + " g");

        JPanel textos = new JPanel();
        textos.setLayout(new BoxLayout(textos, BoxLayout.Y_AXIS));
        textos.setOpaque(false);

        // El nombre puede ocupar 2 líneas; si es muy largo se corta con "..." y se ve entero en el tooltip
        JLabel lblNombre = new JLabel("<html><div style='line-height:1.0'>" + nombre + "</div></html>");
        lblNombre.setFont(UITheme.FONT_SMALL_BOLD);
        lblNombre.setForeground(UITheme.getTextPrimary());
        lblNombre.setAlignmentX(Component.LEFT_ALIGNMENT);
        textos.add(Box.createVerticalGlue());
        textos.add(lblNombre);

        JLabel lblGramos = new JLabel(lb.getCantidadGramos() + " g");
        lblGramos.setFont(UITheme.FONT_SMALL);
        lblGramos.setForeground(UITheme.getBrandPrimary());
        lblGramos.setAlignmentX(Component.LEFT_ALIGNMENT);
        textos.add(lblGramos);
        textos.add(Box.createVerticalGlue());
        etiqueta.add(textos, BorderLayout.CENTER);

        // Botón eliminar: círculo rojo suave con papelera, bien visible y fácil de pulsar
        JButton btnQuitar = new JButton(UITheme.createTrashIcon(14, UITheme.getAlertErrFg())) {
            /**
             * Pinta el círculo de fondo del botón (rojo suave; rojo intenso al pasar el ratón) y encima la papelera.
             *
             * @param g contexto gráfico de Swing
             */
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(getModel().isRollover() ? UITheme.getAlertErrFg() : UITheme.getAlertErrBg());
                g2.fillOval(0, 0, getWidth() - 1, getHeight() - 1);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        btnQuitar.setRolloverIcon(UITheme.createTrashIcon(14, Color.WHITE));
        btnQuitar.setPreferredSize(new Dimension(32, 32));
        btnQuitar.setBorderPainted(false);
        btnQuitar.setContentAreaFilled(false);
        btnQuitar.setFocusPainted(false);
        btnQuitar.setRolloverEnabled(true);
        btnQuitar.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnQuitar.setToolTipText("Quitar " + nombre);
        btnQuitar.addActionListener(e -> {
            bolBuilderController.eliminarIngrediente(lb.getIngrediente());
            pesajesTemporales.remove(lb.getIngrediente().getIdIngrediente());
            actualizarMetricasEnVivo();
            cargarIngredientesCategoria();
        });

        JPanel contBoton = new JPanel(new GridBagLayout());
        contBoton.setOpaque(false);
        contBoton.add(btnQuitar);
        etiqueta.add(contBoton, BorderLayout.EAST);
        return etiqueta;
    }

    /**
     * Vacía el bol de golpe (botón "Eliminar todo"), tras pedir confirmación.
     * Empieza un bol nuevo y olvida los gramos elegidos en las tarjetas.
     */
    private void eliminarTodosLosIngredientes() {
        if (bolBuilderController.getCantidadIngredientesActuales() == 0) return;
        boolean confirmado = UITheme.mostrarConfirmacion(this,
                "¿Quieres quitar todos los ingredientes de tu bol y empezar de cero?",
                "Eliminar todo", true);
        if (!confirmado) return;
        bolBuilderController.iniciarNuevoBol();
        pesajesTemporales.clear();
        actualizarMetricasEnVivo();
        cargarIngredientesCategoria();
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
        avisoVolumenVisible = false;
        timerAlerta = new Timer(3000, e -> {
            if (bannerAlerta == null) return;
            if (bolBuilderController.superaUmbralVolumenElevado()) {
                // Al acabar el aviso temporal, si el bol sigue pasado, se vuelve a mostrar el de volumen
                mostrarAlerta("Aviso: Volumen o calorías muy elevados (>1000g o >1500 kcal).", false);
                avisoVolumenVisible = true;
            } else {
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

        try {
            kioscoController.agregarBolAComanda(bolBuilderController.getBolEnCurso());
        } catch (IllegalStateException | IllegalArgumentException ex) {
            // Stock insuficiente para el total de la comanda (DEF-01): se avisa y el bol se conserva
            UITheme.mostrarMensaje(this, ex.getMessage(), "Stock insuficiente", JOptionPane.WARNING_MESSAGE);
            return;
        }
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
