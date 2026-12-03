package com.eatfit.view;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Sistema de Diseño centralizado para EatFit Restaurant.
 * Gestiona la paleta de colores para Modo Claro y Modo Oscuro (Forest Night),
 * tipografías, componentes redondeados y renderizado vectorial Graphics2D sin emojis Unicode.
 */
public final class UITheme {

    /** Indica si está activo el modo oscuro. */
    private static boolean darkMode = false;
    /** Acciones a ejecutar cuando cambia el tema (cada pantalla registra su {@code refrescarTema}). */
    private static final List<Runnable> THEME_LISTENERS = new ArrayList<>();

    // Paleta Modo Claro
    /** Modo claro: fondo general de las pantallas. */
    public static final Color CL_BG_CANVAS = Color.decode("#F8F7F2");
    /** Modo claro: fondo de tarjetas y paneles. */
    public static final Color CL_BG_SURFACE = Color.decode("#FFFFFF");
    /** Modo claro: fondo alternativo (campos de texto, filas alternas de tablas). */
    public static final Color CL_BG_SURFACE_ALT = Color.decode("#F1EFE8");
    /** Modo claro: verde salvia suave para resaltar elementos seleccionados. */
    public static final Color CL_BG_SAGE_SOFT = Color.decode("#E8EFE6");
    /** Modo claro: verde principal de la marca (botones principales, barra lateral). */
    public static final Color CL_BRAND_PRIMARY = Color.decode("#1B4332");
    /** Modo claro: verde de la marca al pasar el ratón por encima. */
    public static final Color CL_BRAND_HOVER = Color.decode("#2D5A43");
    /** Modo claro: verde lima de acento (botones destacados). */
    public static final Color CL_ACCENT_LIME = Color.decode("#DDF093");
    /** Modo claro: texto sobre el verde lima. */
    public static final Color CL_ACCENT_LIME_TEXT = Color.decode("#1B4332");
    /** Modo claro: texto principal. */
    public static final Color CL_TEXT_PRIMARY = Color.decode("#1C2520");
    /** Modo claro: texto secundario. */
    public static final Color CL_TEXT_SECONDARY = Color.decode("#636E68");
    /** Modo claro: texto apagado (ayudas, textos desactivados). */
    public static final Color CL_TEXT_MUTED = Color.decode("#8E9892");
    /** Modo claro: bordes finos de tarjetas y campos. */
    public static final Color CL_BORDER_SUBTLE = Color.decode("#E4E2DA");
    /** Modo claro: color de las proteínas en barras y etiquetas. */
    public static final Color CL_MACRO_PROTEIN = Color.decode("#1E4632");
    /** Modo claro: color de los carbohidratos en barras y etiquetas. */
    public static final Color CL_MACRO_CARBS = Color.decode("#D9822B");
    /** Modo claro: color de las grasas en barras y etiquetas. */
    public static final Color CL_MACRO_FATS = Color.decode("#9FB846");
    /** Modo claro: fondo de los avisos (advertencia). */
    public static final Color CL_ALERT_WARN_BG = Color.decode("#FDF1DF");
    /** Modo claro: texto e icono de los avisos (advertencia). */
    public static final Color CL_ALERT_WARN_FG = Color.decode("#9A5B13");
    /** Modo claro: fondo de los errores. */
    public static final Color CL_ALERT_ERR_BG = Color.decode("#FCECE8");
    /** Modo claro: texto e icono de los errores. */
    public static final Color CL_ALERT_ERR_FG = Color.decode("#B83A24");
    /** Modo claro: fondo de los mensajes de éxito. */
    public static final Color CL_ALERT_OK_BG = Color.decode("#E6F2EA");
    /** Modo claro: texto e icono de los mensajes de éxito. */
    public static final Color CL_ALERT_OK_FG = Color.decode("#1E6B3B");

    // Paleta Modo Oscuro (Negro / Gris Carbón elegante con acento esmeralda oscuro)
    /** Modo oscuro: fondo general de las pantallas. */
    public static final Color DK_BG_CANVAS = Color.decode("#121212");
    /** Modo oscuro: fondo de tarjetas y paneles. */
    public static final Color DK_BG_SURFACE = Color.decode("#1E1E1E");
    /** Modo oscuro: fondo alternativo (campos de texto, filas alternas de tablas). */
    public static final Color DK_BG_SURFACE_ALT = Color.decode("#282828");
    /** Modo oscuro: verde salvia suave para resaltar elementos seleccionados. */
    public static final Color DK_BG_SAGE_SOFT = Color.decode("#1A2E23");
    /** Modo oscuro: verde principal de la marca (botones principales, barra lateral). */
    public static final Color DK_BRAND_PRIMARY = Color.decode("#2E7D5B");
    /** Modo oscuro: verde de la marca al pasar el ratón por encima. */
    public static final Color DK_BRAND_HOVER = Color.decode("#3A966E");
    /** Modo oscuro: verde lima de acento (botones destacados). */
    public static final Color DK_ACCENT_LIME = Color.decode("#DDF093");
    /** Modo oscuro: texto sobre el verde lima. */
    public static final Color DK_ACCENT_LIME_TEXT = Color.decode("#121212");
    /** Modo oscuro: texto principal. */
    public static final Color DK_TEXT_PRIMARY = Color.decode("#F2F2F2");
    /** Modo oscuro: texto secundario. */
    public static final Color DK_TEXT_SECONDARY = Color.decode("#B0B0B0");
    /** Modo oscuro: texto apagado (ayudas, textos desactivados). */
    public static final Color DK_TEXT_MUTED = Color.decode("#7A7A7A");
    /** Modo oscuro: bordes finos de tarjetas y campos. */
    public static final Color DK_BORDER_SUBTLE = Color.decode("#333333");
    /** Modo oscuro: color de las proteínas en barras y etiquetas. */
    public static final Color DK_MACRO_PROTEIN = Color.decode("#4CAF7D");
    /** Modo oscuro: color de los carbohidratos en barras y etiquetas. */
    public static final Color DK_MACRO_CARBS = Color.decode("#F09D46");
    /** Modo oscuro: color de las grasas en barras y etiquetas. */
    public static final Color DK_MACRO_FATS = Color.decode("#BDD658");
    /** Modo oscuro: fondo de los avisos (advertencia). */
    public static final Color DK_ALERT_WARN_BG = Color.decode("#2E2314");
    /** Modo oscuro: texto e icono de los avisos (advertencia). */
    public static final Color DK_ALERT_WARN_FG = Color.decode("#F5B96B");
    /** Modo oscuro: fondo de los errores. */
    public static final Color DK_ALERT_ERR_BG = Color.decode("#301A17");
    /** Modo oscuro: texto e icono de los errores. */
    public static final Color DK_ALERT_ERR_FG = Color.decode("#F28472");
    /** Modo oscuro: fondo de los mensajes de éxito. */
    public static final Color DK_ALERT_OK_BG = Color.decode("#172E22");
    /** Modo oscuro: texto e icono de los mensajes de éxito. */
    public static final Color DK_ALERT_OK_FG = Color.decode("#68D391");

    // Tipografías
    /** Fuente de títulos muy grandes (32 px, negrita). */
    public static final Font FONT_TITLE_XL = new Font("Segoe UI", Font.BOLD, 32);
    /** Fuente de títulos grandes (22 px, negrita). */
    public static final Font FONT_TITLE_LG = new Font("Segoe UI", Font.BOLD, 22);
    /** Fuente de títulos medianos (17 px, negrita). */
    public static final Font FONT_TITLE_MD = new Font("Segoe UI", Font.BOLD, 17);
    /** Fuente de texto normal en negrita (14 px). */
    public static final Font FONT_BODY_BOLD = new Font("Segoe UI", Font.BOLD, 14);
    /** Fuente de texto normal (14 px). */
    public static final Font FONT_BODY = new Font("Segoe UI", Font.PLAIN, 14);
    /** Fuente pequeña en negrita (12 px). */
    public static final Font FONT_SMALL_BOLD = new Font("Segoe UI", Font.BOLD, 12);
    /** Fuente pequeña (12 px). */
    public static final Font FONT_SMALL = new Font("Segoe UI", Font.PLAIN, 12);
    /** Fuente muy pequeña para etiquetas (10 px). */
    public static final Font FONT_MICRO = new Font("Segoe UI", Font.PLAIN, 10);

    /** Constructor privado: clase de utilidad con métodos estáticos, no se instancia. */
    private UITheme() {}

    /** @return {@code true} si está activo el modo oscuro */
    public static boolean isDarkMode() {
        return darkMode;
    }

    /**
     * Activa o desactiva el modo oscuro. Si cambia, actualiza los colores de Swing y avisa a todas las pantallas.
     *
     * @param dark {@code true} para modo oscuro
     */
    public static void setDarkMode(boolean dark) {
        if (darkMode != dark) {
            darkMode = dark;
            actualizarUIManager();
            notificarCambioTema();
        }
    }

    /**
     * Ajusta los colores por defecto de Swing ({@code UIManager}) al tema actual, para que los diálogos estándar también cambien de color.
     */
    public static void actualizarUIManager() {
        UIManager.put("OptionPane.background", getBgSurface());
        UIManager.put("Panel.background", getBgSurface());
        UIManager.put("OptionPane.messageForeground", getTextPrimary());
    }

    /**
     * Aplica el estilo del tema a un campo de texto (fondo, texto, cursor y borde).
     *
     * @param campo campo a estilizar; si es {@code null} no hace nada
     */
    public static void estilizarCampoTexto(javax.swing.text.JTextComponent campo) {
        if (campo == null) return;
        campo.setBackground(getBgSurfaceAlt());
        campo.setForeground(getTextPrimary());
        campo.setCaretColor(getTextPrimary());
    }

