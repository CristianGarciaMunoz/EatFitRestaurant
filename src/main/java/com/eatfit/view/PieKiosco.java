package com.eatfit.view;

import javax.swing.*;
import java.awt.*;

/**
 * Pie inferior informativo para el kiosco táctil con advertencias de alérgenos y lema saludable.
 */
public class PieKiosco extends JPanel {

    private JLabel lblTexto;

    /** Crea el pie de página del kiosco con el aviso legal sobre alérgenos. */
    public PieKiosco() {
        setLayout(new BorderLayout());
        setPreferredSize(new Dimension(1280, 34));
        setOpaque(false);

        lblTexto = new JLabel("EatFit Restaurant · Todos los alérgenos están debidamente declarados y gestionados según el Reglamento (UE) Nº 1169/2011 · Alimentación Saludable y Nutrición a tu Medida", SwingConstants.CENTER);
        lblTexto.setFont(UITheme.FONT_SMALL);
        lblTexto.setForeground(UITheme.getTextMuted());
        add(lblTexto, BorderLayout.CENTER);

        UITheme.addThemeChangeListener(this::refrescarTema);
    }

    /**
     * Vuelve a construir la pantalla con los colores del tema actual. Se llama al cambiar entre modo claro y oscuro.
     */
    public void refrescarTema() {
        lblTexto.setForeground(UITheme.getTextMuted());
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
        g2.setColor(UITheme.getBgSurface());
        g2.fillRect(0, 0, getWidth(), getHeight());
        g2.setColor(UITheme.getBorderSubtle());
        g2.drawLine(0, 0, getWidth(), 0);
        g2.dispose();
    }
}
