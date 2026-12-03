package com.eatfit.view;

import com.eatfit.controller.KioscoController;
import com.eatfit.model.PlatoFijo;

import javax.swing.*;
import java.awt.*;
import java.util.List;

/**
 * Pantalla interactiva del Asistente Nutricional con IA (P05 / CU-04).
 * Integra chat en lenguaje natural con Gemini 2.5 Flash de forma asíncrona (SwingWorker),
 * soporte de modo degradado (RNF-09) y columna derecha con sugerencias del menú listas para añadir.
 */
public class P05AsistenteIAPanel extends JPanel {

    private final MainFrame mainFrame;
    private final KioscoController kioscoController;

    private JPanel chatHistoryPanel;
    private JScrollPane scrollChat;
    private JTextField txtEntrada;
    private UITheme.RoundedButton btnEnviar;
    private JPanel panelSugerenciasMenu;

    /**
     * Crea la pantalla P05 (asistente nutricional con IA).
     *
     * @param mainFrame        ventana principal, para navegar
     * @param kioscoController controlador del kiosco (consulta a la IA y carta)
     */
    public P05AsistenteIAPanel(MainFrame mainFrame, KioscoController kioscoController) {
        this.mainFrame = mainFrame;
        this.kioscoController = kioscoController;
        setLayout(new BorderLayout());
        setOpaque(false);

        initUI();
        UITheme.addThemeChangeListener(this::refrescarTema);
    }