    /**
     * Aplica el estilo del tema a un selector numérico ({@code JSpinner}), con flechas propias dibujadas a mano.
     *
     * @param spinner selector a estilizar; si es {@code null} no hace nada
     */
    public static void estilizarSpinner(JSpinner spinner) {
        if (spinner == null) return;
        spinner.setUI(new javax.swing.plaf.basic.BasicSpinnerUI() {
            /**
             * Crea la flecha de subir del selector numérico.
             *
             * @return botón de flecha hacia arriba
             */
            @Override
            protected Component createNextButton() {
                JButton btn = crearBotonFlechaSpinner("▲");
                installNextButtonListeners(btn);
                return btn;
            }

            /**
             * Crea la flecha de bajar del selector numérico.
             *
             * @return botón de flecha hacia abajo
             */
            @Override
            protected Component createPreviousButton() {
                JButton btn = crearBotonFlechaSpinner("▼");
                installPreviousButtonListeners(btn);
                return btn;
            }
        });
        spinner.setBackground(getBgSurfaceAlt());
        spinner.setForeground(getTextPrimary());
        spinner.setBorder(BorderFactory.createLineBorder(getBorderSubtle(), 1));
        JComponent ed = spinner.getEditor();
        if (ed instanceof JSpinner.DefaultEditor defEd) {
            estilizarCampoTexto(defEd.getTextField());
            defEd.getTextField().setDisabledTextColor(getTextMuted());
            defEd.getTextField().setBorder(BorderFactory.createEmptyBorder(2, 4, 2, 4));
        }
    }

