package com.eatfit.view;

import com.eatfit.controller.AdminController;
import com.eatfit.controller.BolBuilderController;
import com.eatfit.controller.KioscoController;

import javax.swing.*;
import java.awt.*;

/**
 * Ventana principal panorámica (1280x720) para el modo kiosco y administración (RNF-11).
 * Implementa CardLayout para navegación fluida y coordinación con los tres controladores MVC.
 */
public class MainFrame extends JFrame {

    private final KioscoController kioscoController;
    private final BolBuilderController bolBuilderController;
    private final AdminController adminController;

    private BarraSuperiorKiosco barraSuperior;
    private PieKiosco pieKiosco;

    private CardLayout cardLayout;
    private JPanel cardsPanel;

    // Paneles de Pantallas P01 a P09
    private P01BienvenidaPanel p01Panel;
    private P02MenuPrincipalPanel p02Panel;
    private P03CartaFijaPanel p03Panel;
    private P04BolBuilderPanel p04Panel;
    private P05AsistenteIAPanel p05Panel;
    private P06ResumenComandaPanel p06Panel;
    private P07EstadoPedidoPanel p07Panel;
    private P08AdminLoginPanel p08Panel;
    private P09AdminWorkspacePanel p09Panel;

    private String pantallaActual = "P01";

    /**
     * Crea la ventana principal: crea los tres controladores (kiosco, creador de boles y administración) y monta todas las pantallas.
     */
    public MainFrame() {
        this.kioscoController = new KioscoController();
        this.bolBuilderController = new BolBuilderController();
        this.adminController = new AdminController();

        initFrame();
    }

    /**
     * Configura la ventana (título, icono, tamaño) y crea las pantallas P01 a P09 dentro de un {@code CardLayout}, junto con la barra superior y el pie.
     */
    private void initFrame() {
        setTitle("EatFit Restaurant - Kiosco Táctil & Administración");
        setIconImages(UITheme.crearIconosAplicacion());
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1280, 720);
        setMinimumSize(new Dimension(1280, 720));
        setLocationRelativeTo(null);

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(UITheme.getBgCanvas());

        barraSuperior = new BarraSuperiorKiosco(this, kioscoController);
        pieKiosco = new PieKiosco();

        cardLayout = new CardLayout();
        cardsPanel = new JPanel(cardLayout);
        cardsPanel.setOpaque(false);

        // Inicializar pantallas
        p01Panel = new P01BienvenidaPanel(this, kioscoController);
        p02Panel = new P02MenuPrincipalPanel(this, kioscoController);
        p03Panel = new P03CartaFijaPanel(this, kioscoController);
        p04Panel = new P04BolBuilderPanel(this, kioscoController, bolBuilderController);
        p05Panel = new P05AsistenteIAPanel(this, kioscoController);
        p06Panel = new P06ResumenComandaPanel(this, kioscoController);
        p07Panel = new P07EstadoPedidoPanel(this, kioscoController);
        p08Panel = new P08AdminLoginPanel(this, adminController);
        p09Panel = new P09AdminWorkspacePanel(this, adminController);

        cardsPanel.add(p01Panel, "P01");
        cardsPanel.add(p02Panel, "P02");
        cardsPanel.add(p03Panel, "P03");
        cardsPanel.add(p04Panel, "P04");
        cardsPanel.add(p05Panel, "P05");
        cardsPanel.add(p06Panel, "P06");
        cardsPanel.add(p07Panel, "P07");
        cardsPanel.add(p08Panel, "P08");
        cardsPanel.add(p09Panel, "P09");

        root.add(barraSuperior, BorderLayout.NORTH);
        root.add(cardsPanel, BorderLayout.CENTER);
        root.add(pieKiosco, BorderLayout.SOUTH);

        setContentPane(root);
        mostrarPantalla("P01");

        UITheme.addThemeChangeListener(() -> {
            root.setBackground(UITheme.getBgCanvas());
            repaint();
        });
    }

    /**
     * Alterna entre Modo Claro y Modo Oscuro sin cambiar de pantalla.
     */
    public void alternarTema() {
        UITheme.toggleDarkMode();
        actualizarBarraSuperior();
        repaint();
    }

    /**
     * Cambia de pantalla ajustando la visibilidad de la barra superior y pie según el flujo de navegación.
     *
     * @param idPantalla Identificador de pantalla ("P01" a "P09")
     */
    public void mostrarPantalla(String idPantalla) {
        this.pantallaActual = idPantalla;

        // En P01 (Standby) o P08/P09 (Admin), ocultamos la barra superior del kiosco
        boolean esAdmin = "P08".equals(idPantalla) || "P09".equals(idPantalla);
        boolean esStandby = "P01".equals(idPantalla);

        barraSuperior.setVisible(!esStandby && !esAdmin);
        pieKiosco.setVisible(!esAdmin);

        cardLayout.show(cardsPanel, idPantalla);

        // Notificar al panel activo para actualizar datos frescos
        switch (idPantalla) {
            case "P01" -> p01Panel.refrescarTema();
            case "P02" -> p02Panel.actualizarResumenMesa();
            case "P03" -> p03Panel.cargarTarjetasPlatos();
            case "P04" -> p04Panel.refrescarTema();
            case "P06" -> p06Panel.cargarContenidoComanda();
            case "P07" -> p07Panel.iniciarPantallaEstado();
            case "P08" -> p08Panel.limpiarPin();
            case "P09" -> {
                if (adminController.isSesionAdminActiva()) {
                    p09Panel.refrescarDatosActivos();
                }
            }
            default -> {
                // P10/P11 y el resto de pantallas no necesitan refrescar datos al mostrarse
            }
        }

        actualizarBarraSuperior();
        revalidate();
        repaint();
    }

    /** Refresca la barra superior (pestaña activa y mesa). */
    public void actualizarBarraSuperior() {
        if (barraSuperior != null) {
            barraSuperior.actualizarEstado();
        }
    }

    /** @return controlador del kiosco del cliente */
    public KioscoController getKioscoController() {
        return kioscoController;
    }

    /** @return controlador del creador de boles */
    public BolBuilderController getBolBuilderController() {
        return bolBuilderController;
    }

    /** @return controlador del panel de administración */
    public AdminController getAdminController() {
        return adminController;
    }

    /** @return código de la pantalla visible (P01, P02...) */
    public String getPantallaActual() {
        return pantallaActual;
    }
}