    /**
     * Construye la pantalla: el chat con la caja de texto y el botón enviar, y la columna de sugerencias de la carta.
     */
    private void initUI() {
        removeAll();
        setBorder(BorderFactory.createEmptyBorder(16, 28, 16, 28));

        JPanel split = new JPanel(new BorderLayout(24, 0));
        split.setOpaque(false);

        // ==========================================
        // 1. Columna Izquierda: Chat Interactivo
        // ==========================================
        UITheme.RoundedPanel chatCard = new UITheme.RoundedPanel(20, UITheme.getBgSurface());
        chatCard.setLayout(new BorderLayout(0, 12));
        chatCard.setBorder(BorderFactory.createEmptyBorder(20, 20, 16, 20));

        // Cabecera del chat
        JPanel headerChat = new JPanel(new BorderLayout());
        headerChat.setOpaque(false);

        JPanel titBox = new JPanel();
        titBox.setLayout(new BoxLayout(titBox, BoxLayout.Y_AXIS));
        titBox.setOpaque(false);

        JLabel lblTit = new JLabel("Asistente Nutricional con IA");
        lblTit.setFont(UITheme.FONT_TITLE_MD);
        lblTit.setForeground(UITheme.getTextPrimary());
        titBox.add(lblTit);

        JLabel lblSub = new JLabel("Conectado con Google Gemini 2.5 Flash · Conoce nuestra carta real al detalle");
        lblSub.setFont(UITheme.FONT_SMALL);
        lblSub.setForeground(UITheme.getTextSecondary());
        titBox.add(lblSub);
        headerChat.add(titBox, BorderLayout.WEST);

        chatCard.add(headerChat, BorderLayout.NORTH);

        // Centro: Historial de mensajes (Scroll)
        chatHistoryPanel = new JPanel();
        chatHistoryPanel.setLayout(new BoxLayout(chatHistoryPanel, BoxLayout.Y_AXIS));
        chatHistoryPanel.setOpaque(false);

        scrollChat = new JScrollPane(chatHistoryPanel);
        scrollChat.setOpaque(false);
        scrollChat.getViewport().setOpaque(false);
        scrollChat.setBorder(BorderFactory.createLineBorder(UITheme.getBorderSubtle(), 1, true));
        scrollChat.getVerticalScrollBar().setUnitIncrement(16);
        chatCard.add(scrollChat, BorderLayout.CENTER);

        // Zona inferior: Pills de atajos + Barra de entrada
        JPanel bottomChat = new JPanel(new BorderLayout(0, 10));
        bottomChat.setOpaque(false);

        // Atajos rápidos
        // Atajos de preguntas frecuentes: botones del mismo tamaño y estilo que el resto de la app
        JPanel pillsRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        pillsRow.setOpaque(false);

        JLabel lblPrueba = new JLabel("Prueba a preguntar:");
        lblPrueba.setFont(UITheme.FONT_SMALL_BOLD);
        lblPrueba.setForeground(UITheme.getTextSecondary());
        pillsRow.add(lblPrueba);

        String[] atajos = {
                "Bol alto en proteína (<600 kcal)",
                "Opciones bajas en carbohidratos",
                "Platos aptos para celíacos"
        };
        for (String atajo : atajos) {
            UITheme.RoundedButton btnPill = new UITheme.RoundedButton(atajo,
                    UITheme.createChipAiIcon(16, UITheme.getAlertOkFg()),
                    UITheme.RoundedButton.ButtonStyle.SECONDARY, 18);
            btnPill.setFont(UITheme.FONT_SMALL_BOLD.deriveFont(13f));
            btnPill.setIconTextGap(8);
            Dimension pref = btnPill.getPreferredSize();
            btnPill.setPreferredSize(new Dimension(pref.width + 24, 38));
            btnPill.setToolTipText("Preguntar: " + atajo);
            btnPill.addActionListener(e -> enviarPregunta(atajo));
            pillsRow.add(btnPill);
        }
        bottomChat.add(pillsRow, BorderLayout.NORTH);

        // Campo de texto y botón enviar
        JPanel inputRow = new JPanel(new BorderLayout(10, 0));
        inputRow.setOpaque(false);

        // Caja de texto con un texto de ayuda gris mientras está vacía
        txtEntrada = new JTextField() {
            /**
             * Pinta la caja y, si está vacía, el texto de ayuda en gris.
             *
             * @param g contexto gráfico de Swing
             */
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                if (getText().isEmpty()) {
                    Graphics2D g2 = (Graphics2D) g.create();
                    g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
                    g2.setColor(UITheme.getTextMuted());
                    g2.setFont(getFont());
                    Insets in = getInsets();
                    FontMetrics fm = g2.getFontMetrics();
                    int y = (getHeight() - fm.getHeight()) / 2 + fm.getAscent();
                    g2.drawString("Escribe tu pregunta (por ejemplo: ¿qué plato tiene más proteína?)", in.left, y);
                    g2.dispose();
                }
            }
        };
        txtEntrada.setFont(UITheme.FONT_BODY);
        UITheme.estilizarCampoTexto(txtEntrada);
        txtEntrada.setPreferredSize(new Dimension(500, 42));
        txtEntrada.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(UITheme.getBorderSubtle(), 1, true),
                BorderFactory.createEmptyBorder(8, 12, 8, 12)
        ));
        txtEntrada.addActionListener(e -> enviarPregunta(txtEntrada.getText()));
        inputRow.add(txtEntrada, BorderLayout.CENTER);

        // Icono de avión de papel dibujado a mano (el carácter "➤" salía como un cuadrado en Windows)
        btnEnviar = new UITheme.RoundedButton("Enviar", UITheme.createSendIcon(16, Color.WHITE),
                UITheme.RoundedButton.ButtonStyle.PRIMARY, 16);
        btnEnviar.setFont(UITheme.FONT_BODY_BOLD);
        btnEnviar.setHorizontalTextPosition(SwingConstants.LEFT);
        btnEnviar.setIconTextGap(10);
        btnEnviar.setPreferredSize(new Dimension(130, 42));
        btnEnviar.addActionListener(e -> enviarPregunta(txtEntrada.getText()));
        inputRow.add(btnEnviar, BorderLayout.EAST);

        bottomChat.add(inputRow, BorderLayout.SOUTH);
        chatCard.add(bottomChat, BorderLayout.SOUTH);

        split.add(chatCard, BorderLayout.CENTER);

        // ==========================================
        // 2. Columna Derecha: Sugerencias del Menú
        // ==========================================
        UITheme.RoundedPanel sugCard = new UITheme.RoundedPanel(20, UITheme.getBgSurface());
        sugCard.setPreferredSize(new Dimension(380, 560));
        sugCard.setLayout(new BorderLayout(0, 14));
        sugCard.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JPanel sugHeader = new JPanel();
        sugHeader.setLayout(new BoxLayout(sugHeader, BoxLayout.Y_AXIS));
        sugHeader.setOpaque(false);

        JLabel lblTitSug = new JLabel("Sugerencias del menú");
        lblTitSug.setFont(UITheme.FONT_TITLE_MD);
        lblTitSug.setForeground(UITheme.getTextPrimary());
        sugHeader.add(lblTitSug);

        JLabel lblSubSug = new JLabel("Platos que puedes añadir directamente a tu comanda:");
        lblSubSug.setFont(UITheme.FONT_SMALL);
        lblSubSug.setForeground(UITheme.getTextSecondary());
        sugHeader.add(lblSubSug);
        sugCard.add(sugHeader, BorderLayout.NORTH);

        panelSugerenciasMenu = new JPanel();
        panelSugerenciasMenu.setLayout(new BoxLayout(panelSugerenciasMenu, BoxLayout.Y_AXIS));
        panelSugerenciasMenu.setOpaque(false);

        JScrollPane scrollSug = new JScrollPane(panelSugerenciasMenu);
        scrollSug.setOpaque(false);
        scrollSug.getViewport().setOpaque(false);
        scrollSug.setBorder(null);
        scrollSug.getVerticalScrollBar().setUnitIncrement(14);
        sugCard.add(scrollSug, BorderLayout.CENTER);

        UITheme.RoundedButton btnVerCarta = new UITheme.RoundedButton("Ver Carta Completa  →", UITheme.RoundedButton.ButtonStyle.SECONDARY, 16);
        btnVerCarta.addActionListener(e -> mainFrame.mostrarPantalla("P03"));
        sugCard.add(btnVerCarta, BorderLayout.SOUTH);

        split.add(sugCard, BorderLayout.EAST);
        add(split, BorderLayout.CENTER);

        // Mensaje inicial de bienvenida del bot
        agregarBurbujaMensaje(false, "¡Hola! Soy tu Asistente Nutricional de EatFit. ¿En qué objetivo estás enfocado hoy? (ganancia muscular, definición, opciones sin gluten o sugerencias calóricas).");
        cargarSugerenciasMenu();
    }

    /**
     * Envía la pregunta del cliente a Gemini sin congelar la pantalla:
     * <ol>
     * <li>Pinta la burbuja del cliente y una burbuja de espera, y desactiva el botón enviar.</li>
     * <li>Lanza la consulta en segundo plano con un {@code SwingWorker}.</li>
     * <li>Al terminar, cambia la burbuja de espera por la respuesta y reactiva el botón.</li>
     * </ol>
     *
     * @param texto pregunta escrita; si está vacía no hace nada
     */
    private void enviarPregunta(String texto) {
        if (texto == null || texto.trim().isEmpty()) return;
        String pregunta = texto.trim();
        txtEntrada.setText("");

        // Mostrar burbuja del cliente
        agregarBurbujaMensaje(true, pregunta);

        // Indicador de "Escribiendo..."
        final JPanel bubbleLoading = agregarBurbujaMensaje(false, "Analizando catálogo nutricional con Gemini...");
        btnEnviar.setEnabled(false);

        // Llamada asíncrona a través de SwingWorker (RNF-09)
        SwingWorker<String, Void> worker = new SwingWorker<>() {
            /**
             * Consulta a la IA en un hilo aparte (no bloquea la interfaz).
             *
             * @return respuesta del asistente o mensaje del modo degradado
             */
            @Override
            protected String doInBackground() {
                return kioscoController.consultarAsistenteIA(pregunta);
            }

            /**
             * Se ejecuta en el hilo de Swing al acabar: quita la burbuja de carga y muestra la respuesta (o un mensaje de error).
             */
            @Override
            protected void done() {
                try {
                    String respuesta = get();
                    chatHistoryPanel.remove(bubbleLoading);
                    agregarBurbujaMensaje(false, respuesta);
                } catch (Exception e) {
                    chatHistoryPanel.remove(bubbleLoading);
                    agregarBurbujaMensaje(false, "El servicio de IA no ha respondido. Consulta nuestra carta normalmente.");
                } finally {
                    btnEnviar.setEnabled(true);
                    scrollAlFinal();
                }
            }
        };
        worker.execute();
    }

    /**
     * Añade una burbuja al chat: a la derecha si es del cliente, a la izquierda si es del asistente.
     *
     * @param esUsuario {@code true} si la escribe el cliente
     * @param texto     texto del mensaje
     * @return la burbuja añadida (sirve para quitar la de carga después)
     */
    private JPanel agregarBurbujaMensaje(boolean esUsuario, String texto) {
        JPanel wrapper = new JPanel(new FlowLayout(esUsuario ? FlowLayout.RIGHT : FlowLayout.LEFT, 10, 6));
        wrapper.setOpaque(false);
        wrapper.setMaximumSize(new Dimension(800, 500));

        Color bg = esUsuario ? UITheme.getBgSageSoft() : UITheme.getBgSurfaceAlt();
        Color fg = UITheme.getTextPrimary();

        UITheme.RoundedPanel bubble = new UITheme.RoundedPanel(16, bg);
        bubble.setLayout(new BorderLayout());
        bubble.setBorder(BorderFactory.createEmptyBorder(10, 14, 10, 14));

        JLabel lbl = new JLabel("<html><div style='width: 380px;'>" + texto.replace("\n", "<br>") + "</div></html>");
        lbl.setFont(UITheme.FONT_BODY);
        lbl.setForeground(fg);
        bubble.add(lbl, BorderLayout.CENTER);

        wrapper.add(bubble);
        chatHistoryPanel.add(wrapper);
        chatHistoryPanel.add(Box.createVerticalStrut(6));
        chatHistoryPanel.revalidate();
        scrollAlFinal();
        return wrapper;
    }

    /**
     * Rellena la columna de sugerencias con los platos de la carta que se pueden pedir ahora (activos y con stock).
     */
    private void cargarSugerenciasMenu() {
        panelSugerenciasMenu.removeAll();
        List<PlatoFijo> platos = kioscoController.obtenerCartaPlatosFijos();

        for (PlatoFijo p : platos) {
            // Solo se sugieren platos que se pueden pedir (activos y con stock de todos sus ingredientes)
            if (p.isDisponibleParaPedir()) {
                panelSugerenciasMenu.add(crearMiniTarjetaSugerencia(p));
                panelSugerenciasMenu.add(Box.createVerticalStrut(10));
            }
        }
        panelSugerenciasMenu.revalidate();
        panelSugerenciasMenu.repaint();
    }

    /**
     * Crea una tarjeta pequeña de plato sugerido con nombre, calorías, precio y botón para añadirlo.
     *
     * @param plato plato sugerido
     * @return tarjeta del plato
     */
    private JPanel crearMiniTarjetaSugerencia(PlatoFijo plato) {
        UITheme.RoundedPanel card = new UITheme.RoundedPanel(14, UITheme.getBgSurfaceAlt());
        card.setLayout(new BorderLayout(8, 0));
        card.setBorder(BorderFactory.createEmptyBorder(10, 12, 10, 12));
        card.setMaximumSize(new Dimension(340, 75));

        JPanel info = new JPanel();
        info.setLayout(new BoxLayout(info, BoxLayout.Y_AXIS));
        info.setOpaque(false);

        JLabel lblNom = new JLabel(plato.getNombre());
        lblNom.setFont(UITheme.FONT_BODY_BOLD);
        lblNom.setForeground(UITheme.getTextPrimary());
        info.add(lblNom);

        JLabel lblSub = new JLabel(String.format("%.2f € · %.0f kcal · P: %.0fg",
                plato.getPrecioBase(), plato.getCaloriasTotales(), plato.getProteinasTotales()));
        lblSub.setFont(UITheme.FONT_MICRO);
        lblSub.setForeground(UITheme.getTextSecondary());
        info.add(lblSub);

        card.add(info, BorderLayout.CENTER);

        UITheme.RoundedButton btnAdd = new UITheme.RoundedButton("+", UITheme.RoundedButton.ButtonStyle.PRIMARY, 12);
        btnAdd.setPreferredSize(new Dimension(36, 36));
        btnAdd.setFont(new Font("Segoe UI", Font.BOLD, 16));
        btnAdd.addActionListener(e -> {
            try {
                kioscoController.agregarPlatoFijoAComanda(plato);
                mainFrame.actualizarBarraSuperior();
                UITheme.mostrarMensaje(this, "¡" + plato.getNombre() + " añadido a tu comanda!", "Añadido", JOptionPane.INFORMATION_MESSAGE);
            } catch (Exception ex) {
                UITheme.mostrarMensaje(this, ex.getMessage(), "Aviso", JOptionPane.WARNING_MESSAGE);
            }
        });
        card.add(btnAdd, BorderLayout.EAST);

        return card;
    }

    /** Baja el chat hasta el último mensaje. */
    private void scrollAlFinal() {
        SwingUtilities.invokeLater(() -> {
            if (scrollChat != null && scrollChat.getVerticalScrollBar() != null) {
                scrollChat.getVerticalScrollBar().setValue(scrollChat.getVerticalScrollBar().getMaximum());
            }
        });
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