    /**
     * Crea un botón de flecha (▲ o ▼) pintado a mano para spinners y desplegables.
     *
     * @param simbolo "▲" o "▼"
     * @return botón de flecha
     */
    private static JButton crearBotonFlechaSpinner(String simbolo) {
        boolean esArriba = "▲".equals(simbolo);
        JButton btn = new JButton(simbolo) {
            /**
             * Pinta el componente a mano con Graphics2D (fondo, formas redondeadas o logo) usando los colores del tema actual.
             *
             * @param g contexto gráfico de Swing
             */
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                Color bg = !isEnabled()
                        ? getBgSurface()
                        : (getModel().isRollover() ? getBorderSubtle() : getBgSurfaceAlt());
                g2.setColor(bg);
                g2.fillRect(0, 0, getWidth(), getHeight());

                // Borde sutil izquierdo y divisor horizontal
                g2.setColor(getBorderSubtle());
                g2.drawLine(0, 0, 0, getHeight());
                if (esArriba) {
                    g2.drawLine(0, getHeight() - 1, getWidth(), getHeight() - 1);
                }

                // Triángulo vectorial centrado
                g2.setColor(isEnabled() ? getTextPrimary() : getTextMuted());
                float cx = getWidth() / 2f;
                float cy = getHeight() / 2f;
                float hw = 3.5f;
                float hh = 2.5f;

                Path2D.Float tri = new Path2D.Float();
                if (esArriba) {
                    tri.moveTo(cx, cy - hh);
                    tri.lineTo(cx - hw, cy + hh);
                    tri.lineTo(cx + hw, cy + hh);
                } else {
                    tri.moveTo(cx - hw, cy - hh);
                    tri.lineTo(cx + hw, cy - hh);
                    tri.lineTo(cx, cy + hh);
                }
                tri.closePath();
                g2.fill(tri);
                g2.dispose();
            }
        };
        btn.setPreferredSize(new Dimension(22, 17));
        btn.setMargin(new Insets(0, 0, 0, 0));
        btn.setBorderPainted(false);
        btn.setFocusPainted(false);
        btn.setContentAreaFilled(false);
        btn.setOpaque(false);
        btn.setRolloverEnabled(true);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return btn;
    }

    /**
     * Aplica el estilo del tema a un desplegable ({@code JComboBox}): fondo, flecha y lista de opciones.
     *
     * @param combo desplegable a estilizar; si es {@code null} no hace nada
     */
    public static void estilizarCombo(JComboBox<?> combo) {
        if (combo == null) return;
        combo.setUI(new javax.swing.plaf.basic.BasicComboBoxUI() {
            /**
             * Usa la flecha propia del tema en lugar de la de Swing.
             *
             * @return botón de flecha hacia abajo
             */
            @Override
            protected JButton createArrowButton() {
                return crearBotonFlechaSpinner("▼");
            }

            /**
             * Pinta el fondo del valor seleccionado con el color del tema.
             *
             * @param g        contexto gráfico
             * @param bounds   zona a pintar
             * @param hasFocus si el desplegable tiene el foco
             */
            @Override
            public void paintCurrentValueBackground(Graphics g, Rectangle bounds, boolean hasFocus) {
                g.setColor(getBgSurfaceAlt());
                g.fillRect(bounds.x, bounds.y, bounds.width, bounds.height);
            }

            /**
             * Crea la lista desplegable con los colores del tema.
             *
             * @return lista emergente del desplegable
             */
            @Override
            protected javax.swing.plaf.basic.ComboPopup createPopup() {
                javax.swing.plaf.basic.BasicComboPopup popup = new javax.swing.plaf.basic.BasicComboPopup(comboBox);
                JList<?> list = popup.getList();
                list.setBackground(getBgSurfaceAlt());
                list.setForeground(getTextPrimary());
                list.setSelectionBackground(getBrandPrimary());
                list.setSelectionForeground(Color.WHITE);
                popup.setBorder(BorderFactory.createLineBorder(getBorderSubtle(), 1));
                return popup;
            }
        });
        combo.setOpaque(true);
        combo.setBackground(getBgSurfaceAlt());
        combo.setForeground(getTextPrimary());
        combo.setBorder(BorderFactory.createLineBorder(getBorderSubtle(), 1));
        combo.setRenderer(new DefaultListCellRenderer() {
            /**
             * Pinta cada opción de la lista desplegable, resaltando la seleccionada con el verde de la marca.
             *
             * @return etiqueta pintada para esa opción
             */
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index,
                                                          boolean isSelected, boolean cellHasFocus) {
                JLabel lbl = (JLabel) super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                lbl.setOpaque(true);
                lbl.setBorder(BorderFactory.createEmptyBorder(4, 8, 4, 8));
                if (isSelected) {
                    lbl.setBackground(getBrandPrimary());
                    lbl.setForeground(Color.WHITE);
                } else {
                    lbl.setBackground(getBgSurfaceAlt());
                    lbl.setForeground(getTextPrimary());
                }
                return lbl;
            }
        });
    }

    /**
     * Recorre un contenedor y todos sus hijos aplicando los colores del tema actual.
     *
     * @param cont contenedor raíz
     */
    public static void aplicarTemaContenedor(Container cont) {
        if (cont == null) return;
        cont.setBackground(getBgCanvas());
        for (Component comp : cont.getComponents()) {
            if (comp instanceof JPanel p) {
                if (!(p instanceof RoundedPanel)) {
                    p.setBackground(getBgCanvas());
                }
                aplicarTemaContenedor(p);
            } else if (comp instanceof JScrollPane sp) {
                sp.setBackground(getBgSurface());
                sp.getViewport().setBackground(getBgSurface());
                aplicarTemaContenedor(sp.getViewport());
            } else if (comp instanceof JViewport vp) {
                vp.setBackground(getBgSurface());
                aplicarTemaContenedor(vp);
            } else if (comp instanceof JLabel lbl) {
                lbl.setForeground(getTextPrimary());
            } else if (comp instanceof JCheckBox chk) {
                chk.setBackground(getBgCanvas());
                chk.setForeground(getTextPrimary());
            } else if (comp instanceof javax.swing.text.JTextComponent tc) {
                estilizarCampoTexto(tc);
            } else if (comp instanceof JSpinner spn) {
                estilizarSpinner(spn);
            } else if (comp instanceof JComboBox<?> cmb) {
                estilizarCombo(cmb);
            } else if (comp instanceof Container child) {
                aplicarTemaContenedor(child);
            }
        }
    }

    /** Cambia entre modo claro y modo oscuro. */
    public static void toggleDarkMode() {
        setDarkMode(!darkMode);
    }

    /**
     * Registra una acción que se ejecutará cada vez que cambie el tema.
     *
     * @param listener acción a ejecutar (normalmente {@code refrescarTema} de una pantalla)
     */
    public static void addThemeChangeListener(Runnable listener) {
        if (listener != null) {
            THEME_LISTENERS.add(listener);
        }
    }

    /**
     * Ejecuta todas las acciones registradas tras un cambio de tema. Si una falla, sigue con las demás.
     */
    private static void notificarCambioTema() {
        for (Runnable r : new ArrayList<>(THEME_LISTENERS)) {
            try {
                r.run();
            } catch (Exception ex) {
                ex.printStackTrace();
            }
        }
    }

    // Getters dinámicos de colores
    /** @return color de fondo general de las pantallas, según el tema activo */
    public static Color getBgCanvas() { return darkMode ? DK_BG_CANVAS : CL_BG_CANVAS; }
    /** @return color de fondo de tarjetas y paneles, según el tema activo */
    public static Color getBgSurface() { return darkMode ? DK_BG_SURFACE : CL_BG_SURFACE; }
    /**
     * @return color de fondo alternativo (campos de texto, filas alternas de tablas), según el tema activo
     */
    public static Color getBgSurfaceAlt() { return darkMode ? DK_BG_SURFACE_ALT : CL_BG_SURFACE_ALT; }
    /**
     * @return color de verde salvia suave para resaltar elementos seleccionados, según el tema activo
     */
    public static Color getBgSageSoft() { return darkMode ? DK_BG_SAGE_SOFT : CL_BG_SAGE_SOFT; }
    /**
     * @return color de verde principal de la marca (botones principales, barra lateral), según el tema activo
     */
    public static Color getBrandPrimary() { return darkMode ? DK_BRAND_PRIMARY : CL_BRAND_PRIMARY; }
    /** @return color de verde de la marca al pasar el ratón por encima, según el tema activo */
    public static Color getBrandHover() { return darkMode ? DK_BRAND_HOVER : CL_BRAND_HOVER; }
    /** @return color de verde lima de acento (botones destacados), según el tema activo */
    public static Color getAccentLime() { return darkMode ? DK_ACCENT_LIME : CL_ACCENT_LIME; }
    /** @return color de texto sobre el verde lima, según el tema activo */
    public static Color getAccentLimeText() { return darkMode ? DK_ACCENT_LIME_TEXT : CL_ACCENT_LIME_TEXT; }
    /** @return color de texto principal, según el tema activo */
    public static Color getTextPrimary() { return darkMode ? DK_TEXT_PRIMARY : CL_TEXT_PRIMARY; }
    /** @return color de texto secundario, según el tema activo */
    public static Color getTextSecondary() { return darkMode ? DK_TEXT_SECONDARY : CL_TEXT_SECONDARY; }
    /** @return color de texto apagado (ayudas, textos desactivados), según el tema activo */
    public static Color getTextMuted() { return darkMode ? DK_TEXT_MUTED : CL_TEXT_MUTED; }
    /** @return color de bordes finos de tarjetas y campos, según el tema activo */
    public static Color getBorderSubtle() { return darkMode ? DK_BORDER_SUBTLE : CL_BORDER_SUBTLE; }
    /** @return color de color de las proteínas en barras y etiquetas, según el tema activo */
    public static Color getMacroProtein() { return darkMode ? DK_MACRO_PROTEIN : CL_MACRO_PROTEIN; }
    /** @return color de color de los carbohidratos en barras y etiquetas, según el tema activo */
    public static Color getMacroCarbs() { return darkMode ? DK_MACRO_CARBS : CL_MACRO_CARBS; }
    /** @return color de color de las grasas en barras y etiquetas, según el tema activo */
    public static Color getMacroFats() { return darkMode ? DK_MACRO_FATS : CL_MACRO_FATS; }
    /** @return color de fondo de los avisos (advertencia), según el tema activo */
    public static Color getAlertWarnBg() { return darkMode ? DK_ALERT_WARN_BG : CL_ALERT_WARN_BG; }
    /** @return color de texto e icono de los avisos (advertencia), según el tema activo */
    public static Color getAlertWarnFg() { return darkMode ? DK_ALERT_WARN_FG : CL_ALERT_WARN_FG; }
    /** @return color de fondo de los errores, según el tema activo */
    public static Color getAlertErrBg() { return darkMode ? DK_ALERT_ERR_BG : CL_ALERT_ERR_BG; }
    /** @return color de texto e icono de los errores, según el tema activo */
    public static Color getAlertErrFg() { return darkMode ? DK_ALERT_ERR_FG : CL_ALERT_ERR_FG; }
    /** @return color de fondo de los mensajes de éxito, según el tema activo */
    public static Color getAlertOkBg() { return darkMode ? DK_ALERT_OK_BG : CL_ALERT_OK_BG; }
    /** @return color de texto e icono de los mensajes de éxito, según el tema activo */
    public static Color getAlertOkFg() { return darkMode ? DK_ALERT_OK_FG : CL_ALERT_OK_FG; }

    // ========================================================
    // Componentes Gráficos Reutilizables
    // ========================================================

    /**
     * Panel con esquinas redondeadas y borde opcional. Se usa para tarjetas, cajas y diálogos de toda la app.
     */
    public static class RoundedPanel extends JPanel {
        private int cornerRadius;
        private Color customBg;
        private Color customBorder;
        private boolean drawBorder;

        /**
         * Crea un panel redondeado con los colores del tema.
         *
         * @param radius radio de las esquinas en píxeles
         */
        public RoundedPanel(int radius) {
            this(radius, null, null, true);
        }

        /**
         * Crea un panel redondeado con un color de fondo propio.
         *
         * @param radius   radio de las esquinas
         * @param customBg color de fondo ({@code null} usa el del tema)
         */
        public RoundedPanel(int radius, Color customBg) {
            this(radius, customBg, null, true);
        }

        /**
         * Crea un panel redondeado con fondo y borde propios.
         *
         * @param radius       radio de las esquinas
         * @param customBg     color de fondo ({@code null} usa el del tema)
         * @param customBorder color del borde ({@code null} usa el del tema)
         * @param drawBorder   si se dibuja el borde
         */
        public RoundedPanel(int radius, Color customBg, Color customBorder, boolean drawBorder) {
            this.cornerRadius = radius;
            this.customBg = customBg;
            this.customBorder = customBorder;
            this.drawBorder = drawBorder;
            setOpaque(false);
        }

        /**
         * Cambia el color de fondo del panel y lo repinta.
         *
         * @param bg nuevo color de fondo
         */
        public void setCustomBg(Color bg) {
            this.customBg = bg;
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
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            Color bg = (customBg != null) ? customBg : getBgSurface();
            g2.setColor(bg);
            g2.fill(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), cornerRadius, cornerRadius));

            if (drawBorder) {
                Color border = (customBorder != null) ? customBorder : getBorderSubtle();
                g2.setColor(border);
                g2.setStroke(new BasicStroke(1f));
                g2.draw(new RoundRectangle2D.Float(0.5f, 0.5f, getWidth() - 1, getHeight() - 1, cornerRadius, cornerRadius));
            }
            g2.dispose();
        }
    }

    /**
     * Botón con esquinas redondeadas y efecto al pasar el ratón y al pulsar. Su aspecto depende del {@link ButtonStyle}.
     */
    public static class RoundedButton extends JButton {
        /** Estilos de botón: principal, secundario, lima, contorno, peligro (rojo) y pestaña activa. */
        public enum ButtonStyle {
            PRIMARY,
            SECONDARY,
            ACCENT_LIME,
            OUTLINE,
            DANGER,
            TAB_ACTIVE
        }

        private int cornerRadius;
        private ButtonStyle style;
        private boolean hovered = false;
        private boolean pressed = false;

        /**
         * Crea un botón con texto y radio por defecto (16 px).
         *
         * @param text  texto del botón
         * @param style estilo visual
         */
        public RoundedButton(String text, ButtonStyle style) {
            this(text, null, style, 16);
        }

        /**
         * Crea un botón con texto.
         *
         * @param text   texto del botón
         * @param style  estilo visual
         * @param radius radio de las esquinas
         */
        public RoundedButton(String text, ButtonStyle style, int radius) {
            this(text, null, style, radius);
        }

        /**
         * Crea un botón solo con icono.
         *
         * @param icon   icono
         * @param style  estilo visual
         * @param radius radio de las esquinas
         */
        public RoundedButton(Icon icon, ButtonStyle style, int radius) {
            this(null, icon, style, radius);
        }

        /**
         * Crea un botón con texto e icono y registra los efectos de ratón (hover y pulsado).
         *
         * @param text   texto del botón (puede ser {@code null})
         * @param icon   icono (puede ser {@code null})
         * @param style  estilo visual
         * @param radius radio de las esquinas
         */
        public RoundedButton(String text, Icon icon, ButtonStyle style, int radius) {
            super(text, icon);
            this.style = style;
            this.cornerRadius = radius;
            setContentAreaFilled(false);
            setFocusPainted(false);
            setBorderPainted(false);
            setOpaque(false);
            setCursor(new Cursor(Cursor.HAND_CURSOR));
            setFont(FONT_BODY_BOLD);

            addMouseListener(new MouseAdapter() {
                /**
                 * Activa el efecto hover al entrar el ratón.
                 *
                 * @param e evento de ratón
                 */
                @Override
                public void mouseEntered(MouseEvent e) {
                    if (isEnabled()) {
                        hovered = true;
                        repaint();
                    }
                }

                /**
                 * Quita los efectos al salir el ratón.
                 *
                 * @param e evento de ratón
                 */
                @Override
                public void mouseExited(MouseEvent e) {
                    hovered = false;
                    pressed = false;
                    repaint();
                }

                /**
                 * Activa el efecto de pulsado.
                 *
                 * @param e evento de ratón
                 */
                @Override
                public void mousePressed(MouseEvent e) {
                    if (isEnabled()) {
                        pressed = true;
                        repaint();
                    }
                }

                /**
                 * Quita el efecto de pulsado al soltar.
                 *
                 * @param e evento de ratón
                 */
                @Override
                public void mouseReleased(MouseEvent e) {
                    pressed = false;
                    repaint();
                }
            });
        }

        /**
         * Cambia el estilo del botón (por ejemplo, para marcar la pestaña activa) y lo repinta.
         *
         * @param style nuevo estilo
         */
        public void setStyle(ButtonStyle style) {
            this.style = style;
            repaint();
        }

        /**
         * Pinta el componente a mano con Graphics2D (fondo, formas redondeadas o logo) usando los colores del tema actual.
         *
         * @param g contexto gráfico de Swing
         */
        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            Color bg;
            Color fg;
            Color border = null;

            if (!isEnabled()) {
                bg = getBgSurfaceAlt();
                fg = getTextMuted();
                border = getBorderSubtle();
            } else {
                switch (style) {
                    case PRIMARY -> {
                        bg = pressed ? getBrandHover().darker() : (hovered ? getBrandHover() : getBrandPrimary());
                        fg = Color.WHITE;
                    }
                    case ACCENT_LIME -> {
                        bg = pressed ? getAccentLime().darker() : (hovered ? getAccentLime().brighter() : getAccentLime());
                        fg = getAccentLimeText();
                    }
                    case SECONDARY -> {
                        bg = pressed ? getBgSurfaceAlt().darker() : (hovered ? getBgSurfaceAlt() : getBgSurface());
                        fg = getTextPrimary();
                        border = getBorderSubtle();
                    }
                    case OUTLINE -> {
                        bg = hovered ? getBgSageSoft() : new Color(0, 0, 0, 0);
                        fg = getBrandPrimary();
                        border = getBrandPrimary();
                    }
                    case DANGER -> {
                        bg = hovered ? getAlertErrBg().darker() : getAlertErrBg();
                        fg = getAlertErrFg();
                        border = getAlertErrFg();
                    }
                    case TAB_ACTIVE -> {
                        bg = darkMode ? Color.decode("#3D3D3D") : Color.decode("#E2E0D8");
                        fg = getTextPrimary();
                        border = darkMode ? Color.decode("#5E5E5E") : Color.decode("#B8B5AC");
                    }
                    default -> {
                        bg = getBgSurface();
                        fg = getTextPrimary();
                    }
                }
            }

            // Fondo redondeado
            g2.setColor(bg);
            g2.fill(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), cornerRadius, cornerRadius));

            // Borde opcional
            if (border != null) {
                g2.setColor(border);
                g2.setStroke(new BasicStroke(1.2f));
                g2.draw(new RoundRectangle2D.Float(0.6f, 0.6f, getWidth() - 1.2f, getHeight() - 1.2f, cornerRadius, cornerRadius));
            }

            // Renderizado de icono y texto centrados
            Icon icon = getIcon();
            String text = getText();
            FontMetrics fm = g2.getFontMetrics(getFont());

            int iconW = (icon != null) ? icon.getIconWidth() : 0;
            int iconH = (icon != null) ? icon.getIconHeight() : 0;
            int textW = (text != null && !text.isEmpty()) ? fm.stringWidth(text) : 0;
            int gap = (iconW > 0 && textW > 0) ? 8 : 0;
            int totalContentW = iconW + gap + textW;

            int startX = (getWidth() - totalContentW) / 2;

            if (icon != null) {
                int iconY = (getHeight() - iconH) / 2;
                icon.paintIcon(this, g2, startX, iconY);
                startX += iconW + gap;
            }

            if (text != null && !text.isEmpty()) {
                g2.setColor(fg);
                int textY = (getHeight() + fm.getAscent() - fm.getDescent()) / 2;
                g2.drawString(text, startX, textY);
            }

            g2.dispose();
        }
    }

    // ========================================================
    // ICONOS VECTORIALES GRAPHICS2D (Sin emojis Unicode)
    // ========================================================

    /**
     * Icono de sol (modo claro) o luna (modo oscuro) para el botón de cambio de tema.
     *
     * @param size tamaño en píxeles
     * @param dark {@code true} dibuja la luna
     * @return icono
     */
    public static Icon createSunMoonIcon(int size, boolean dark) {
        return new Icon() {
            /**
             * Dibuja el icono con Graphics2D (formas vectoriales, sin imágenes ni emojis).
             *
             * @param c componente que contiene el icono
             * @param g contexto gráfico
             * @param x posición horizontal
             * @param y posición vertical
             */
            @Override
            public void paintIcon(Component c, Graphics g, int x, int y) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                if (dark) {
                    // Sol en modo oscuro para invitar a volver al modo claro
                    g2.setColor(Color.decode("#F5B96B"));
                    int r = size / 2;
                    int cx = x + r;
                    int cy = y + r;
                    g2.fillOval(cx - size / 4, cy - size / 4, size / 2, size / 2);
                    g2.setStroke(new BasicStroke(1.5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                    for (int i = 0; i < 8; i++) {
                        double ang = i * Math.PI / 4;
                        int x1 = (int) (cx + Math.cos(ang) * (r * 0.65));
                        int y1 = (int) (cy + Math.sin(ang) * (r * 0.65));
                        int x2 = (int) (cx + Math.cos(ang) * (r * 0.95));
                        int y2 = (int) (cy + Math.sin(ang) * (r * 0.95));
                        g2.drawLine(x1, y1, x2, y2);
                    }
                } else {
                    // Luna en modo claro
                    g2.setColor(getBrandPrimary());
                    Area moon = new Area(new Ellipse2D.Float(x + 2, y + 2, size - 4, size - 4));
                    Area cut = new Area(new Ellipse2D.Float(x + size / 3, y, size - 4, size - 4));
                    moon.subtract(cut);
                    g2.fill(moon);
                }
                g2.dispose();
            }

            @Override public int getIconWidth() { return size; }
            @Override public int getIconHeight() { return size; }
        };
    }

    /**
     * Icono de candado (acceso de personal).
     *
     * @param size  tamaño en píxeles
     * @param color color ({@code null} usa el del texto)
     * @return icono
     */
    public static Icon createLockIcon(int size, Color color) {
        return new Icon() {
            /**
             * Dibuja el icono con Graphics2D (formas vectoriales, sin imágenes ni emojis).
             *
             * @param c componente que contiene el icono
             * @param g contexto gráfico
             * @param x posición horizontal
             * @param y posición vertical
             */
            @Override
            public void paintIcon(Component c, Graphics g, int x, int y) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(color != null ? color : getTextPrimary());

                int bodyW = (int) (size * 0.8f);
                int bodyH = (int) (size * 0.55f);
                int bx = x + (size - bodyW) / 2;
                int by = y + size - bodyH - 1;

                // Arco de candado
                int shackleW = (int) (size * 0.52f);
                int shackleH = (int) (size * 0.48f);
                int sx = x + (size - shackleW) / 2;
                g2.setStroke(new BasicStroke(size * 0.12f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g2.drawArc(sx, y + 2, shackleW, shackleH, 0, 180);

                // Cuerpo
                g2.fillRoundRect(bx, by, bodyW, bodyH, 4, 4);

                // Ojo de la cerradura
                g2.setColor(getBgSurface());
                g2.fillOval(x + size / 2 - 2, by + bodyH / 3, 4, 4);
                g2.fillRect(x + size / 2 - 1, by + bodyH / 3 + 2, 2, 4);

                g2.dispose();
            }

            @Override public int getIconWidth() { return size; }
            @Override public int getIconHeight() { return size; }
        };
    }

    /**
     * Icono de hoja (alimentación saludable).
     *
     * @param size  tamaño en píxeles
     * @param color color ({@code null} usa el de la marca)
     * @return icono
     */
    public static Icon createLeafIcon(int size, Color color) {
        return new Icon() {
            /**
             * Dibuja el icono con Graphics2D (formas vectoriales, sin imágenes ni emojis).
             *
             * @param c componente que contiene el icono
             * @param g contexto gráfico
             * @param x posición horizontal
             * @param y posición vertical
             */
            @Override
            public void paintIcon(Component c, Graphics g, int x, int y) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(color != null ? color : getBrandPrimary());

                Path2D.Float leaf = new Path2D.Float();
                leaf.moveTo(x + 2, y + size - 2);
                leaf.quadTo(x + 2, y + 2, x + size - 2, y + 2);
                leaf.quadTo(x + size - 2, y + size - 2, x + 2, y + size - 2);
                g2.fill(leaf);

                // Nervio
                g2.setColor(color != null ? color.darker() : getBgCanvas());
                g2.setStroke(new BasicStroke(1.4f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g2.drawLine(x + 3, y + size - 3, x + size - 4, y + 4);

                g2.dispose();
            }

            @Override public int getIconWidth() { return size; }
            @Override public int getIconHeight() { return size; }
        };
    }

    /**
     * Icono de bol (crear bol personalizado).
     *
     * @param size  tamaño en píxeles
     * @param color color ({@code null} usa el de la marca)
     * @return icono
     */
    public static Icon createBowlIcon(int size, Color color) {
        return new Icon() {
            /**
             * Dibuja el icono con Graphics2D (formas vectoriales, sin imágenes ni emojis).
             *
             * @param c componente que contiene el icono
             * @param g contexto gráfico
             * @param x posición horizontal
             * @param y posición vertical
             */
            @Override
            public void paintIcon(Component c, Graphics g, int x, int y) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(color != null ? color : getBrandPrimary());

                // Base del bol
                Path2D.Float bowl = new Path2D.Float();
                bowl.moveTo(x + 2, y + size * 0.45f);
                bowl.quadTo(x + size / 2f, y + size - 1, x + size - 2, y + size * 0.45f);
                bowl.closePath();
                g2.fill(bowl);

                // Ingredientes flotando en la parte superior
                g2.setColor(color != null ? color.brighter() : getMacroProtein());
                g2.fillOval(x + 4, y + (int) (size * 0.28f), (int) (size * 0.35f), (int) (size * 0.25f));
                g2.setColor(getMacroFats());
                g2.fillOval(x + (int) (size * 0.35f), y + (int) (size * 0.22f), (int) (size * 0.4f), (int) (size * 0.28f));
                g2.setColor(getMacroCarbs());
                g2.fillOval(x + (int) (size * 0.58f), y + (int) (size * 0.28f), (int) (size * 0.35f), (int) (size * 0.25f));

                g2.dispose();
            }

            @Override public int getIconWidth() { return size; }
            @Override public int getIconHeight() { return size; }
        };
    }

    /**
     * Icono vectorial de bol saludable (cuenco verde bosque con ingredientes coloridos encima)
     * para las tarjetas de la carta de platos fijos.
     */
    public static Icon crearIconoBolSaludable(int size) {
        return new Icon() {
            /**
             * Dibuja el icono con Graphics2D (formas vectoriales, sin imágenes ni emojis).
             *
             * @param c componente que contiene el icono
             * @param g contexto gráfico
             * @param x posición horizontal
             * @param y posición vertical
             */
            @Override
            public void paintIcon(Component c, Graphics g, int x, int y) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                // Fondo circular suave salvia
                g2.setColor(getBgSageSoft());
                g2.fill(new Ellipse2D.Float(x, y, size, size));

                float cx = x + size / 2f;
                float topY = y + size * 0.46f;
                float bowlW = size * 0.72f;
                float bowlLeft = cx - bowlW / 2f;
                float bowlRight = cx + bowlW / 2f;
                float bottomY = y + size * 0.84f;

                // Ingredientes coloridos asomando por encima del cuenco
                // 1. Base de hojas verdes (espinaca / aguacate)
                g2.setColor(Color.decode("#4CAF7D"));
                g2.fill(new Ellipse2D.Float(cx - size * 0.30f, y + size * 0.25f, size * 0.28f, size * 0.24f));
                g2.setColor(Color.decode("#7CB342"));
                g2.fill(new Ellipse2D.Float(cx + size * 0.04f, y + size * 0.24f, size * 0.26f, size * 0.23f));

                // 2. Proteína / Salmón / Tomate coral
                g2.setColor(Color.decode("#E76F51"));
                g2.fill(new Ellipse2D.Float(cx - size * 0.14f, y + size * 0.19f, size * 0.26f, size * 0.22f));

                // 3. Carbohidrato / Boniato / Maíz naranja-dorado
                g2.setColor(Color.decode("#F4A261"));
                g2.fill(new Ellipse2D.Float(cx - size * 0.24f, y + size * 0.32f, size * 0.20f, size * 0.18f));
                g2.setColor(Color.decode("#E9C46A"));
                g2.fill(new Ellipse2D.Float(cx + size * 0.08f, y + size * 0.31f, size * 0.19f, size * 0.17f));

                // 4. Cuenco verde bosque
                Path2D.Float bowl = new Path2D.Float();
                bowl.moveTo(bowlLeft, topY);
                bowl.lineTo(bowlRight, topY);
                bowl.curveTo(bowlRight, bottomY, bowlLeft, bottomY, bowlLeft, topY);
                bowl.closePath();
                g2.setColor(CL_BRAND_PRIMARY);
                g2.fill(bowl);

                // Borde superior luminoso del cuenco
                g2.setColor(CL_ACCENT_LIME);
                g2.setStroke(new BasicStroke(Math.max(1.4f, size * 0.045f), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g2.draw(new Line2D.Float(bowlLeft + 1, topY, bowlRight - 1, topY));

                g2.dispose();
            }

            @Override public int getIconWidth() { return size; }
            @Override public int getIconHeight() { return size; }
        };
    }

    /**
     * Icono vectorial según categoría de ingrediente:
     * Base (pasta/patata), Proteína (carne), Vegetal (brócoli), Topping (fruto seco), Salsa (bote de salsa).
     */
    public static Icon crearIconoCategoriaIngrediente(String categoria, int size) {
        return new Icon() {
            /**
             * Dibuja el icono con Graphics2D (formas vectoriales, sin imágenes ni emojis).
             *
             * @param c componente que contiene el icono
             * @param g contexto gráfico
             * @param x posición horizontal
             * @param y posición vertical
             */
            @Override
            public void paintIcon(Component c, Graphics g, int x, int y) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                // Fondo circular salvia suave
                g2.setColor(getBgSageSoft());
                g2.fill(new Ellipse2D.Float(x, y, size, size));

                String cat = (categoria != null) ? categoria.trim().toLowerCase() : "";
                float cx = x + size / 2f;
                float cy = y + size / 2f;

                if (cat.contains("prote")) {
                    // Filete / carne
                    Path2D.Float meat = new Path2D.Float();
                    meat.moveTo(x + size * 0.24f, y + size * 0.48f);
                    meat.curveTo(x + size * 0.22f, y + size * 0.26f, x + size * 0.62f, y + size * 0.22f, x + size * 0.76f, y + size * 0.40f);
                    meat.curveTo(x + size * 0.84f, y + size * 0.56f, x + size * 0.68f, y + size * 0.76f, x + size * 0.42f, y + size * 0.72f);
                    meat.curveTo(x + size * 0.28f, y + size * 0.70f, x + size * 0.24f, y + size * 0.60f, x + size * 0.24f, y + size * 0.48f);
                    meat.closePath();
                    g2.setColor(Color.decode("#C95B49"));
                    g2.fill(meat);

                    // Hueso / veta clara
                    g2.setColor(Color.decode("#F5EBE0"));
                    g2.fill(new Ellipse2D.Float(cx + size * 0.04f, cy - size * 0.06f, size * 0.14f, size * 0.14f));
                    g2.setStroke(new BasicStroke(Math.max(1.2f, size * 0.045f), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                    g2.setColor(Color.decode("#8C3225"));
                    g2.draw(new Line2D.Float(x + size * 0.34f, y + size * 0.44f, x + size * 0.46f, y + size * 0.58f));
                } else if (cat.contains("vegetal")) {
                    // Brócoli
                    g2.setColor(Color.decode("#7CB342"));
                    g2.fillRoundRect((int) (cx - size * 0.08f), (int) (cy + size * 0.04f), (int) (size * 0.16f), (int) (size * 0.28f), 4, 4);

                    g2.setColor(Color.decode("#2E7D32"));
                    g2.fill(new Ellipse2D.Float(cx - size * 0.26f, y + size * 0.26f, size * 0.26f, size * 0.26f));
                    g2.fill(new Ellipse2D.Float(cx, y + size * 0.26f, size * 0.26f, size * 0.26f));
                    g2.setColor(Color.decode("#388E3C"));
                    g2.fill(new Ellipse2D.Float(cx - size * 0.15f, y + size * 0.18f, size * 0.30f, size * 0.28f));
                } else if (cat.contains("topping")) {
                    // Fruto seco (almendra / avellana)
                    AffineTransform old = g2.getTransform();
                    g2.rotate(Math.toRadians(-25), cx, cy);
                    g2.setColor(Color.decode("#A66E38"));
                    g2.fill(new Ellipse2D.Float(cx - size * 0.17f, cy - size * 0.26f, size * 0.34f, size * 0.52f));
                    g2.setColor(Color.decode("#D4A373"));
                    g2.setStroke(new BasicStroke(Math.max(1.2f, size * 0.04f), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                    g2.draw(new Line2D.Float(cx - size * 0.05f, cy - size * 0.14f, cx - size * 0.05f, cy + size * 0.14f));
                    g2.setTransform(old);
                } else if (cat.contains("salsa")) {
                    // Bote de salsa
                    g2.setColor(Color.decode("#E76F51"));
                    g2.fillRoundRect((int) (cx - size * 0.14f), (int) (y + size * 0.34f), (int) (size * 0.28f), (int) (size * 0.44f), 6, 6);
                    // Tapón y boquilla
                    g2.setColor(Color.decode("#F4A261"));
                    g2.fillRect((int) (cx - size * 0.10f), (int) (y + size * 0.26f), (int) (size * 0.20f), (int) (size * 0.09f));
                    Path2D.Float tip = new Path2D.Float();
                    tip.moveTo(cx - size * 0.05f, y + size * 0.26f);
                    tip.lineTo(cx, y + size * 0.15f);
                    tip.lineTo(cx + size * 0.05f, y + size * 0.26f);
                    tip.closePath();
                    g2.fill(tip);
                    // Etiqueta del bote
                    g2.setColor(Color.decode("#F8F7F2"));
                    g2.fillRect((int) (cx - size * 0.10f), (int) (y + size * 0.46f), (int) (size * 0.20f), (int) (size * 0.16f));
                } else {
                    // Base: pasta / grano / patata dorada en cuenco
                    g2.setColor(Color.decode("#E9C46A"));
                    g2.fill(new Ellipse2D.Float(cx - size * 0.24f, y + size * 0.28f, size * 0.26f, size * 0.22f));
                    g2.setColor(Color.decode("#F4A261"));
                    g2.fill(new Ellipse2D.Float(cx - size * 0.02f, y + size * 0.26f, size * 0.26f, size * 0.22f));
                    Path2D.Float bowl = new Path2D.Float();
                    bowl.moveTo(x + size * 0.20f, y + size * 0.46f);
                    bowl.lineTo(x + size * 0.80f, y + size * 0.46f);
                    bowl.curveTo(x + size * 0.78f, y + size * 0.78f, x + size * 0.22f, y + size * 0.78f, x + size * 0.20f, y + size * 0.46f);
                    bowl.closePath();
                    g2.setColor(CL_BRAND_PRIMARY);
                    g2.fill(bowl);
                }

                g2.dispose();
            }

            @Override public int getIconWidth() { return size; }
            @Override public int getIconHeight() { return size; }
        };
    }

    /**
     * Icono de chip (asistente de inteligencia artificial).
     *
     * @param size  tamaño en píxeles
     * @param color color ({@code null} usa el de la marca)
     * @return icono
     */
    public static Icon createChipAiIcon(int size, Color color) {
        return new Icon() {
            /**
             * Dibuja el icono con Graphics2D (formas vectoriales, sin imágenes ni emojis).
             *
             * @param c componente que contiene el icono
             * @param g contexto gráfico
             * @param x posición horizontal
             * @param y posición vertical
             */
            @Override
            public void paintIcon(Component c, Graphics g, int x, int y) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(color != null ? color : getBrandPrimary());

                int chipPad = (int) (size * 0.2f);
                int chipW = size - chipPad * 2;
                g2.drawRoundRect(x + chipPad, y + chipPad, chipW, chipW, 4, 4);

                // Patas del chip
                g2.drawLine(x + 1, y + size / 3, x + chipPad, y + size / 3);
                g2.drawLine(x + 1, y + size * 2 / 3, x + chipPad, y + size * 2 / 3);
                g2.drawLine(x + size - chipPad, y + size / 3, x + size - 1, y + size / 3);
                g2.drawLine(x + size - chipPad, y + size * 2 / 3, x + size - 1, y + size * 2 / 3);

                g2.drawLine(x + size / 3, y + 1, x + size / 3, y + chipPad);
                g2.drawLine(x + size * 2 / 3, y + 1, x + size * 2 / 3, y + chipPad);
                g2.drawLine(x + size / 3, y + size - chipPad, x + size / 3, y + size - 1);
                g2.drawLine(x + size * 2 / 3, y + size - chipPad, x + size * 2 / 3, y + size - 1);

                // Núcleo
                g2.fillRect(x + chipPad + 3, y + chipPad + 3, chipW - 6, chipW - 6);
                g2.dispose();
            }

            @Override public int getIconWidth() { return size; }
            @Override public int getIconHeight() { return size; }
        };
    }

    /**
     * Icono de papelera (eliminar).
     *
     * @param size  tamaño en píxeles
     * @param color color ({@code null} usa el rojo de error)
     * @return icono
     */
    public static Icon createTrashIcon(int size, Color color) {
        return new Icon() {
            /**
             * Dibuja el icono con Graphics2D (formas vectoriales, sin imágenes ni emojis).
             *
             * @param c componente que contiene el icono
             * @param g contexto gráfico
             * @param x posición horizontal
             * @param y posición vertical
             */
            @Override
            public void paintIcon(Component c, Graphics g, int x, int y) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(color != null ? color : getAlertErrFg());
                g2.setStroke(new BasicStroke(1.4f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));

                // Tapa
                g2.drawLine(x + 2, y + 4, x + size - 2, y + 4);
                g2.drawLine(x + size / 2 - 2, y + 2, x + size / 2 + 2, y + 2);

                // Cubo
                Path2D.Float bin = new Path2D.Float();
                bin.moveTo(x + 4, y + 5);
                bin.lineTo(x + 5, y + size - 2);
                bin.lineTo(x + size - 5, y + size - 2);
                bin.lineTo(x + size - 4, y + 5);
                g2.draw(bin);

                // Líneas internas
                g2.drawLine(x + size / 2, y + 7, x + size / 2, y + size - 5);
                g2.dispose();
            }

            @Override public int getIconWidth() { return size; }
            @Override public int getIconHeight() { return size; }
        };
    }

    /**
     * Icono de lápiz (editar).
     *
     * @param size  tamaño en píxeles
     * @param color color ({@code null} usa el del texto)
     * @return icono
     */
    public static Icon createPencilIcon(int size, Color color) {
        return new Icon() {
            /**
             * Dibuja el icono con Graphics2D (formas vectoriales, sin imágenes ni emojis).
             *
             * @param c componente que contiene el icono
             * @param g contexto gráfico
             * @param x posición horizontal
             * @param y posición vertical
             */
            @Override
            public void paintIcon(Component c, Graphics g, int x, int y) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(color != null ? color : getTextPrimary());
                g2.setStroke(new BasicStroke(1.5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));

                g2.drawLine(x + size - 3, y + 3, x + 5, y + size - 5);
                g2.drawLine(x + 5, y + size - 5, x + 2, y + size - 2);
                g2.drawLine(x + 2, y + size - 2, x + size - 5, y + 5);
                g2.dispose();
            }

            @Override public int getIconWidth() { return size; }
            @Override public int getIconHeight() { return size; }
        };
    }

    /**
     * Icono de visto bueno (confirmación o éxito).
     *
     * @param size  tamaño en píxeles
     * @param color color ({@code null} usa el verde de éxito)
     * @return icono
     */
    public static Icon createCheckIcon(int size, Color color) {
        return new Icon() {
            /**
             * Dibuja el icono con Graphics2D (formas vectoriales, sin imágenes ni emojis).
             *
             * @param c componente que contiene el icono
             * @param g contexto gráfico
             * @param x posición horizontal
             * @param y posición vertical
             */
            @Override
            public void paintIcon(Component c, Graphics g, int x, int y) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(color != null ? color : getAlertOkFg());
                g2.setStroke(new BasicStroke(2.2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));

                g2.drawLine(x + 3, y + size / 2, x + size / 2 - 1, y + size - 3);
                g2.drawLine(x + size / 2 - 1, y + size - 3, x + size - 2, y + 3);
                g2.dispose();
            }

            @Override public int getIconWidth() { return size; }
            @Override public int getIconHeight() { return size; }
        };
    }

    /**
     * Icono de advertencia (triángulo con exclamación).
     *
     * @param size  tamaño en píxeles
     * @param color color ({@code null} usa el de aviso)
     * @return icono
     */
    public static Icon createAlertIcon(int size, Color color) {
        return new Icon() {
            /**
             * Dibuja el icono con Graphics2D (formas vectoriales, sin imágenes ni emojis).
             *
             * @param c componente que contiene el icono
             * @param g contexto gráfico
             * @param x posición horizontal
             * @param y posición vertical
             */
            @Override
            public void paintIcon(Component c, Graphics g, int x, int y) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(color != null ? color : getAlertWarnFg());

                Path2D.Float triangle = new Path2D.Float();
                triangle.moveTo(x + size / 2f, y + 2);
                triangle.lineTo(x + size - 2, y + size - 2);
                triangle.lineTo(x + 2, y + size - 2);
                triangle.closePath();
                g2.draw(triangle);

                g2.setStroke(new BasicStroke(1.8f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g2.drawLine(x + size / 2, y + (int) (size * 0.38f), x + size / 2, y + (int) (size * 0.65f));
                g2.fillOval(x + size / 2 - 1, y + (int) (size * 0.78f), 3, 3);
                g2.dispose();
            }

            @Override public int getIconWidth() { return size; }
            @Override public int getIconHeight() { return size; }
        };
    }

    /**
     * Icono de avión de papel (enviar mensaje). Se dibuja con formas vectoriales porque
     * el carácter "➤" no existe en todas las fuentes de Windows y salía como un cuadrado vacío.
     *
     * @param size  tamaño en píxeles
     * @param color color ({@code null} usa blanco)
     * @return icono
     */
    public static Icon createSendIcon(int size, Color color) {
        return new Icon() {
            /**
             * Dibuja el avión de papel: un triángulo apuntando a la derecha con un pliegue central.
             *
             * @param c componente que contiene el icono
             * @param g contexto gráfico
             * @param x posición horizontal
             * @param y posición vertical
             */
            @Override
            public void paintIcon(Component c, Graphics g, int x, int y) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.translate(x, y);
                float s = size;
                Path2D.Float avion = new Path2D.Float();
                avion.moveTo(s * 0.06f, s * 0.12f);
                avion.lineTo(s * 0.96f, s * 0.50f);
                avion.lineTo(s * 0.06f, s * 0.88f);
                avion.lineTo(s * 0.20f, s * 0.50f);
                avion.closePath();
                g2.setColor(color != null ? color : Color.WHITE);
                g2.fill(avion);
                // Pliegue central para dar sensación de avión de papel
                g2.setColor(new Color(0, 0, 0, 60));
                g2.setStroke(new BasicStroke(Math.max(1f, s / 12f), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g2.draw(new Line2D.Float(s * 0.20f, s * 0.50f, s * 0.62f, s * 0.50f));
                g2.dispose();
            }

            @Override public int getIconWidth() { return size; }
            @Override public int getIconHeight() { return size; }
        };
    }

    /**
     * Icono de flecha circular (actualizar datos).
     *
     * @param size  tamaño en píxeles
     * @param color color ({@code null} usa el del texto)
     * @return icono
     */
    public static Icon createRefreshIcon(int size, Color color) {
        return new Icon() {
            /**
             * Dibuja el icono con Graphics2D (formas vectoriales, sin imágenes ni emojis).
             *
             * @param c componente que contiene el icono
             * @param g contexto gráfico
             * @param x posición horizontal
             * @param y posición vertical
             */
            @Override
            public void paintIcon(Component c, Graphics g, int x, int y) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(color != null ? color : getTextPrimary());
                g2.setStroke(new BasicStroke(1.6f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));

                g2.drawArc(x + 3, y + 3, size - 6, size - 6, 45, 270);
                // Flecha
                int ax = x + size - 3;
                int ay = y + size / 2;
                g2.drawLine(ax - 3, ay - 3, ax, ay);
                g2.drawLine(ax + 3, ay - 3, ax, ay);

                g2.dispose();
            }

            @Override public int getIconWidth() { return size; }
            @Override public int getIconHeight() { return size; }
        };
    }

    /**
     * Icono de rayo (energía o calorías).
     *
     * @param size  tamaño en píxeles
     * @param color color ({@code null} usa el de carbohidratos)
     * @return icono
     */
    public static Icon createBoltIcon(int size, Color color) {
        return new Icon() {
            /**
             * Dibuja el icono con Graphics2D (formas vectoriales, sin imágenes ni emojis).
             *
             * @param c componente que contiene el icono
             * @param g contexto gráfico
             * @param x posición horizontal
             * @param y posición vertical
             */
            @Override
            public void paintIcon(Component c, Graphics g, int x, int y) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(color != null ? color : getMacroCarbs());

                Path2D.Float p = new Path2D.Float();
                p.moveTo(x + size * 0.55f, y + 2);
                p.lineTo(x + size * 0.2f, y + size * 0.55f);
                p.lineTo(x + size * 0.48f, y + size * 0.55f);
                p.lineTo(x + size * 0.35f, y + size - 2);
                p.lineTo(x + size * 0.8f, y + size * 0.42f);
                p.lineTo(x + size * 0.52f, y + size * 0.42f);
                p.closePath();
                g2.fill(p);
                g2.dispose();
            }

            @Override public int getIconWidth() { return size; }
            @Override public int getIconHeight() { return size; }
        };
    }

    /**
     * Logotipo de EatFit: un bol saludable del que brota un brote de dos hojas,
     * sobre un círculo lima. Une la idea de "comer" (el bol) con la de vida sana
     * y fitness (el brote que crece). Se dibuja siempre con los colores de marca.
     */
    public static void drawEatFitLogo(Graphics2D g2, int x, int y, int size) {
        Graphics2D g = (Graphics2D) g2.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
        g.translate(x, y);
        float s = size;

        // Fondo: círculo lima
        g.setColor(CL_ACCENT_LIME);
        g.fill(new Ellipse2D.Float(0, 0, s, s));

        g.setColor(CL_BRAND_PRIMARY);

        // Brote: hoja grande hacia la derecha y hoja pequeña hacia la izquierda
        g.fill(crearHoja(0.50f * s, 0.55f * s, 0.74f * s, 0.17f * s, 0.36f));
        g.fill(crearHoja(0.47f * s, 0.55f * s, 0.27f * s, 0.29f * s, 0.38f));

        // Nervio de la hoja grande
        g.setColor(CL_ACCENT_LIME);
        g.setStroke(new BasicStroke(Math.max(1f, s * 0.022f), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.draw(new Line2D.Float(0.54f * s, 0.47f * s, 0.67f * s, 0.27f * s));

        // Bol: media elipse con borde superior redondeado
        g.setColor(CL_BRAND_PRIMARY);
        float bx = 0.18f * s, by = 0.40f * s, bw = 0.64f * s, bh = 0.40f * s;
        Area bol = new Area(new Ellipse2D.Float(bx, by, bw, bh));
        bol.subtract(new Area(new Rectangle2D.Float(bx - 1, by - 1, bw + 2, bh / 2f + 1)));
        g.fill(bol);
        g.fill(new RoundRectangle2D.Float(0.15f * s, 0.565f * s, 0.70f * s, 0.075f * s, 0.075f * s, 0.075f * s));

        // Base del bol
        g.fill(new RoundRectangle2D.Float(0.39f * s, 0.775f * s, 0.22f * s, 0.06f * s, 0.05f * s, 0.05f * s));

        // Reflejo lima en el bol
        g.setColor(CL_ACCENT_LIME);
        g.setStroke(new BasicStroke(Math.max(1f, s * 0.03f), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.draw(new Arc2D.Float(0.27f * s, 0.47f * s, 0.46f * s, 0.24f * s, 200, 45, Arc2D.OPEN));

        g.dispose();
    }

    /** Hoja con forma de lanza entre la base (bx, by) y la punta (tx, ty). */
    private static Shape crearHoja(float bx, float by, float tx, float ty, float anchura) {
        float dx = tx - bx;
        float dy = ty - by;
        float mx = bx + dx * 0.5f;
        float my = by + dy * 0.5f;
        float px = -dy * anchura;
        float py = dx * anchura;
        Path2D.Float hoja = new Path2D.Float();
        hoja.moveTo(bx, by);
        hoja.quadTo(mx + px, my + py, tx, ty);
        hoja.quadTo(mx - px, my - py, bx, by);
        hoja.closePath();
        return hoja;
    }

    /** Icono de la aplicación en varios tamaños (barra de título y barra de tareas). */
    public static List<Image> crearIconosAplicacion() {
        List<Image> iconos = new ArrayList<>();
        for (int tam : new int[] { 16, 20, 24, 32, 40, 48, 64, 128, 256 }) {
            java.awt.image.BufferedImage img = new java.awt.image.BufferedImage(tam, tam,
                    java.awt.image.BufferedImage.TYPE_INT_ARGB);
            Graphics2D g2 = img.createGraphics();
            drawEatFitLogo(g2, 0, 0, tam);
            g2.dispose();
            iconos.add(img);
        }
        return iconos;
    }

    /**
     * Dibuja un círculo de color con las iniciales dentro (avatar de los platos sin imagen).
     *
     * @param g2       contexto gráfico
     * @param initials iniciales a mostrar
     * @param x        posición horizontal
     * @param y        posición vertical
     * @param size     diámetro del círculo
     * @param bg       color del círculo
     * @param fg       color de las letras
     */
    public static void drawInitialsAvatar(Graphics2D g2, String initials, int x, int y, int size, Color bg, Color fg) {
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setColor(bg);
        g2.fill(new Ellipse2D.Float(x, y, size, size));

        g2.setColor(fg);
        g2.setFont(new Font("Segoe UI", Font.BOLD, (int) (size * 0.42f)));
        FontMetrics fm = g2.getFontMetrics();
        int tx = x + (size - fm.stringWidth(initials)) / 2;
        int ty = y + (size + fm.getAscent() - fm.getDescent()) / 2;
        g2.drawString(initials, tx, ty);
    }

    // ========================================================
    // DIÁLOGOS MODALES PERSONALIZADOS (Estilo EatFit Claro / Oscuro)
    // ========================================================

    /**
     * Muestra un mensaje en un diálogo propio con el estilo de la app (sustituye a {@code JOptionPane.showMessageDialog}).
     *
     * @param parent  componente sobre el que se centra el diálogo
     * @param mensaje texto del mensaje
     * @param titulo  título del diálogo
     * @param tipo    tipo de {@code JOptionPane} (información, aviso o error), que decide el icono y el color
     */
    public static void mostrarMensaje(Component parent, String mensaje, String titulo, int tipo) {
        Window owner = (parent != null) ? SwingUtilities.getWindowAncestor(parent) : null;
        JDialog dialog = new JDialog(owner, titulo, Dialog.ModalityType.APPLICATION_MODAL);
        dialog.setUndecorated(true);
        dialog.setBackground(new Color(0, 0, 0, 0));

        RoundedPanel root = crearContenedorDialogo(titulo, mensaje, tipo);
        JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        btnRow.setOpaque(false);
        btnRow.setAlignmentX(Component.LEFT_ALIGNMENT);

        RoundedButton btnOk = new RoundedButton("Aceptar", RoundedButton.ButtonStyle.PRIMARY, 14);
        btnOk.setPreferredSize(new Dimension(115, 38));
        btnOk.addActionListener(e -> dialog.dispose());
        btnRow.add(btnOk);

        root.add(Box.createVerticalStrut(20));
        root.add(btnRow);

        dialog.setContentPane(root);
        dialog.pack();
        dialog.setLocationRelativeTo(parent);
        dialog.setVisible(true);
    }

    /**
     * Muestra una pregunta de sí/no con el estilo de la app (sustituye a {@code JOptionPane.showConfirmDialog}).
     *
     * @param parent         componente sobre el que se centra el diálogo
     * @param mensaje        pregunta a mostrar
     * @param titulo         título del diálogo
     * @param esAdvertencia  si es {@code true}, el botón de confirmar es rojo (acciones peligrosas)
     * @return {@code true} si el usuario confirma
     */
    public static boolean mostrarConfirmacion(Component parent, String mensaje, String titulo, boolean esAdvertencia) {
        Window owner = (parent != null) ? SwingUtilities.getWindowAncestor(parent) : null;
        JDialog dialog = new JDialog(owner, titulo, Dialog.ModalityType.APPLICATION_MODAL);
        dialog.setUndecorated(true);
        dialog.setBackground(new Color(0, 0, 0, 0));

        final boolean[] confirmado = {false};
        int tipo = esAdvertencia ? JOptionPane.WARNING_MESSAGE : JOptionPane.QUESTION_MESSAGE;
        RoundedPanel root = crearContenedorDialogo(titulo, mensaje, tipo);

        JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        btnRow.setOpaque(false);
        btnRow.setAlignmentX(Component.LEFT_ALIGNMENT);

        RoundedButton btnCancelar = new RoundedButton("Cancelar", RoundedButton.ButtonStyle.SECONDARY, 14);
        btnCancelar.setPreferredSize(new Dimension(110, 38));
        btnCancelar.addActionListener(e -> {
            confirmado[0] = false;
            dialog.dispose();
        });

        RoundedButton btnConfirmar = new RoundedButton(
                "Confirmar",
                esAdvertencia ? RoundedButton.ButtonStyle.DANGER : RoundedButton.ButtonStyle.PRIMARY,
                14);
        btnConfirmar.setPreferredSize(new Dimension(120, 38));
        btnConfirmar.addActionListener(e -> {
            confirmado[0] = true;
            dialog.dispose();
        });

        btnRow.add(btnCancelar);
        btnRow.add(btnConfirmar);

        root.add(Box.createVerticalStrut(20));
        root.add(btnRow);

        dialog.setContentPane(root);
        dialog.pack();
        dialog.setLocationRelativeTo(parent);
        dialog.setVisible(true);
        return confirmado[0];
    }

    /**
     * Pide un texto al usuario en un diálogo con el estilo de la app (sustituye a {@code JOptionPane.showInputDialog}).
     *
     * @param parent  componente sobre el que se centra el diálogo
     * @param mensaje texto de la pregunta
     * @param titulo  título del diálogo
     * @return texto escrito, o {@code null} si se cancela
     */
    public static String mostrarEntrada(Component parent, String mensaje, String titulo) {
        Window owner = (parent != null) ? SwingUtilities.getWindowAncestor(parent) : null;
        JDialog dialog = new JDialog(owner, titulo, Dialog.ModalityType.APPLICATION_MODAL);
        dialog.setUndecorated(true);
        dialog.setBackground(new Color(0, 0, 0, 0));

        final String[] resultado = {null};
        RoundedPanel root = crearContenedorDialogo(titulo, mensaje, JOptionPane.QUESTION_MESSAGE);

        JTextField txtInput = new JTextField();
        txtInput.setFont(FONT_BODY_BOLD);
        estilizarCampoTexto(txtInput);
        txtInput.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(getBorderSubtle(), 1, true),
                BorderFactory.createEmptyBorder(8, 12, 8, 12)));
        txtInput.setPreferredSize(new Dimension(340, 40));
        txtInput.setMaximumSize(new Dimension(400, 40));
        txtInput.setAlignmentX(Component.LEFT_ALIGNMENT);

        root.add(Box.createVerticalStrut(14));
        root.add(txtInput);

        JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        btnRow.setOpaque(false);
        btnRow.setAlignmentX(Component.LEFT_ALIGNMENT);

        RoundedButton btnCancelar = new RoundedButton("Cancelar", RoundedButton.ButtonStyle.SECONDARY, 14);
        btnCancelar.setPreferredSize(new Dimension(110, 38));
        btnCancelar.addActionListener(e -> dialog.dispose());

        Runnable aceptar = () -> {
            resultado[0] = txtInput.getText();
            dialog.dispose();
        };
        txtInput.addActionListener(e -> aceptar.run());

        RoundedButton btnAceptar = new RoundedButton("Aceptar", RoundedButton.ButtonStyle.PRIMARY, 14);
        btnAceptar.setPreferredSize(new Dimension(110, 38));
        btnAceptar.addActionListener(e -> aceptar.run());

        btnRow.add(btnCancelar);
        btnRow.add(btnAceptar);

        root.add(Box.createVerticalStrut(18));
        root.add(btnRow);

        dialog.setContentPane(root);
        dialog.pack();
        dialog.setLocationRelativeTo(parent);
        SwingUtilities.invokeLater(txtInput::requestFocusInWindow);
        dialog.setVisible(true);
        return resultado[0];
    }

    /**
     * Construye la caja común de los diálogos: icono según el tipo, título y mensaje.
     *
     * @param titulo  título del diálogo
     * @param mensaje texto del mensaje
     * @param tipo    tipo de {@code JOptionPane}, que decide icono y color
     * @return panel redondeado con la cabecera del diálogo
     */
    private static RoundedPanel crearContenedorDialogo(String titulo, String mensaje, int tipo) {
        RoundedPanel root = new RoundedPanel(20, getBgSurface(), getBorderSubtle(), true);
        root.setLayout(new BoxLayout(root, BoxLayout.Y_AXIS));
        root.setBorder(BorderFactory.createEmptyBorder(24, 26, 22, 26));

        JPanel topRow = new JPanel(new BorderLayout(14, 0));
        topRow.setOpaque(false);
        topRow.setAlignmentX(Component.LEFT_ALIGNMENT);

        Color badgeBg;
        Color badgeFg;
        Icon icono;
        if (tipo == JOptionPane.ERROR_MESSAGE) {
            badgeBg = getAlertErrBg();
            badgeFg = getAlertErrFg();
            icono = createAlertIcon(22, badgeFg);
        } else if (tipo == JOptionPane.WARNING_MESSAGE) {
            badgeBg = getAlertWarnBg();
            badgeFg = getAlertWarnFg();
            icono = createAlertIcon(22, badgeFg);
        } else if (tipo == JOptionPane.INFORMATION_MESSAGE) {
            badgeBg = getAlertOkBg();
            badgeFg = getAlertOkFg();
            icono = createCheckIcon(22, badgeFg);
        } else {
            badgeBg = getBgSageSoft();
            badgeFg = getBrandPrimary();
            icono = createBowlIcon(22, badgeFg);
        }

        RoundedPanel iconBox = new RoundedPanel(14, badgeBg, badgeBg, false);
        iconBox.setPreferredSize(new Dimension(44, 44));
        iconBox.setLayout(new GridBagLayout());
        iconBox.add(new JLabel(icono));

        JPanel iconWrapper = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        iconWrapper.setOpaque(false);
        iconWrapper.add(iconBox);
        topRow.add(iconWrapper, BorderLayout.WEST);

        JPanel textCol = new JPanel();
        textCol.setLayout(new BoxLayout(textCol, BoxLayout.Y_AXIS));
        textCol.setOpaque(false);

        JLabel lblTit = new JLabel(titulo != null ? titulo : "EatFit Restaurant");
        lblTit.setFont(FONT_TITLE_MD);
        lblTit.setForeground(getTextPrimary());
        lblTit.setAlignmentX(Component.LEFT_ALIGNMENT);
        textCol.add(lblTit);

        textCol.add(Box.createVerticalStrut(8));

        String htmlMsg = (mensaje != null ? mensaje : "").replace("\n", "<br>");
        JLabel lblMsg = new JLabel("<html><div style='width:340px;'>" + htmlMsg + "</div></html>");
        lblMsg.setFont(FONT_BODY);
        lblMsg.setForeground(getTextSecondary());
        lblMsg.setAlignmentX(Component.LEFT_ALIGNMENT);
        textCol.add(lblMsg);

        topRow.add(textCol, BorderLayout.CENTER);
        root.add(topRow);
        return root;
    }

    // ========================================================
    // FORMULARIOS MODALES (mismo estilo que los diálogos de aviso)
    // ========================================================

    /** Crea un diálogo modal sin marco del sistema, con fondo transparente y cierre con Escape. */
    public static JDialog crearDialogoModal(Component parent, String titulo) {
        Window owner = (parent instanceof Window w) ? w
                : (parent != null ? SwingUtilities.getWindowAncestor(parent) : null);
        JDialog dialog = new JDialog(owner, titulo, Dialog.ModalityType.APPLICATION_MODAL);
        dialog.setUndecorated(true);
        dialog.setBackground(new Color(0, 0, 0, 0));
        dialog.getRootPane().registerKeyboardAction(e -> dialog.dispose(),
                KeyStroke.getKeyStroke(java.awt.event.KeyEvent.VK_ESCAPE, 0),
                JComponent.WHEN_IN_FOCUSED_WINDOW);
        return dialog;
    }

    /**
     * Tarjeta redondeada de formulario: cabecera con icono, título y subtítulo,
     * el contenido en el centro y la fila de botones alineada a la derecha.
     */
    public static RoundedPanel crearPanelFormulario(String titulo, String subtitulo, Icon icono,
                                                    JComponent contenido, JComponent... botones) {
        RoundedPanel root = new RoundedPanel(20, getBgSurface(), getBorderSubtle(), true);
        root.setLayout(new BorderLayout(0, 20));
        root.setBorder(BorderFactory.createEmptyBorder(24, 26, 22, 26));

        JPanel header = new JPanel(new BorderLayout(14, 0));
        header.setOpaque(false);

        RoundedPanel iconBox = new RoundedPanel(14, getBgSageSoft(), getBgSageSoft(), false);
        iconBox.setPreferredSize(new Dimension(44, 44));
        iconBox.setLayout(new GridBagLayout());
        iconBox.add(new JLabel(icono));
        JPanel iconWrapper = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        iconWrapper.setOpaque(false);
        iconWrapper.add(iconBox);
        header.add(iconWrapper, BorderLayout.WEST);

        JPanel textCol = new JPanel();
        textCol.setLayout(new BoxLayout(textCol, BoxLayout.Y_AXIS));
        textCol.setOpaque(false);
        JLabel lblTit = new JLabel(titulo);
        lblTit.setFont(FONT_TITLE_MD);
        lblTit.setForeground(getTextPrimary());
        textCol.add(lblTit);
        if (subtitulo != null && !subtitulo.isEmpty()) {
            textCol.add(Box.createVerticalStrut(4));
            JLabel lblSub = new JLabel("<html>" + subtitulo + "</html>");
            lblSub.setFont(FONT_SMALL);
            lblSub.setForeground(getTextSecondary());
            textCol.add(lblSub);
        }
        header.add(textCol, BorderLayout.CENTER);
        root.add(header, BorderLayout.NORTH);

        contenido.setOpaque(false);
        root.add(contenido, BorderLayout.CENTER);

        JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        btnRow.setOpaque(false);
        for (JComponent b : botones) {
            btnRow.add(b);
        }
        root.add(btnRow, BorderLayout.SOUTH);
        return root;
    }

    /** Etiqueta pequeña en negrita para encabezar un campo de formulario. */
    public static JLabel crearEtiquetaCampo(String texto) {
        JLabel lbl = new JLabel(texto);
        lbl.setFont(FONT_SMALL_BOLD);
        lbl.setForeground(getTextSecondary());
        return lbl;
    }

    /** Agrupa una etiqueta y su campo (etiqueta arriba, campo debajo). */
    public static JPanel crearGrupoCampo(String etiqueta, JComponent campo) {
        JPanel grupo = new JPanel(new BorderLayout(0, 6));
        grupo.setOpaque(false);
        grupo.add(crearEtiquetaCampo(etiqueta), BorderLayout.NORTH);
        grupo.add(campo, BorderLayout.CENTER);
        return grupo;
    }

    /** Campo de texto de formulario con el relleno y el borde redondeado de la app. */
    public static void estilizarCampoFormulario(javax.swing.text.JTextComponent campo) {
        if (campo == null) return;
        campo.setFont(FONT_BODY);
        estilizarCampoTexto(campo);
        campo.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(getBorderSubtle(), 1, true),
                BorderFactory.createEmptyBorder(8, 12, 8, 12)));
    }

    /** Casilla de verificación con el check redondeado verde de la marca. */
    public static void estilizarCheckBox(JCheckBox chk) {
        if (chk == null) return;
        chk.setOpaque(false);
        chk.setFont(FONT_BODY_BOLD);
        chk.setForeground(getTextPrimary());
        chk.setFocusPainted(false);
        chk.setIconTextGap(10);
        chk.setCursor(new Cursor(Cursor.HAND_CURSOR));
        chk.setIcon(crearIconoCasilla(false));
        chk.setSelectedIcon(crearIconoCasilla(true));
    }

    /**
     * Crea el icono de una casilla de verificación, marcada o vacía, con los colores del tema.
     *
     * @param marcada si la casilla está marcada
     * @return icono de 18 px
     */
    private static Icon crearIconoCasilla(boolean marcada) {
        final int size = 18;
        return new Icon() {
            /**
             * Dibuja el icono con Graphics2D (formas vectoriales, sin imágenes ni emojis).
             *
             * @param c componente que contiene el icono
             * @param g contexto gráfico
             * @param x posición horizontal
             * @param y posición vertical
             */
            @Override
            public void paintIcon(Component c, Graphics g, int x, int y) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                RoundRectangle2D.Float caja = new RoundRectangle2D.Float(x + 0.5f, y + 0.5f, size - 1, size - 1, 6, 6);
                if (marcada) {
                    g2.setColor(getBrandPrimary());
                    g2.fill(caja);
                    g2.setColor(Color.WHITE);
                    g2.setStroke(new BasicStroke(2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                    Path2D.Float check = new Path2D.Float();
                    check.moveTo(x + 4.5f, y + 9.5f);
                    check.lineTo(x + 7.5f, y + 12.5f);
                    check.lineTo(x + 13.5f, y + 5.5f);
                    g2.draw(check);
                } else {
                    g2.setColor(getBgSurfaceAlt());
                    g2.fill(caja);
                    g2.setColor(darkMode ? getTextMuted() : Color.decode("#B8B5AC"));
                    g2.setStroke(new BasicStroke(1.2f));
                    g2.draw(caja);
                }
                g2.dispose();
            }

            @Override public int getIconWidth() { return size; }
            @Override public int getIconHeight() { return size; }
        };
    }

    /** Panel con scroll para listas dentro de formularios, con el borde y fondo del tema. */
    public static JScrollPane crearScrollFormulario(Component vista) {
        JScrollPane sp = new JScrollPane(vista);
        sp.setBorder(BorderFactory.createLineBorder(getBorderSubtle(), 1, true));
        sp.setOpaque(true);
        sp.setBackground(getBgSurfaceAlt());
        sp.getViewport().setOpaque(true);
        sp.getViewport().setBackground(getBgSurfaceAlt());
        sp.getVerticalScrollBar().setUnitIncrement(16);
        sp.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        return sp;
    }

    /** Campo de búsqueda con lupa y texto de ayuda gris mientras está vacío. */
    public static JTextField crearCampoBusqueda(String textoAyuda) {
        JTextField campo = new JTextField() {
            /**
             * Pinta el componente a mano con Graphics2D (fondo, formas redondeadas o logo) usando los colores del tema actual.
             *
             * @param g contexto gráfico de Swing
             */
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
                // Lupa
                int cy = getHeight() / 2;
                g2.setColor(getTextMuted());
                g2.setStroke(new BasicStroke(1.6f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g2.draw(new Ellipse2D.Float(12, cy - 7, 11, 11));
                g2.draw(new Line2D.Float(21, cy + 2, 25, cy + 6));
                // Texto de ayuda
                if (getText().isEmpty()) {
                    g2.setFont(getFont());
                    FontMetrics fm = g2.getFontMetrics();
                    g2.drawString(textoAyuda, getInsets().left, (getHeight() + fm.getAscent() - fm.getDescent()) / 2);
                }
                g2.dispose();
            }
        };
        estilizarCampoFormulario(campo);
        campo.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(getBorderSubtle(), 1, true),
                BorderFactory.createEmptyBorder(8, 34, 8, 12)));
        return campo;
    }
}
