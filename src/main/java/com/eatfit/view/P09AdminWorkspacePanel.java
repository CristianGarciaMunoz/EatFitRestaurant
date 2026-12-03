package com.eatfit.view;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Frame;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridLayout;
import java.text.Collator;
import java.text.Normalizer;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import javax.swing.BorderFactory;
import javax.swing.RowSorter;
import javax.swing.SortOrder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.TableModel;
import javax.swing.table.TableRowSorter;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.Icon;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SpinnerNumberModel;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;

import com.eatfit.controller.AdminController;
import com.eatfit.model.Comanda;
import com.eatfit.model.Ingrediente;
import com.eatfit.model.LineaBol;
import com.eatfit.model.PlatoFijo;

/**
 * Workspace de Administración con sidebar persistente (P09, P10 / CU-07, CU-08,
 * CU-09).
 * Incluye gestión de Inventario y Stock con KPIs y filtros avanzados (P09),
 * Tablero Kanban de Cocina (P10)
 * y mantenimiento de Platos Fijos de la carta.
 */
public class P09AdminWorkspacePanel extends JPanel {

    private final MainFrame mainFrame;
    private final AdminController adminController;

    private CardLayout tabCardLayout;
    /** Pestaña del panel de administración que se está viendo (se mantiene al cambiar de tema). */
    private String tabActiva = "TAB_INVENTARIO";
    /** Botones de pestaña de la barra lateral, por clave de pestaña, para marcar el seleccionado. */
    private final Map<String, UITheme.RoundedButton> botonesSidebar = new java.util.LinkedHashMap<>();
    /** Iconos de cada botón de pestaña: se redibujan con otro color al marcarlo como seleccionado. */
    private final Map<String, java.util.function.Function<Color, Icon>> iconosSidebar = new java.util.HashMap<>();
    private JPanel tabContentPanel;

    // Subpaneles
    private JPanel panelInventario;
    private JPanel panelComandasCocina;
    private JPanel panelPlatosFijos;
    private P11ResumenDiarioPanel panelResumenDiario;

    // Componentes de Inventario
    private JLabel lblKpiTotal;
    private JLabel lblKpiActivos;
    private JLabel lblKpiBajoStock;
    private JLabel lblKpiAgotados;
    private JTable tablaIngredientes;
    private DefaultTableModel modeloIngredientes;
    private JTextField txtBuscarIngrediente;
    private JComboBox<String> cmbFiltroEstado;

    // Componentes de Kanban Cocina
    private JPanel colPendientes;
    private JPanel colPreparacion;
    private JPanel colServidos;
    private JLabel lblCountPendientes;
    private JLabel lblCountPreparacion;
    private JLabel lblCountServidos;

    // Componentes de Platos Fijos
    private JTable tablaPlatos;
    private DefaultTableModel modeloPlatos;
    private List<PlatoFijo> platosFijosCache;
    private List<Ingrediente> ingredientesCache;

    /**
     * Crea la pantalla P09 (panel de administración), con barra lateral y cuatro pestañas: inventario, cocina, platos fijos y resumen diario.
     *
     * @param mainFrame       ventana principal, para navegar
     * @param adminController controlador de administración (todas las operaciones del admin)
     */
    public P09AdminWorkspacePanel(MainFrame mainFrame, AdminController adminController) {
        this.mainFrame = mainFrame;
        this.adminController = adminController;
        setLayout(new BorderLayout());
        setOpaque(false);

        initUI();
        UITheme.addThemeChangeListener(this::refrescarTema);
    }

    /**
     * Construye la pantalla: barra lateral verde con logo, botones de pestaña, cambio de tema y cerrar sesión; a la derecha las pestañas en un {@code CardLayout}.
     */
    private void initUI() {
        removeAll();

        // 1. Sidebar Verde Bosque Persistente
        JPanel sidebar = new JPanel();
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBackground(UITheme.getBrandPrimary());
        sidebar.setPreferredSize(new Dimension(240, 720));
        sidebar.setBorder(BorderFactory.createEmptyBorder(28, 20, 24, 20));

        // Logo
        JPanel logoRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        logoRow.setOpaque(false);
        logoRow.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel logoIcon = new JPanel() {
            /**
             * Pinta el componente a mano con Graphics2D (fondo, formas redondeadas o logo) usando los colores del tema actual.
             *
             * @param g contexto gráfico de Swing
             */
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                UITheme.drawEatFitLogo((Graphics2D) g, 0, 0, 36);
            }
        };
        logoIcon.setPreferredSize(new Dimension(36, 36));
        logoIcon.setOpaque(false);
        logoRow.add(logoIcon);

        JLabel lblTit = new JLabel("  EatFit Admin");
        lblTit.setFont(new Font("Segoe UI", Font.BOLD, 18));
        lblTit.setForeground(Color.WHITE);
        logoRow.add(lblTit);
        sidebar.add(logoRow);

        sidebar.add(Box.createVerticalStrut(32));

        // Botones de Navegación del Workspace con Iconos Vectoriales
        // (los botones son claros en modo claro, así que el icono va en verde de marca)
        // La pestaña seleccionada se marca en verde lima (ver marcarBotonSidebarActivo)
        botonesSidebar.clear();
        iconosSidebar.clear();
        sidebar.add(crearBotonSidebar("Inventario", c -> UITheme.createBowlIcon(16, c), "TAB_INVENTARIO"));
        sidebar.add(Box.createVerticalStrut(10));
        sidebar.add(crearBotonSidebar("Cocina", c -> UITheme.createChipAiIcon(16, c), "TAB_COCINA"));
        sidebar.add(Box.createVerticalStrut(10));
        sidebar.add(crearBotonSidebar("Platos Fijos", c -> UITheme.createLeafIcon(16, c), "TAB_PLATOS"));
        sidebar.add(Box.createVerticalStrut(10));
        sidebar.add(crearBotonSidebar("Resumen del Día", c -> UITheme.createBoltIcon(16, c), "TAB_RESUMEN"));

        sidebar.add(Box.createVerticalGlue());

        // Botón Modo Claro / Oscuro
        String textoTema = UITheme.isDarkMode() ? "Modo Claro" : "Modo Oscuro";
        UITheme.RoundedButton btnTema = new UITheme.RoundedButton(
                textoTema,
                UITheme.createSunMoonIcon(16, UITheme.isDarkMode()),
                UITheme.RoundedButton.ButtonStyle.SECONDARY,
                14);
        btnTema.setAlignmentX(Component.LEFT_ALIGNMENT);
        btnTema.setPreferredSize(new Dimension(200, 40));
        btnTema.setMaximumSize(new Dimension(200, 40));
        btnTema.addActionListener(e -> mainFrame.alternarTema());
        sidebar.add(btnTema);

        sidebar.add(Box.createVerticalStrut(10));

        // Botón Cerrar Sesión
        UITheme.RoundedButton btnCerrar = new UITheme.RoundedButton("Cerrar Sesión",
                UITheme.RoundedButton.ButtonStyle.SECONDARY, 14);
        btnCerrar.setAlignmentX(Component.LEFT_ALIGNMENT);
        btnCerrar.setPreferredSize(new Dimension(200, 40));
        btnCerrar.setMaximumSize(new Dimension(200, 40));
        btnCerrar.addActionListener(e -> {
            adminController.cerrarSesion();
            tabActiva = "TAB_INVENTARIO"; // la próxima sesión empieza en Inventario
            mainFrame.mostrarPantalla("P01");
        });
        sidebar.add(btnCerrar);

        add(sidebar, BorderLayout.WEST);

        // 2. Contenido Central (CardLayout con 3 pestañas)
        tabCardLayout = new CardLayout();
        tabContentPanel = new JPanel(tabCardLayout);
        tabContentPanel.setOpaque(false);

        crearTabInventario();
        crearTabCocina();
        crearTabPlatosFijos();
        panelResumenDiario = new P11ResumenDiarioPanel(adminController);

        tabContentPanel.add(panelInventario, "TAB_INVENTARIO");
        tabContentPanel.add(panelComandasCocina, "TAB_COCINA");
        tabContentPanel.add(panelPlatosFijos, "TAB_PLATOS");
        tabContentPanel.add(panelResumenDiario, "TAB_RESUMEN");

        add(tabContentPanel, BorderLayout.CENTER);
        // Mantener la pestaña que se estaba viendo (por ejemplo, al cambiar entre modo claro y oscuro)
        tabCardLayout.show(tabContentPanel, tabActiva);
        marcarBotonSidebarActivo();
    }

    /**
     * Crea un botón de la barra lateral que abre una pestaña y lo registra para poder marcarlo como seleccionado.
     *
     * @param texto        texto del botón
     * @param crearIcono   función que dibuja el icono del botón en el color que se le pase
     * @param tabKey       nombre de la pestaña que abre
     * @return botón de la barra lateral
     */
    private JButton crearBotonSidebar(String texto, java.util.function.Function<Color, Icon> crearIcono, String tabKey) {
        UITheme.RoundedButton btn = new UITheme.RoundedButton(texto, crearIcono.apply(colorIconoSidebar(false)),
                UITheme.RoundedButton.ButtonStyle.SECONDARY, 14);
        btn.setAlignmentX(Component.LEFT_ALIGNMENT);
        btn.setPreferredSize(new Dimension(200, 42));
        btn.setMaximumSize(new Dimension(200, 42));
        btn.setFont(UITheme.FONT_BODY_BOLD);
        btn.addActionListener(e -> {
            tabActiva = tabKey;
            tabCardLayout.show(tabContentPanel, tabKey);
            marcarBotonSidebarActivo();
            refrescarDatosActivos();
        });
        botonesSidebar.put(tabKey, btn);
        iconosSidebar.put(tabKey, crearIcono);
        return btn;
    }

    /**
     * Marca en la barra lateral el botón de la pestaña que se está viendo: fondo verde lima con texto
     * e icono verde oscuro. El resto de botones vuelven al estilo normal.
     */
    private void marcarBotonSidebarActivo() {
        for (Map.Entry<String, UITheme.RoundedButton> entry : botonesSidebar.entrySet()) {
            boolean activo = entry.getKey().equals(tabActiva);
            UITheme.RoundedButton btn = entry.getValue();
            btn.setStyle(activo ? UITheme.RoundedButton.ButtonStyle.ACCENT_LIME : UITheme.RoundedButton.ButtonStyle.SECONDARY);
            btn.setIcon(iconosSidebar.get(entry.getKey()).apply(colorIconoSidebar(activo)));
        }
    }

    /**
     * Color del icono de un botón de la barra lateral.
     *
     * @param activo si el botón es el de la pestaña seleccionada
     * @return verde oscuro sobre el lima si está seleccionado; si no, verde de marca (modo claro) o blanco (modo oscuro)
     */
    private Color colorIconoSidebar(boolean activo) {
        if (activo) {
            return UITheme.getAccentLimeText();
        }
        return UITheme.isDarkMode() ? Color.WHITE : UITheme.getBrandPrimary();
    }

    // ==========================================
    // PESTAÑA 1: INVENTARIO (P09)
    // ==========================================
    /**
     * Construye la pestaña de inventario: tarjetas de resumen (total, activos, stock bajo y agotados), buscador, filtro por estado, botones (nuevo, editar, stock y borrar) y la tabla de ingredientes.
     */
    private void crearTabInventario() {
        panelInventario = new JPanel(new BorderLayout(0, 16));
        panelInventario.setOpaque(false);
        panelInventario.setBorder(BorderFactory.createEmptyBorder(20, 24, 20, 24));

        // 1. Fila de 4 KPIs superiores
        JPanel kpiGrid = new JPanel(new GridLayout(1, 4, 14, 0));
        kpiGrid.setOpaque(false);
        kpiGrid.setPreferredSize(new Dimension(960, 85));

        lblKpiTotal = new JLabel("0");
        lblKpiActivos = new JLabel("0");
        lblKpiBajoStock = new JLabel("0");
        lblKpiAgotados = new JLabel("0");

        kpiGrid.add(crearKpiCard("TOTAL INGREDIENTES", lblKpiTotal, UITheme.getTextPrimary()));
        kpiGrid.add(crearKpiCard("ACTIVOS EN CARTA", lblKpiActivos, UITheme.getAlertOkFg()));
        kpiGrid.add(crearKpiCard("STOCK BAJO", lblKpiBajoStock, UITheme.getAlertWarnFg()));
        kpiGrid.add(crearKpiCard("AGOTADOS", lblKpiAgotados, UITheme.getAlertErrFg()));

        panelInventario.add(kpiGrid, BorderLayout.NORTH);

        // 2. Centro: Barra de búsqueda, filtro de estado y botones CRUD
        JPanel centerInv = new JPanel(new BorderLayout(0, 12));
        centerInv.setOpaque(false);

        JPanel toolbar = new JPanel(new BorderLayout());
        toolbar.setOpaque(false);

        JPanel searchBox = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        searchBox.setOpaque(false);

        JLabel lblBuscar = new JLabel("Buscar:");
        lblBuscar.setFont(UITheme.FONT_SMALL_BOLD);
        lblBuscar.setForeground(UITheme.getTextSecondary());
        searchBox.add(lblBuscar);

        txtBuscarIngrediente = new JTextField(12);
        txtBuscarIngrediente.setFont(UITheme.FONT_BODY);
        UITheme.estilizarCampoTexto(txtBuscarIngrediente);
        txtBuscarIngrediente.setPreferredSize(new Dimension(150, 34));
        txtBuscarIngrediente.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) { cargarTablaIngredientes(); }
            @Override
            public void removeUpdate(DocumentEvent e) { cargarTablaIngredientes(); }
            @Override
            public void changedUpdate(DocumentEvent e) { cargarTablaIngredientes(); }
        });
        searchBox.add(txtBuscarIngrediente);

        JLabel lblFiltro = new JLabel("Estado:");
        lblFiltro.setFont(UITheme.FONT_SMALL_BOLD);
        lblFiltro.setForeground(UITheme.getTextSecondary());
        searchBox.add(lblFiltro);

        cmbFiltroEstado = new JComboBox<>(new String[] {
                "Todos los estados",
                "Activos",
                "Stock bajo (< 1000g)",
                "Agotados (0g)"
        });
        cmbFiltroEstado.setFont(UITheme.FONT_SMALL);
        UITheme.estilizarCombo(cmbFiltroEstado);
        cmbFiltroEstado.setPreferredSize(new Dimension(175, 34));
        cmbFiltroEstado.addActionListener(e -> cargarTablaIngredientes());
        searchBox.add(cmbFiltroEstado);

        UITheme.RoundedButton btnLimpiar = new UITheme.RoundedButton("Limpiar",
                UITheme.RoundedButton.ButtonStyle.SECONDARY, 12);
        btnLimpiar.setPreferredSize(new Dimension(80, 34));
        btnLimpiar.addActionListener(e -> {
            txtBuscarIngrediente.setText("");
            cmbFiltroEstado.setSelectedIndex(0);
            cargarTablaIngredientes();
        });
        searchBox.add(btnLimpiar);

        toolbar.add(searchBox, BorderLayout.WEST);

        // Botones de acción CRUD con Iconos Vectoriales
        JPanel actionsBox = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        actionsBox.setOpaque(false);

        UITheme.RoundedButton btnNuevo = new UITheme.RoundedButton("+ Nuevo", UITheme.RoundedButton.ButtonStyle.PRIMARY,
                14);
        btnNuevo.setPreferredSize(new Dimension(95, 36));
        btnNuevo.addActionListener(e -> abrirModalIngrediente(null));
        actionsBox.add(btnNuevo);

        UITheme.RoundedButton btnEditar = new UITheme.RoundedButton("Editar",
                UITheme.createPencilIcon(14, UITheme.getTextPrimary()), UITheme.RoundedButton.ButtonStyle.SECONDARY,
                14);
        btnEditar.setPreferredSize(new Dimension(95, 36));
        btnEditar.addActionListener(e -> editarIngredienteSeleccionado());
        actionsBox.add(btnEditar);

        UITheme.RoundedButton btnStock = new UITheme.RoundedButton("Stock",
                UITheme.createPencilIcon(14, UITheme.getTextPrimary()), UITheme.RoundedButton.ButtonStyle.SECONDARY,
                14);
        btnStock.setPreferredSize(new Dimension(95, 36));
        btnStock.addActionListener(e -> modificarStockSeleccionado());
        actionsBox.add(btnStock);

        UITheme.RoundedButton btnEliminar = new UITheme.RoundedButton("Borrar",
                UITheme.createTrashIcon(14, UITheme.getAlertErrFg()), UITheme.RoundedButton.ButtonStyle.DANGER, 14);
        btnEliminar.setPreferredSize(new Dimension(95, 36));
        btnEliminar.addActionListener(e -> eliminarIngredienteSeleccionado());
        actionsBox.add(btnEliminar);

        toolbar.add(actionsBox, BorderLayout.EAST);
        centerInv.add(toolbar, BorderLayout.NORTH);

        // Tabla de Ingredientes
        String[] columnas = { "ID", "Nombre", "Categoría", "Stock (g)", "Precio/100g", "Kcal/100g", "P/C/G (g)",
                "Activo", "Alérgenos" };
        modeloIngredientes = new DefaultTableModel(columnas, 0) {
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
        tablaIngredientes = new JTable(modeloIngredientes);
        configurarEstiloTabla(tablaIngredientes);

        JScrollPane scrollTabla = new JScrollPane(tablaIngredientes);
        scrollTabla.setOpaque(true);
        scrollTabla.setBackground(UITheme.getBgSurface());
        scrollTabla.getViewport().setOpaque(true);
        scrollTabla.getViewport().setBackground(UITheme.getBgSurface());
        scrollTabla.setBorder(BorderFactory.createLineBorder(UITheme.getBorderSubtle(), 1, true));
        centerInv.add(scrollTabla, BorderLayout.CENTER);

        panelInventario.add(centerInv, BorderLayout.CENTER);
    }

    /**
     * Crea una tarjeta de resumen con un título y un número grande.
     *
     * @param titulo   texto de la tarjeta
     * @param lblValor etiqueta del valor (se actualiza después)
     * @param fgValor  color del número
     * @return tarjeta
     */
    private JPanel crearKpiCard(String titulo, JLabel lblValor, Color fgValor) {
        UITheme.RoundedPanel card = new UITheme.RoundedPanel(16, UITheme.getBgSurface());
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBorder(BorderFactory.createEmptyBorder(12, 16, 12, 16));

        JLabel t = new JLabel(titulo);
        t.setFont(UITheme.FONT_MICRO);
        t.setForeground(UITheme.getTextSecondary());
        card.add(t);

        card.add(Box.createVerticalStrut(4));

        lblValor.setFont(new Font("Segoe UI", Font.BOLD, 24));
        lblValor.setForeground(fgValor);
        card.add(lblValor);

        return card;
    }

    /**
     * Rellena la tabla de ingredientes desde la base de datos, aplicando el buscador y el filtro de estado, y actualiza las tarjetas de resumen.
     */
    private void cargarTablaIngredientes() {
        if (modeloIngredientes == null)
            return;
        modeloIngredientes.setRowCount(0);

        List<Ingrediente> ingredientes = adminController.listarTodosIngredientes();
        Collator collator = Collator.getInstance(new Locale("es", "ES"));
        collator.setStrength(Collator.PRIMARY);
        ingredientes.sort((a, b) -> collator.compare(
                a.getNombre() != null ? a.getNombre() : "",
                b.getNombre() != null ? b.getNombre() : ""));
        ingredientesCache = ingredientes;
        String filtroTexto = (txtBuscarIngrediente != null)
                ? normalizarTexto(txtBuscarIngrediente.getText().trim())
                : "";
        String filtroEstado = (cmbFiltroEstado != null && cmbFiltroEstado.getSelectedItem() != null)
                ? (String) cmbFiltroEstado.getSelectedItem()
                : "Todos los estados";

        int total = 0;
        int activos = 0;
        int bajoStock = 0;
        int agotados = 0;

        for (Ingrediente ing : ingredientes) {
            total++;
            if (ing.isActivo())
                activos++;
            if (ing.getStockDisponibleG() <= 0)
                agotados++;
            else if (ing.getStockDisponibleG() < 1000)
                bajoStock++;

            // Filtro por texto en tiempo real (sin distinción de mayúsculas ni acentos)
            if (!filtroTexto.isEmpty()
                    && !normalizarTexto(ing.getNombre()).contains(filtroTexto)
                    && !normalizarTexto(ing.getCategoria()).contains(filtroTexto)) {
                continue;
            }

            // Filtro por estado
            if ("Activos".equals(filtroEstado) && !ing.isActivo()) {
                continue;
            }
            if ("Stock bajo (< 1000g)".equals(filtroEstado)
                    && (ing.getStockDisponibleG() <= 0 || ing.getStockDisponibleG() >= 1000)) {
                continue;
            }
            if ("Agotados (0g)".equals(filtroEstado) && ing.getStockDisponibleG() > 0) {
                continue;
            }

            StringBuilder sbAl = new StringBuilder();
            if (ing.getAlergenos() != null) {
                for (int i = 0; i < ing.getAlergenos().size(); i++) {
                    sbAl.append(ing.getAlergenos().get(i).getNombre());
                    if (i < ing.getAlergenos().size() - 1)
                        sbAl.append(", ");
                }
            }

            modeloIngredientes.addRow(new Object[] {
                    ing.getIdIngrediente(),
                    ing.getNombre(),
                    ing.getCategoria(),
                    ing.getStockDisponibleG() + " g",
                    String.format("%.2f €", ing.getPrecio100g()),
                    String.format("%.0f", ing.getCalorias100g()),
                    String.format("%.0f / %.0f / %.0f", ing.getProteinas100g(), ing.getCarbohidratos100g(),
                            ing.getGrasas100g()),
                    ing.isActivo() ? "Sí" : "No",
                    sbAl.length() > 0 ? sbAl.toString() : "Ninguno"
            });
        }

        if (lblKpiTotal != null)
            lblKpiTotal.setText(String.valueOf(total));
        if (lblKpiActivos != null)
            lblKpiActivos.setText(String.valueOf(activos));
        if (lblKpiBajoStock != null)
            lblKpiBajoStock.setText(String.valueOf(bajoStock));
        if (lblKpiAgotados != null)
            lblKpiAgotados.setText(String.valueOf(agotados));
    }

    /**
     * Abre el formulario de edición con el ingrediente seleccionado en la tabla. Si no hay ninguno, avisa.
     */
    private void editarIngredienteSeleccionado() {
        int fila = tablaIngredientes.getSelectedRow();
        if (fila < 0) {
            UITheme.mostrarMensaje(this, "Selecciona un ingrediente de la tabla.", "Aviso",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }
        int id = (int) modeloIngredientes.getValueAt(tablaIngredientes.convertRowIndexToModel(fila), 0);
        Ingrediente seleccionado = null;
        if (ingredientesCache != null) {
            for (Ingrediente ing : ingredientesCache) {
                if (ing.getIdIngrediente() == id) {
                    seleccionado = ing;
                    break;
                }
            }
        }
        if (seleccionado != null) {
            abrirModalIngrediente(seleccionado);
        }
    }

    /** Pide la nueva cantidad de stock (en gramos) del ingrediente seleccionado y la guarda. */
    private void modificarStockSeleccionado() {
        int fila = tablaIngredientes.getSelectedRow();
        if (fila < 0) {
            UITheme.mostrarMensaje(this, "Selecciona un ingrediente de la tabla.", "Aviso",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        int id = (int) modeloIngredientes.getValueAt(tablaIngredientes.convertRowIndexToModel(fila), 0);
        String nombre = (String) modeloIngredientes.getValueAt(tablaIngredientes.convertRowIndexToModel(fila), 1);

        String input = UITheme.mostrarEntrada(this,
                "Nuevo stock en gramos para '" + nombre + "':",
                "Modificar Stock");

        if (input != null && !input.trim().isEmpty()) {
            try {
                int gramos = Integer.parseInt(input.trim());
                if (gramos >= 0) {
                    adminController.actualizarStock(id, gramos);
                    cargarTablaIngredientes();
                } else {
                    UITheme.mostrarMensaje(this, "El stock debe ser mayor o igual a 0.", "Error",
                            JOptionPane.ERROR_MESSAGE);
                }
            } catch (NumberFormatException ex) {
                UITheme.mostrarMensaje(this, "Introduce un número entero válido.", "Error",
                        JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    /**
     * Pide confirmación y da de baja el ingrediente seleccionado (borrado lógico: deja de mostrarse, pero no se borra de la base de datos).
     */
    private void eliminarIngredienteSeleccionado() {
        int fila = tablaIngredientes.getSelectedRow();
        if (fila < 0) {
            UITheme.mostrarMensaje(this, "Selecciona un ingrediente de la tabla.", "Aviso",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        int id = (int) modeloIngredientes.getValueAt(tablaIngredientes.convertRowIndexToModel(fila), 0);
        String nombre = (String) modeloIngredientes.getValueAt(tablaIngredientes.convertRowIndexToModel(fila), 1);

        boolean confirm = UITheme.mostrarConfirmacion(this,
                "¿Deseas eliminar o desactivar el ingrediente '" + nombre
                        + "'?\nSi tiene pedidos históricos, se desactivará de la carta sin borrar el historial.",
                "Confirmar Borrado",
                true);

        if (confirm) {
            adminController.eliminarODesactivarIngrediente(id);
            cargarTablaIngredientes();
        }
    }

    /**
     * Abre el formulario para crear o editar un ingrediente: nombre, categoría, precio, macros por 100 g, stock y alérgenos.
     * Al guardar valida los datos y llama al controlador.
     *
     * @param ingEditar ingrediente a editar, o {@code null} para crear uno nuevo
     */
    private void abrirModalIngrediente(Ingrediente ingEditar) {
        boolean editando = ingEditar != null;
        JDialog dialog = UITheme.crearDialogoModal(this, editando ? "Editar Ingrediente" : "Nuevo Ingrediente");

        JTextField txtNombre = new JTextField(editando ? ingEditar.getNombre() : "");
        JComboBox<String> cmbCat = new JComboBox<>(new String[] { "Base", "Proteína", "Vegetal", "Topping", "Salsa" });
        if (editando) {
            cmbCat.setSelectedItem(ingEditar.getCategoria());
        }
        JTextField txtCal = new JTextField(editando ? formatearDecimal(ingEditar.getCalorias100g()) : "100");
        JTextField txtProt = new JTextField(editando ? formatearDecimal(ingEditar.getProteinas100g()) : "10");
        JTextField txtCarb = new JTextField(editando ? formatearDecimal(ingEditar.getCarbohidratos100g()) : "10");
        JTextField txtGras = new JTextField(editando ? formatearDecimal(ingEditar.getGrasas100g()) : "2");
        JTextField txtPrecio = new JTextField(editando ? formatearDecimal(ingEditar.getPrecio100g()) : "1.00");
        JTextField txtStock = new JTextField(editando ? String.valueOf(ingEditar.getStockDisponibleG()) : "5000");
        JCheckBox chkActivo = new JCheckBox("Activo en carta", !editando || ingEditar.isActivo());

        for (JTextField campo : new JTextField[] { txtNombre, txtCal, txtProt, txtCarb, txtGras, txtPrecio, txtStock }) {
            UITheme.estilizarCampoFormulario(campo);
        }
        UITheme.estilizarCombo(cmbCat);
        cmbCat.setFont(UITheme.FONT_BODY);
        cmbCat.setPreferredSize(new Dimension(0, 38));
        UITheme.estilizarCheckBox(chkActivo);

        // Contenido: nombre a ancho completo y el resto de campos en dos columnas
        JPanel contenido = new JPanel(new BorderLayout(0, 14));
        contenido.add(UITheme.crearGrupoCampo("Nombre del ingrediente", txtNombre), BorderLayout.NORTH);

        JPanel grid = new JPanel(new GridLayout(0, 2, 16, 14));
        grid.setOpaque(false);
        grid.add(UITheme.crearGrupoCampo("Categoría", cmbCat));
        grid.add(UITheme.crearGrupoCampo("Estado", chkActivo));
        grid.add(UITheme.crearGrupoCampo("Calorías (kcal / 100 g)", txtCal));
        grid.add(UITheme.crearGrupoCampo("Proteínas (g / 100 g)", txtProt));
        grid.add(UITheme.crearGrupoCampo("Carbohidratos (g / 100 g)", txtCarb));
        grid.add(UITheme.crearGrupoCampo("Grasas (g / 100 g)", txtGras));
        grid.add(UITheme.crearGrupoCampo("Precio (€ / 100 g)", txtPrecio));
        grid.add(UITheme.crearGrupoCampo("Stock disponible (g)", txtStock));
        contenido.add(grid, BorderLayout.CENTER);

        UITheme.RoundedButton btnCancelar = new UITheme.RoundedButton("Cancelar",
                UITheme.RoundedButton.ButtonStyle.SECONDARY, 14);
        btnCancelar.setPreferredSize(new Dimension(110, 38));
        btnCancelar.addActionListener(e -> dialog.dispose());

        UITheme.RoundedButton btnGuardar = new UITheme.RoundedButton(
                editando ? "Guardar cambios" : "Crear ingrediente",
                UITheme.createCheckIcon(14, Color.WHITE), UITheme.RoundedButton.ButtonStyle.PRIMARY, 14);
        btnGuardar.setPreferredSize(new Dimension(170, 38));
        btnGuardar.addActionListener(e -> {
            try {
                Ingrediente ing = new Ingrediente(
                        editando ? ingEditar.getIdIngrediente() : 0,
                        txtNombre.getText().trim(),
                        (String) cmbCat.getSelectedItem(),
                        Double.parseDouble(txtCal.getText().trim().replace(",", ".")),
                        Double.parseDouble(txtProt.getText().trim().replace(",", ".")),
                        Double.parseDouble(txtCarb.getText().trim().replace(",", ".")),
                        Double.parseDouble(txtGras.getText().trim().replace(",", ".")),
                        Double.parseDouble(txtPrecio.getText().trim().replace(",", ".")),
                        Integer.parseInt(txtStock.getText().trim()),
                        chkActivo.isSelected());

                boolean ok;
                if (editando) {
                    // El formulario no edita alérgenos: se conservan los que ya tenía el ingrediente
                    if (ingEditar.getAlergenos() != null) {
                        ing.getAlergenos().addAll(ingEditar.getAlergenos());
                    }
                    ok = adminController.actualizarIngrediente(ing);
                } else {
                    ok = adminController.guardarIngrediente(ing);
                }
                if (!ok) {
                    UITheme.mostrarMensaje(dialog, "No se pudo guardar el ingrediente en la base de datos.",
                            "Error", JOptionPane.ERROR_MESSAGE);
                    return;
                }
                dialog.dispose();
                cargarTablaIngredientes();
            } catch (NumberFormatException ex) {
                UITheme.mostrarMensaje(dialog,
                        "Revisa los valores numéricos: calorías, macros y precio admiten decimales y el stock debe ser un número entero.",
                        "Datos no válidos", JOptionPane.ERROR_MESSAGE);
            } catch (Exception ex) {
                UITheme.mostrarMensaje(dialog, "Error en los datos introducidos: " + ex.getMessage(), "Error",
                        JOptionPane.ERROR_MESSAGE);
            }
        });

        String subtitulo = editando
                ? "Modifica los valores nutricionales, el precio y el stock de este ingrediente."
                : "Añade un alimento al inventario con sus valores por cada 100 g.";
        Icon icono = editando
                ? UITheme.createPencilIcon(20, UITheme.getBrandPrimary())
                : UITheme.createBowlIcon(22, UITheme.getBrandPrimary());

        UITheme.RoundedPanel root = UITheme.crearPanelFormulario(
                editando ? "Editar ingrediente" : "Nuevo ingrediente", subtitulo, icono,
                contenido, btnCancelar, btnGuardar);
        dialog.setContentPane(root);
        dialog.getRootPane().setDefaultButton(btnGuardar);
        dialog.pack();
        dialog.setSize(Math.max(540, dialog.getWidth()), dialog.getHeight());
        dialog.setLocationRelativeTo(this);
        dialog.setVisible(true);
    }

    // ==========================================
    // PESTAÑA 2: COMANDAS COCINA (KANBAN P10)
    // ==========================================
    /**
     * Construye la pestaña de cocina: tablero con tres columnas (Pendientes, En preparación, Servidas) y botón actualizar.
     */
    private void crearTabCocina() {
        panelComandasCocina = new JPanel(new BorderLayout(0, 16));
        panelComandasCocina.setOpaque(false);
        panelComandasCocina.setBorder(BorderFactory.createEmptyBorder(20, 24, 20, 24));

        // Header
        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);

        JLabel lblTit = new JLabel("Tablero de Cocina");
        lblTit.setFont(UITheme.FONT_TITLE_LG);
        lblTit.setForeground(UITheme.getTextPrimary());
        header.add(lblTit, BorderLayout.WEST);

        UITheme.RoundedButton btnRefresh = new UITheme.RoundedButton("Actualizar",
                UITheme.createRefreshIcon(14, UITheme.getTextPrimary()), UITheme.RoundedButton.ButtonStyle.SECONDARY,
                14);
        btnRefresh.setPreferredSize(new Dimension(130, 36));
        btnRefresh.addActionListener(e -> cargarTableroKanban());
        header.add(btnRefresh, BorderLayout.EAST);

        panelComandasCocina.add(header, BorderLayout.NORTH);

        // Tablero de 3 Columnas
        JPanel kanbanGrid = new JPanel(new GridLayout(1, 3, 16, 0));
        kanbanGrid.setOpaque(false);

        colPendientes = new JPanel();
        colPendientes.setLayout(new BoxLayout(colPendientes, BoxLayout.Y_AXIS));
        colPendientes.setOpaque(false);

        colPreparacion = new JPanel();
        colPreparacion.setLayout(new BoxLayout(colPreparacion, BoxLayout.Y_AXIS));
        colPreparacion.setOpaque(false);

        colServidos = new JPanel();
        colServidos.setLayout(new BoxLayout(colServidos, BoxLayout.Y_AXIS));
        colServidos.setOpaque(false);

        lblCountPendientes = new JLabel("0");
        lblCountPreparacion = new JLabel("0");
        lblCountServidos = new JLabel("0");

        kanbanGrid.add(crearColumnaKanban("PENDIENTES", colPendientes, lblCountPendientes, UITheme.getAlertWarnFg()));
        kanbanGrid.add(
                crearColumnaKanban("EN PREPARACIÓN", colPreparacion, lblCountPreparacion, UITheme.getBrandPrimary()));
        kanbanGrid.add(crearColumnaKanban("SERVIDOS", colServidos, lblCountServidos, UITheme.getAlertOkFg()));

        panelComandasCocina.add(kanbanGrid, BorderLayout.CENTER);
    }

    /**
     * Crea una columna del tablero de cocina con su título y contador.
     *
     * @param titulo       título de la columna
     * @param contentPanel panel donde irán las tarjetas
     * @param lblBadge     etiqueta del contador
     * @param fg           color del título
     * @return columna del tablero
     */
    private JPanel crearColumnaKanban(String titulo, JPanel contentPanel, JLabel lblBadge, Color fg) {
        UITheme.RoundedPanel col = new UITheme.RoundedPanel(18, UITheme.getBgSurfaceAlt());
        col.setLayout(new BorderLayout(0, 10));
        col.setBorder(BorderFactory.createEmptyBorder(14, 14, 14, 14));

        JPanel h = new JPanel(new BorderLayout());
        h.setOpaque(false);
        JLabel t = new JLabel(titulo);
        t.setFont(UITheme.FONT_SMALL_BOLD);
        t.setForeground(fg);
        h.add(t, BorderLayout.WEST);

        lblBadge.setFont(UITheme.FONT_SMALL_BOLD);
        lblBadge.setForeground(fg);
        h.add(lblBadge, BorderLayout.EAST);
        col.add(h, BorderLayout.NORTH);

        JScrollPane scroll = new JScrollPane(contentPanel);
        scroll.setOpaque(false);
        scroll.getViewport().setOpaque(false);
        scroll.setBorder(null);
        scroll.getVerticalScrollBar().setUnitIncrement(14);
        col.add(scroll, BorderLayout.CENTER);

        return col;
    }

    /** Reparte las comandas en las columnas del tablero según su estado y actualiza los contadores. */
    private void cargarTableroKanban() {
        if (colPendientes == null || colPreparacion == null || colServidos == null)
            return;
        colPendientes.removeAll();
        colPreparacion.removeAll();
        colServidos.removeAll();

        List<Comanda> comandas = adminController.listarComandas();
        int cPend = 0, cPrep = 0, cServ = 0;

        for (Comanda c : comandas) {
            String est = c.getEstado();
            JPanel card = crearTarjetaComandaKanban(c);

            if ("PENDIENTE".equalsIgnoreCase(est)) {
                colPendientes.add(card);
                colPendientes.add(Box.createVerticalStrut(10));
                cPend++;
            } else if ("EN_PREPARACION".equalsIgnoreCase(est)) {
                colPreparacion.add(card);
                colPreparacion.add(Box.createVerticalStrut(10));
                cPrep++;
            } else if ("SERVIDO".equalsIgnoreCase(est)) {
                colServidos.add(card);
                colServidos.add(Box.createVerticalStrut(10));
                cServ++;
            }
        }

        lblCountPendientes.setText(String.valueOf(cPend));
        lblCountPreparacion.setText(String.valueOf(cPrep));
        lblCountServidos.setText(String.valueOf(cServ));

        colPendientes.revalidate();
        colPendientes.repaint();
        colPreparacion.revalidate();
        colPreparacion.repaint();
        colServidos.revalidate();
        colServidos.repaint();
    }

    /**
     * Crea la tarjeta de una comanda en el tablero de cocina: número, mesa, importe, productos y botón para pasar al siguiente estado ("Cocinar" o "Servir").
     *
     * @param c comanda
     * @return tarjeta de la comanda
     */
    private JPanel crearTarjetaComandaKanban(Comanda c) {
        UITheme.RoundedPanel card = new UITheme.RoundedPanel(14, UITheme.getBgSurface());
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBorder(BorderFactory.createEmptyBorder(12, 14, 12, 14));
        card.setMaximumSize(new Dimension(320, 150));

        JPanel row1 = new JPanel(new BorderLayout());
        row1.setOpaque(false);
        JLabel lblId = new JLabel("Comanda #" + c.getIdComanda());
        lblId.setFont(UITheme.FONT_BODY_BOLD);
        lblId.setForeground(UITheme.getTextPrimary());
        JLabel lblMesa = new JLabel("Mesa " + String.format("%02d", c.getNumeroMesa()));
        lblMesa.setFont(UITheme.FONT_SMALL_BOLD);
        lblMesa.setForeground(UITheme.getBrandPrimary());
        row1.add(lblId, BorderLayout.WEST);
        row1.add(lblMesa, BorderLayout.EAST);
        card.add(row1);

        card.add(Box.createVerticalStrut(6));

        JLabel lblTotal = new JLabel("Importe: " + String.format("%.2f €", c.calcularPrecioTotalComanda()));
        lblTotal.setFont(UITheme.FONT_SMALL);
        lblTotal.setForeground(UITheme.getTextSecondary());
        card.add(lblTotal);

        card.add(Box.createVerticalStrut(10));

        // Botones de transición de estado
        JPanel btnBox = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
        btnBox.setOpaque(false);

        if ("PENDIENTE".equalsIgnoreCase(c.getEstado())) {
            UITheme.RoundedButton btnPrep = new UITheme.RoundedButton("Cocinar  →",
                    UITheme.RoundedButton.ButtonStyle.PRIMARY, 10);
            btnPrep.setPreferredSize(new Dimension(90, 28));
            btnPrep.setFont(UITheme.FONT_MICRO);
            btnPrep.addActionListener(e -> {
                adminController.actualizarEstadoComanda(c.getIdComanda(), "EN_PREPARACION");
                cargarTableroKanban();
            });
            btnBox.add(btnPrep);
        } else if ("EN_PREPARACION".equalsIgnoreCase(c.getEstado())) {
            UITheme.RoundedButton btnServ = new UITheme.RoundedButton("Servir",
                    UITheme.createCheckIcon(12, Color.WHITE), UITheme.RoundedButton.ButtonStyle.ACCENT_LIME, 10);
            btnServ.setPreferredSize(new Dimension(84, 28));
            btnServ.setFont(UITheme.FONT_MICRO);
            btnServ.addActionListener(e -> {
                adminController.actualizarEstadoComanda(c.getIdComanda(), "SERVIDO");
                cargarTableroKanban();
            });
            btnBox.add(btnServ);
        }

        card.add(btnBox);
        return card;
    }

    // ==========================================
    // PESTAÑA 3: PLATOS FIJOS (CU-08)
    // ==========================================
    /**
     * Construye la pestaña de platos fijos: botones (nuevo, editar, disponibilidad, eliminar) y la tabla de platos.
     */
    private void crearTabPlatosFijos() {
        panelPlatosFijos = new JPanel(new BorderLayout(0, 16));
        panelPlatosFijos.setOpaque(false);
        panelPlatosFijos.setBorder(BorderFactory.createEmptyBorder(20, 24, 20, 24));

        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);

        JLabel lblTit = new JLabel("Mantenimiento de Platos Fijos de la Carta");
        lblTit.setFont(UITheme.FONT_TITLE_LG);
        lblTit.setForeground(UITheme.getTextPrimary());
        header.add(lblTit, BorderLayout.WEST);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        actions.setOpaque(false);

        UITheme.RoundedButton btnNuevoPlato = new UITheme.RoundedButton("+ Nuevo",
                UITheme.RoundedButton.ButtonStyle.PRIMARY, 14);
        btnNuevoPlato.setPreferredSize(new Dimension(95, 36));
        btnNuevoPlato.addActionListener(e -> abrirModalPlatoFijo(null));
        actions.add(btnNuevoPlato);

        UITheme.RoundedButton btnEditarPlato = new UITheme.RoundedButton("Editar",
                UITheme.createPencilIcon(14, UITheme.getTextPrimary()), UITheme.RoundedButton.ButtonStyle.SECONDARY,
                14);
        btnEditarPlato.setPreferredSize(new Dimension(95, 36));
        btnEditarPlato.addActionListener(e -> editarPlatoSeleccionado());
        actions.add(btnEditarPlato);

        UITheme.RoundedButton btnToggleDisp = new UITheme.RoundedButton("Disponibilidad",
                UITheme.createRefreshIcon(14, UITheme.getTextPrimary()), UITheme.RoundedButton.ButtonStyle.SECONDARY,
                14);
        btnToggleDisp.setPreferredSize(new Dimension(140, 36));
        btnToggleDisp.addActionListener(e -> toggleDisponibilidadPlatoSeleccionado());
        actions.add(btnToggleDisp);

        UITheme.RoundedButton btnBorrarPlato = new UITheme.RoundedButton("Borrar",
                UITheme.createTrashIcon(14, UITheme.getAlertErrFg()), UITheme.RoundedButton.ButtonStyle.DANGER, 14);
        btnBorrarPlato.setPreferredSize(new Dimension(95, 36));
        btnBorrarPlato.addActionListener(e -> eliminarPlatoSeleccionado());
        actions.add(btnBorrarPlato);

        header.add(actions, BorderLayout.EAST);
        panelPlatosFijos.add(header, BorderLayout.NORTH);

        String[] cols = { "ID", "Nombre", "Descripción", "Precio (€)", "Calorías", "Disponible" };
        modeloPlatos = new DefaultTableModel(cols, 0) {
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
        tablaPlatos = new JTable(modeloPlatos);
        configurarEstiloTabla(tablaPlatos);
        configurarColumnaDisponibilidad();

        JScrollPane scroll = new JScrollPane(tablaPlatos);
        scroll.setOpaque(true);
        scroll.setBackground(UITheme.getBgSurface());
        scroll.getViewport().setOpaque(true);
        scroll.getViewport().setBackground(UITheme.getBgSurface());
        scroll.setBorder(BorderFactory.createLineBorder(UITheme.getBorderSubtle(), 1, true));
        panelPlatosFijos.add(scroll, BorderLayout.CENTER);
    }

    /**
     * Rellena la tabla de platos fijos. La columna "Disponible" explica el motivo si no se puede pedir
     * (apagado a mano, sin stock de un ingrediente o receta vacía).
     */
    private void cargarTablaPlatosFijos() {
        if (modeloPlatos == null)
            return;
        modeloPlatos.setRowCount(0);

        platosFijosCache = adminController.listarTodosPlatosFijos();
        Collator collator = Collator.getInstance(new Locale("es", "ES"));
        collator.setStrength(Collator.PRIMARY);
        platosFijosCache.sort((a, b) -> collator.compare(
                a.getNombre() != null ? a.getNombre() : "",
                b.getNombre() != null ? b.getNombre() : ""));
        for (PlatoFijo p : platosFijosCache) {
            modeloPlatos.addRow(new Object[] {
                    p.getIdPlatoFijo(),
                    p.getNombre(),
                    p.getDescripcion(),
                    String.format("%.2f €", p.getPrecioBase()),
                    String.format("%.0f kcal", p.getCaloriasTotales()),
                    textoDisponibilidad(p)
            });
        }
    }

    /** Abre el formulario de edición con el plato seleccionado en la tabla. Si no hay ninguno, avisa. */
    private void editarPlatoSeleccionado() {
        int fila = tablaPlatos.getSelectedRow();
        if (fila < 0) {
            UITheme.mostrarMensaje(this, "Selecciona un plato fijo de la tabla.", "Aviso",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }
        int id = (int) modeloPlatos.getValueAt(tablaPlatos.convertRowIndexToModel(fila), 0);
        PlatoFijo seleccionado = null;
        if (platosFijosCache != null) {
            for (PlatoFijo p : platosFijosCache) {
                if (p.getIdPlatoFijo() == id) {
                    seleccionado = p;
                    break;
                }
            }
        }
        if (seleccionado != null) {
            abrirModalPlatoFijo(seleccionado);
        }
    }

    /** Pide confirmación y da de baja el plato seleccionado (borrado lógico). */
    private void eliminarPlatoSeleccionado() {
        int fila = tablaPlatos.getSelectedRow();
        if (fila < 0) {
            UITheme.mostrarMensaje(this, "Selecciona un plato fijo de la tabla.", "Aviso",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }
        int modelRow = tablaPlatos.convertRowIndexToModel(fila);
        int id = (int) modeloPlatos.getValueAt(modelRow, 0);
        String nombre = (String) modeloPlatos.getValueAt(modelRow, 1);

        boolean confirm = UITheme.mostrarConfirmacion(this,
                "¿Deseas eliminar el plato fijo '" + nombre + "'?\n"
                        + "Si no tiene pedidos previos se borrará para siempre; si ya fue pedido en alguna comanda se ocultará de la carta.",
                "Confirmar Borrado de Plato Fijo",
                true);

        if (confirm) {
            adminController.eliminarODesactivarPlatoFijo(id);
            cargarTablaPlatosFijos();
        }
    }

    /**
     * Abre el formulario para crear o editar un plato fijo: nombre, descripción, precio e ingredientes con sus gramos.
     * La lista de ingredientes tiene buscador, muestra primero los ya elegidos, cuenta los seleccionados y permite ver solo esos.
     *
     * @param platoEditar plato a editar, o {@code null} para crear uno nuevo
     */
    private void abrirModalPlatoFijo(PlatoFijo platoEditar) {
        boolean editando = platoEditar != null;
        JDialog dialog = UITheme.crearDialogoModal(this, editando ? "Editar Plato Fijo" : "Nuevo Plato Fijo");

        JTextField txtNombre = new JTextField(editando ? platoEditar.getNombre() : "");
        JTextField txtPrecio = new JTextField(editando ? formatearDecimal(platoEditar.getPrecioBase()) : "12.50");
        // Interruptor del admin: decide si el plato está en la carta. El stock se comprueba aparte (ver lblEstadoReal)
        JCheckBox chkDisponible = new JCheckBox("Activo en carta", !editando || platoEditar.isDisponible());
        chkDisponible.setToolTipText("Desmárcalo para retirar el plato de la carta aunque haya stock.");
        // Lo que el admin ha decidido. Mientras falte stock la casilla se bloquea y se ve desmarcada,
        // pero se guarda esta decisión: así el plato vuelve solo a la carta al reponer el stock
        boolean[] decisionAdmin = { chkDisponible.isSelected() };
        UITheme.estilizarCampoFormulario(txtNombre);
        UITheme.estilizarCampoFormulario(txtPrecio);
        UITheme.estilizarCheckBox(chkDisponible);

        JTextArea txtDesc = new JTextArea(
                editando && platoEditar.getDescripcion() != null ? platoEditar.getDescripcion() : "", 3, 30);
        txtDesc.setLineWrap(true);
        txtDesc.setWrapStyleWord(true);
        txtDesc.setFont(UITheme.FONT_BODY);
        UITheme.estilizarCampoTexto(txtDesc);
        txtDesc.setBorder(BorderFactory.createEmptyBorder(8, 12, 8, 12));
        JScrollPane scrollDesc = UITheme.crearScrollFormulario(txtDesc);
        scrollDesc.setPreferredSize(new Dimension(0, 62));

        // Cabecera del formulario: nombre, precio/estado y descripción
        JPanel datos = new JPanel(new BorderLayout(0, 14));
        datos.setOpaque(false);
        datos.add(UITheme.crearGrupoCampo("Nombre del plato", txtNombre), BorderLayout.NORTH);

        JPanel fila = new JPanel(new GridLayout(1, 2, 16, 0));
        fila.setOpaque(false);
        fila.add(UITheme.crearGrupoCampo("Precio base (€)", txtPrecio));
        // Debajo del interruptor se indica si el plato se puede pedir de verdad ahora mismo (stock incluido)
        JLabel lblEstadoReal = new JLabel(" ");
        lblEstadoReal.setFont(UITheme.FONT_SMALL_BOLD);
        lblEstadoReal.setBorder(BorderFactory.createEmptyBorder(2, 2, 0, 0));
        JPanel estadoBox = new JPanel();
        estadoBox.setLayout(new BoxLayout(estadoBox, BoxLayout.Y_AXIS));
        estadoBox.setOpaque(false);
        chkDisponible.setAlignmentX(Component.LEFT_ALIGNMENT);
        lblEstadoReal.setAlignmentX(Component.LEFT_ALIGNMENT);
        estadoBox.add(chkDisponible);
        estadoBox.add(lblEstadoReal);
        fila.add(UITheme.crearGrupoCampo("Estado", estadoBox));
        datos.add(fila, BorderLayout.CENTER);
        datos.add(UITheme.crearGrupoCampo("Descripción", scrollDesc), BorderLayout.SOUTH);

        // Selector de ingredientes base con gramaje
        Map<Integer, Integer> gramosActuales = new HashMap<>();
        if (editando && platoEditar.getIngredientesBase() != null) {
            for (LineaBol lb : platoEditar.getIngredientesBase()) {
                if (lb.getIngrediente() != null) {
                    gramosActuales.put(lb.getIngrediente().getIdIngrediente(), lb.getCantidadGramos());
                }
            }
        }

        List<Ingrediente> todosIngredientes = adminController.listarTodosIngredientes();
        JPanel ingListPanel = new JPanel();
        ingListPanel.setLayout(new BoxLayout(ingListPanel, BoxLayout.Y_AXIS));
        ingListPanel.setOpaque(false);
        ingListPanel.setBorder(BorderFactory.createEmptyBorder(6, 10, 6, 6));

        Map<Ingrediente, JCheckBox> checksIng = new HashMap<>();
        Map<Ingrediente, JSpinner> spinnersIng = new HashMap<>();
        Map<Ingrediente, JPanel> filasIng = new java.util.LinkedHashMap<>();

        JLabel lblContador = new JLabel();
        lblContador.setFont(UITheme.FONT_SMALL_BOLD);
        lblContador.setForeground(UITheme.getBrandPrimary());
        Runnable actualizarContador = () -> {
            long n = checksIng.values().stream().filter(JCheckBox::isSelected).count();
            lblContador.setText(n == 1 ? "1 seleccionado" : n + " seleccionados");
            actualizarEstadoRealPlato(lblEstadoReal, chkDisponible, decisionAdmin[0], checksIng, spinnersIng);
        };
        chkDisponible.addActionListener(e -> {
            if (chkDisponible.isEnabled()) {
                decisionAdmin[0] = chkDisponible.isSelected();
            }
            actualizarContador.run();
        });
        // "Ver detalle" junto al aviso: abre la lista de ingredientes que faltan con los gramos
        lblEstadoReal.addMouseListener(new java.awt.event.MouseAdapter() {
            /**
             * Si el aviso es de falta de stock, muestra el detalle de lo que falta.
             *
             * @param e evento de ratón
             */
            @Override
            public void mouseClicked(java.awt.event.MouseEvent e) {
                List<LineaBol> receta = new java.util.ArrayList<>();
                for (Map.Entry<Ingrediente, JCheckBox> entry : checksIng.entrySet()) {
                    if (entry.getValue().isSelected()) {
                        receta.add(new LineaBol(entry.getKey(), (Integer) spinnersIng.get(entry.getKey()).getValue()));
                    }
                }
                if (!chkDisponible.isEnabled()) {
                    mostrarDetalleFaltaStock(txtNombre.getText().trim(), receta);
                }
            }
        });

        for (Ingrediente ing : todosIngredientes) {
            JPanel row = new JPanel(new BorderLayout(10, 0));
            row.setOpaque(false);
            row.setBorder(BorderFactory.createEmptyBorder(4, 0, 4, 0));
            row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));

            boolean seleccionado = gramosActuales.containsKey(ing.getIdIngrediente());
            int gramos = seleccionado ? gramosActuales.get(ing.getIdIngrediente()) : 100;

            JCheckBox chk = new JCheckBox(ing.getNombre(), seleccionado);
            UITheme.estilizarCheckBox(chk);
            chk.setFont(UITheme.FONT_BODY);

            JLabel lblCat = new JLabel(ing.getCategoria());
            lblCat.setFont(UITheme.FONT_SMALL);
            lblCat.setForeground(UITheme.getTextMuted());

            JSpinner spn = new JSpinner(new SpinnerNumberModel(Math.max(1, Math.min(500, gramos)), 1, 500, 10));
            UITheme.estilizarSpinner(spn);
            spn.setPreferredSize(new Dimension(78, 28));
            spn.setEnabled(seleccionado);
            chk.addActionListener(e -> {
                spn.setEnabled(chk.isSelected());
                actualizarContador.run();
            });
            // Cambiar los gramos de la receta también puede hacer que falte stock
            spn.addChangeListener(e -> actualizarContador.run());

            JLabel lblG = new JLabel("g");
            lblG.setFont(UITheme.FONT_SMALL_BOLD);
            lblG.setForeground(UITheme.getTextSecondary());

            JPanel derecha = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
            derecha.setOpaque(false);
            derecha.add(lblCat);
            derecha.add(spn);
            derecha.add(lblG);

            row.add(chk, BorderLayout.CENTER);
            row.add(derecha, BorderLayout.EAST);
            filasIng.put(ing, row);

            checksIng.put(ing, chk);
            spinnersIng.put(ing, spn);
        }

        actualizarContador.run();

        JScrollPane scrollIng = UITheme.crearScrollFormulario(ingListPanel);
        scrollIng.setPreferredSize(new Dimension(0, 210));

        // Buscador y filtro "solo seleccionados"
        JTextField txtBuscarIng = UITheme.crearCampoBusqueda("Buscar ingrediente o categoría…");
        JCheckBox chkSoloSel = new JCheckBox("Solo seleccionados");
        UITheme.estilizarCheckBox(chkSoloSel);
        chkSoloSel.setFont(UITheme.FONT_SMALL_BOLD);

        Collator collatorIng = Collator.getInstance(new Locale("es", "ES"));
        collatorIng.setStrength(Collator.PRIMARY);

        // Reordena y filtra la lista: los seleccionados primero y después el resto, por orden alfabético.
        // Solo se reordena al buscar o filtrar (no al marcar), para que las filas no salten bajo el ratón.
        Runnable refrescarListaIng = () -> {
            String filtro = normalizarTexto(txtBuscarIng.getText().trim());
            boolean soloSel = chkSoloSel.isSelected();
            List<Ingrediente> orden = new java.util.ArrayList<>(filasIng.keySet());
            orden.sort((x, y) -> {
                boolean sx = checksIng.get(x).isSelected();
                boolean sy = checksIng.get(y).isSelected();
                if (sx != sy) {
                    return sx ? -1 : 1;
                }
                return collatorIng.compare(x.getNombre(), y.getNombre());
            });

            ingListPanel.removeAll();
            int visibles = 0;
            for (Ingrediente ing : orden) {
                boolean sel = checksIng.get(ing).isSelected();
                if (soloSel && !sel) {
                    continue;
                }
                if (!filtro.isEmpty()
                        && !normalizarTexto(ing.getNombre()).contains(filtro)
                        && !normalizarTexto(ing.getCategoria()).contains(filtro)) {
                    continue;
                }
                ingListPanel.add(filasIng.get(ing));
                visibles++;
            }
            if (visibles == 0) {
                JLabel vacio = new JLabel(soloSel && filtro.isEmpty()
                        ? "Todavía no has seleccionado ningún ingrediente."
                        : "No hay ingredientes que coincidan con la búsqueda.");
                vacio.setFont(UITheme.FONT_SMALL);
                vacio.setForeground(UITheme.getTextMuted());
                vacio.setBorder(BorderFactory.createEmptyBorder(10, 4, 10, 4));
                ingListPanel.add(vacio);
            }
            ingListPanel.revalidate();
            ingListPanel.repaint();
            SwingUtilities.invokeLater(() -> scrollIng.getVerticalScrollBar().setValue(0));
        };
        txtBuscarIng.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) { refrescarListaIng.run(); }
            @Override
            public void removeUpdate(DocumentEvent e) { refrescarListaIng.run(); }
            @Override
            public void changedUpdate(DocumentEvent e) { refrescarListaIng.run(); }
        });
        chkSoloSel.addActionListener(e -> refrescarListaIng.run());
        refrescarListaIng.run();

        JPanel cabeceraIng = new JPanel(new BorderLayout());
        cabeceraIng.setOpaque(false);
        cabeceraIng.add(UITheme.crearEtiquetaCampo("Ingredientes base de la receta (gramos)"), BorderLayout.WEST);
        cabeceraIng.add(lblContador, BorderLayout.EAST);

        JPanel barraBusqueda = new JPanel(new BorderLayout(12, 0));
        barraBusqueda.setOpaque(false);
        barraBusqueda.add(txtBuscarIng, BorderLayout.CENTER);
        barraBusqueda.add(chkSoloSel, BorderLayout.EAST);

        JPanel arribaIng = new JPanel(new BorderLayout(0, 8));
        arribaIng.setOpaque(false);
        arribaIng.add(cabeceraIng, BorderLayout.NORTH);
        arribaIng.add(barraBusqueda, BorderLayout.CENTER);

        JPanel seccionIng = new JPanel(new BorderLayout(0, 8));
        seccionIng.setOpaque(false);
        seccionIng.add(arribaIng, BorderLayout.NORTH);
        seccionIng.add(scrollIng, BorderLayout.CENTER);

        JPanel contenido = new JPanel(new BorderLayout(0, 16));
        contenido.add(datos, BorderLayout.NORTH);
        contenido.add(seccionIng, BorderLayout.CENTER);

        UITheme.RoundedButton btnCancelar = new UITheme.RoundedButton("Cancelar",
                UITheme.RoundedButton.ButtonStyle.SECONDARY, 14);
        btnCancelar.setPreferredSize(new Dimension(110, 38));
        btnCancelar.addActionListener(e -> dialog.dispose());

        UITheme.RoundedButton btnGuardar = new UITheme.RoundedButton(
                editando ? "Guardar cambios" : "Crear plato",
                UITheme.createCheckIcon(14, Color.WHITE), UITheme.RoundedButton.ButtonStyle.PRIMARY, 14);
        btnGuardar.setPreferredSize(new Dimension(170, 38));
        btnGuardar.addActionListener(e -> {
            try {
                String nombre = txtNombre.getText().trim();
                String desc = txtDesc.getText().trim();
                double precio = Double.parseDouble(txtPrecio.getText().trim().replace(",", "."));
                boolean disp = decisionAdmin[0]; // decisión del admin, aunque ahora falte stock

                PlatoFijo plato = editando
                        ? new PlatoFijo(platoEditar.getIdPlatoFijo(), nombre, desc, precio, disp)
                        : new PlatoFijo(nombre, desc, precio, disp);

                for (Ingrediente ing : todosIngredientes) {
                    if (checksIng.get(ing).isSelected()) {
                        int g = (int) spinnersIng.get(ing).getValue();
                        plato.agregarIngredienteBase(ing, g);
                    }
                }

                boolean ok = editando
                        ? adminController.actualizarPlatoFijo(plato)
                        : adminController.guardarPlatoFijo(plato);
                if (!ok) {
                    UITheme.mostrarMensaje(dialog, "No se pudo guardar el plato en la base de datos.",
                            "Error", JOptionPane.ERROR_MESSAGE);
                    return;
                }
                dialog.dispose();
                cargarTablaPlatosFijos();
            } catch (NumberFormatException ex) {
                UITheme.mostrarMensaje(dialog, "El precio debe ser un número, por ejemplo 12.50 o 12,50.",
                        "Datos no válidos", JOptionPane.ERROR_MESSAGE);
            } catch (Exception ex) {
                UITheme.mostrarMensaje(dialog, "Error en los datos del plato: " + ex.getMessage(), "Error",
                        JOptionPane.ERROR_MESSAGE);
            }
        });

        String subtitulo = editando
                ? "Actualiza el precio, la descripción y la receta base de este plato."
                : "Crea una receta de la casa eligiendo sus ingredientes y gramos.";
        Icon icono = editando
                ? UITheme.createPencilIcon(20, UITheme.getBrandPrimary())
                : UITheme.createLeafIcon(20, UITheme.getBrandPrimary());

        UITheme.RoundedPanel root = UITheme.crearPanelFormulario(
                editando ? "Editar plato fijo" : "Nuevo plato fijo", subtitulo, icono,
                contenido, btnCancelar, btnGuardar);
        dialog.setContentPane(root);
        dialog.pack();
        dialog.setSize(Math.max(600, dialog.getWidth()), dialog.getHeight());
        dialog.setLocationRelativeTo(this);
        dialog.setVisible(true);
    }

    /**
     * Activa o desactiva a mano el plato seleccionado en la carta. Es independiente del stock:
     * aunque se active, si falta un ingrediente seguirá agotado.
     */
    private void toggleDisponibilidadPlatoSeleccionado() {
        int fila = tablaPlatos.getSelectedRow();
        if (fila < 0) {
            UITheme.mostrarMensaje(this, "Selecciona un plato fijo de la tabla.", "Aviso",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        int modelRow = tablaPlatos.convertRowIndexToModel(fila);
        int id = (int) modeloPlatos.getValueAt(modelRow, 0);
        PlatoFijo plato = buscarPlatoEnCache(id);
        if (plato == null) {
            return;
        }
        // Igual que en el formulario: un plato retirado no se puede volver a activar mientras falte stock
        if (!plato.isDisponible() && !plato.tieneStockParaPrepararse()) {
            mostrarDetalleFaltaStock(plato.getNombre(), plato.getIngredientesBase());
            return;
        }
        // Invierte el interruptor manual del admin
        adminController.cambiarDisponibilidadPlato(id, !plato.isDisponible());
        cargarTablaPlatosFijos();
    }

    /**
     * Busca un plato fijo por su id en la lista cargada en la tabla.
     *
     * @param id identificador del plato
     * @return el plato, o {@code null} si no está en la lista
     */
    private PlatoFijo buscarPlatoEnCache(int id) {
        if (platosFijosCache != null) {
            for (PlatoFijo p : platosFijosCache) {
                if (p.getIdPlatoFijo() == id) {
                    return p;
                }
            }
        }
        return null;
    }

    /** Texto de la columna "Disponible" cuando el plato está agotado porque falta stock de algún ingrediente. */
    private static final String TEXTO_AGOTADO_STOCK = "Agotado por falta de stock";

    /**
     * Prepara la columna "Disponible" de la tabla de platos: si el plato está agotado por falta de stock,
     * la celda muestra "Agotado · Ver detalle" y al pulsarla se abre la lista de ingredientes que faltan.
     */
    private void configurarColumnaDisponibilidad() {
        javax.swing.table.TableCellRenderer base = tablaPlatos.getDefaultRenderer(Object.class);
        tablaPlatos.getColumnModel().getColumn(5).setCellRenderer((table, value, isSelected, hasFocus, row, column) -> {
            Component c = base.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
            if (c instanceof JLabel lbl && TEXTO_AGOTADO_STOCK.equals(value)) {
                String color = isSelected ? "#FFFFFF" : String.format("#%06X", UITheme.getAlertErrFg().getRGB() & 0xFFFFFF);
                lbl.setText("<html><span style='color:" + color + ";'><b>Agotado</b> &middot; <u>Ver detalle</u></span></html>");
                lbl.setToolTipText("Pulsa para ver qué ingredientes faltan");
            } else if (c instanceof JLabel lbl) {
                lbl.setToolTipText(null);
            }
            return c;
        });

        tablaPlatos.addMouseListener(new java.awt.event.MouseAdapter() {
            /**
             * Al pulsar una celda "Agotado · Ver detalle", abre el detalle de lo que falta.
             *
             * @param e evento de ratón
             */
            @Override
            public void mouseClicked(java.awt.event.MouseEvent e) {
                int fila = tablaPlatos.rowAtPoint(e.getPoint());
                int col = tablaPlatos.columnAtPoint(e.getPoint());
                if (fila < 0 || col < 0 || tablaPlatos.convertColumnIndexToModel(col) != 5) return;
                int modelRow = tablaPlatos.convertRowIndexToModel(fila);
                if (!TEXTO_AGOTADO_STOCK.equals(modeloPlatos.getValueAt(modelRow, 5))) return;
                PlatoFijo plato = buscarPlatoEnCache((int) modeloPlatos.getValueAt(modelRow, 0));
                if (plato != null) {
                    mostrarDetalleFaltaStock(plato.getNombre(), plato.getIngredientesBase());
                }
            }
        });
        tablaPlatos.addMouseMotionListener(new java.awt.event.MouseMotionAdapter() {
            /**
             * Pone el cursor de mano al pasar por encima de una celda "Ver detalle".
             *
             * @param e evento de ratón
             */
            @Override
            public void mouseMoved(java.awt.event.MouseEvent e) {
                int fila = tablaPlatos.rowAtPoint(e.getPoint());
                int col = tablaPlatos.columnAtPoint(e.getPoint());
                boolean enlace = fila >= 0 && col >= 0 && tablaPlatos.convertColumnIndexToModel(col) == 5
                        && TEXTO_AGOTADO_STOCK.equals(modeloPlatos.getValueAt(tablaPlatos.convertRowIndexToModel(fila), 5));
                tablaPlatos.setCursor(Cursor.getPredefinedCursor(enlace ? Cursor.HAND_CURSOR : Cursor.DEFAULT_CURSOR));
            }
        });
    }

    /**
     * Muestra un aviso con los ingredientes de la receta que no tienen stock suficiente:
     * cuántos gramos necesita el plato y cuántos quedan en el almacén.
     *
     * @param nombrePlato nombre del plato (para el título)
     * @param receta      ingredientes de la receta con sus gramos
     */
    private void mostrarDetalleFaltaStock(String nombrePlato, List<LineaBol> receta) {
        StringBuilder sb = new StringBuilder("Para preparar este plato falta stock de:<br><br>");
        if (receta != null) {
            for (LineaBol lb : receta) {
                Ingrediente ing = lb.getIngrediente();
                if (ing != null && !ing.tieneStockSuficiente(lb.getCantidadGramos())) {
                    sb.append("&bull; <b>").append(ing.getNombre()).append("</b>: necesita ")
                      .append(lb.getCantidadGramos()).append(" g y quedan ")
                      .append(ing.getStockDisponibleG()).append(" g");
                    if (!ing.isActivo()) {
                        sb.append(" (ingrediente dado de baja)");
                    }
                    sb.append("<br>");
                }
            }
        }
        sb.append("<br>El plato volverá a estar disponible automáticamente al reponer el stock desde Inventario.");
        UITheme.mostrarMensaje(this, sb.toString(),
                "Agotado: " + (nombrePlato == null || nombrePlato.isEmpty() ? "plato fijo" : nombrePlato),
                JOptionPane.WARNING_MESSAGE);
    }

    /**
     * Actualiza en el formulario la casilla "Activo en carta" y el texto de estado según lo que hay marcado:
     * <ul>
     * <li>Si algún ingrediente marcado no tiene stock para sus gramos (o no hay ninguno), la casilla se
     * bloquea desmarcada y se muestra "No se puede activar: falta stock · Ver detalle".</li>
     * <li>Si hay stock, la casilla se desbloquea con la decisión del admin y se muestra
     * "Se puede pedir ahora" o "Retirado de la carta".</li>
     * </ul>
     *
     * @param lbl           etiqueta donde se escribe el estado
     * @param chk           casilla "Activo en carta"
     * @param decisionAdmin lo que el admin ha decidido (activo o retirado)
     * @param checksIng     casillas de ingredientes del formulario
     * @param spinnersIng   gramos de cada ingrediente del formulario
     */
    private void actualizarEstadoRealPlato(JLabel lbl, JCheckBox chk, boolean decisionAdmin,
            Map<Ingrediente, JCheckBox> checksIng, Map<Ingrediente, JSpinner> spinnersIng) {
        boolean algunoMarcado = false;
        boolean faltaStock = false;
        for (Map.Entry<Ingrediente, JCheckBox> entry : checksIng.entrySet()) {
            if (!entry.getValue().isSelected()) continue;
            algunoMarcado = true;
            int gramos = (Integer) spinnersIng.get(entry.getKey()).getValue();
            if (!entry.getKey().tieneStockSuficiente(gramos)) {
                faltaStock = true;
            }
        }

        if (!algunoMarcado) {
            chk.setEnabled(false);
            chk.setSelected(false);
            lbl.setText("Añade ingredientes a la receta para poder activarlo");
            lbl.setForeground(UITheme.getTextMuted());
            lbl.setCursor(Cursor.getDefaultCursor());
        } else if (faltaStock) {
            chk.setEnabled(false);
            chk.setSelected(false);
            String color = String.format("#%06X", UITheme.getAlertErrFg().getRGB() & 0xFFFFFF);
            lbl.setText("<html><span style='color:" + color + ";'>No se puede activar: falta stock &middot; <u>Ver detalle</u></span></html>");
            lbl.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        } else {
            chk.setEnabled(true);
            chk.setSelected(decisionAdmin);
            lbl.setText(decisionAdmin ? "Se puede pedir ahora" : "Retirado de la carta");
            lbl.setForeground(decisionAdmin ? UITheme.getAlertOkFg() : UITheme.getTextMuted());
            lbl.setCursor(Cursor.getDefaultCursor());
        }
    }

    /**
     * Texto de la columna "Disponible" de la tabla de platos fijos. Distingue entre
     * el plato desactivado a mano por el administrador y el plato agotado automáticamente
     * porque a algún ingrediente de su receta le falta stock.
     *
     * @param p plato fijo
     * @return "Disponible", "Retirado de la carta" (apagado a mano con el botón Disponibilidad),
     *         {@link #TEXTO_AGOTADO_STOCK} (falta stock; el detalle se ve con "Ver detalle") o "Agotado: receta vacía"
     */
    private String textoDisponibilidad(PlatoFijo p) {
        if (!p.isDisponible()) {
            return "Retirado de la carta";
        }
        if (!p.tieneStockParaPrepararse()) {
            List<String> faltan = p.getIngredientesSinStock();
            return faltan.isEmpty() ? "Agotado: receta vacía" : TEXTO_AGOTADO_STOCK;
        }
        return "Disponible";
    }

    /** Formatea un decimal para el formulario: sin ".0" sobrante y siempre con punto decimal. */
    private String formatearDecimal(double valor) {
        return java.math.BigDecimal.valueOf(valor).stripTrailingZeros().toPlainString();
    }

    /**
     * Pasa el texto a minúsculas y le quita las tildes, para que el buscador encuentre "atun" aunque se escriba "Atún".
     *
     * @param texto texto original
     * @return texto normalizado (nunca {@code null})
     */
    private String normalizarTexto(String texto) {
        if (texto == null) return "";
        String norm = Normalizer.normalize(texto, Normalizer.Form.NFD);
        return norm.replaceAll("\\p{InCombiningDiacriticalMarks}+", "").toLowerCase();
    }

    /**
     * Aplica el estilo de la app a una tabla: fuente, alto de fila, colores alternos, cabecera y ordenación al pulsar la cabecera.
     * La ordenación entiende números ("12,5 g") y textos con tildes. También la usa P11.
     *
     * @param tabla tabla a estilizar
     */
    public static void configurarEstiloTabla(JTable tabla) {
        tabla.setFont(UITheme.FONT_BODY);
        tabla.setRowHeight(36);
        tabla.setShowGrid(true);
        tabla.setGridColor(UITheme.getBorderSubtle());
        tabla.setBackground(UITheme.getBgSurface());
        tabla.setForeground(UITheme.getTextPrimary());
        tabla.setSelectionBackground(UITheme.getBrandPrimary());
        tabla.setSelectionForeground(Color.WHITE);

        // Ordenación por columnas en 3 estados: Ascendente -> Descendente -> Normal (por defecto)
        TableRowSorter<TableModel> sorter = new TableRowSorter<>(tabla.getModel()) {
            /**
             * Ordena la columna en tres pasos al pulsar su cabecera: ascendente, descendente y sin ordenar.
             *
             * @param column columna pulsada
             */
            @Override
            public void toggleSortOrder(int column) {
                List<? extends SortKey> keys = getSortKeys();
                if (keys != null && !keys.isEmpty() && keys.get(0).getColumn() == column) {
                    SortOrder current = keys.get(0).getSortOrder();
                    if (current == SortOrder.ASCENDING) {
                        setSortKeys(Collections.singletonList(new SortKey(column, SortOrder.DESCENDING)));
                    } else if (current == SortOrder.DESCENDING) {
                        setSortKeys(Collections.emptyList());
                    } else {
                        setSortKeys(Collections.singletonList(new SortKey(column, SortOrder.ASCENDING)));
                    }
                } else {
                    setSortKeys(Collections.singletonList(new SortKey(column, SortOrder.ASCENDING)));
                }
            }
        };

        Collator collator = Collator.getInstance(new Locale("es", "ES"));
        collator.setStrength(Collator.PRIMARY);
        Comparator<Object> comparadorInteligente = (o1, o2) -> {
            if (o1 instanceof Number n1 && o2 instanceof Number n2) {
                return Double.compare(n1.doubleValue(), n2.doubleValue());
            }
            String s1 = (o1 != null) ? o1.toString().trim() : "";
            String s2 = (o2 != null) ? o2.toString().trim() : "";
            Double d1 = extraerNumeroInicial(s1);
            Double d2 = extraerNumeroInicial(s2);
            if (d1 != null && d2 != null) {
                return Double.compare(d1, d2);
            }
            return collator.compare(s1, s2);
        };
        for (int col = 0; col < tabla.getColumnCount(); col++) {
            sorter.setComparator(col, comparadorInteligente);
        }
        tabla.setRowSorter(sorter);

        JTableHeader header = tabla.getTableHeader();
        header.setPreferredSize(new Dimension(100, 38));
        header.setReorderingAllowed(false);
        header.setCursor(new Cursor(Cursor.HAND_CURSOR));
        header.setDefaultRenderer(new DefaultTableCellRenderer() {
            /**
             * Pinta la cabecera de la tabla con los colores del tema y la flecha de orden.
             *
             * @return etiqueta de la cabecera
             */
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                    boolean isSelected, boolean hasFocus, int row, int column) {
                JLabel label = (JLabel) super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row,
                        column);
                String texto = (value != null) ? value.toString() : "";
                if (table.getRowSorter() != null) {
                    int modelCol = table.convertColumnIndexToModel(column);
                    for (RowSorter.SortKey key : table.getRowSorter().getSortKeys()) {
                        if (key.getColumn() == modelCol) {
                            if (key.getSortOrder() == SortOrder.ASCENDING) {
                                texto += " ▲";
                            } else if (key.getSortOrder() == SortOrder.DESCENDING) {
                                texto += " ▼";
                            }
                            break;
                        }
                    }
                }
                label.setText(texto);
                label.setOpaque(true);
                label.setBackground(UITheme.getBrandPrimary());
                label.setForeground(Color.WHITE);
                label.setFont(new Font("Segoe UI", Font.BOLD, 13));
                label.setHorizontalAlignment(SwingConstants.CENTER);
                label.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createMatteBorder(0, 0, 2, 1, UITheme.getBorderSubtle()),
                        BorderFactory.createEmptyBorder(0, 6, 0, 6)));
                return label;
            }
        });

        DefaultTableCellRenderer cellRenderer = new DefaultTableCellRenderer() {
            /**
             * Pinta cada celda centrada, con filas de colores alternos y la fila seleccionada en verde.
             *
             * @return componente de la celda
             */
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
                    boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                setHorizontalAlignment(SwingConstants.CENTER);
                if (isSelected) {
                    c.setBackground(UITheme.getBrandPrimary());
                    c.setForeground(Color.WHITE);
                } else {
                    c.setBackground(row % 2 == 0 ? UITheme.getBgSurface() : UITheme.getBgSurfaceAlt());
                    c.setForeground(UITheme.getTextPrimary());
                }
                return c;
            }
        };
        tabla.setDefaultRenderer(Object.class, cellRenderer);
    }

    /**
     * Saca el número del principio de un texto para ordenar bien (por ejemplo, "12,5 g" → 12.5, "#7" → 7).
     *
     * @param s texto de la celda
     * @return número encontrado, o {@code null} si el texto no empieza por un número
     */
    private static Double extraerNumeroInicial(String s) {
        if (s == null || s.isEmpty()) return null;
        String limpio = s.replace("#", "").trim();
        StringBuilder sb = new StringBuilder();
        boolean vistoDigito = false;
        boolean vistoPunto = false;
        for (int i = 0; i < limpio.length(); i++) {
            char ch = limpio.charAt(i);
            if (Character.isDigit(ch)) {
                sb.append(ch);
                vistoDigito = true;
            } else if ((ch == ',' || ch == '.') && vistoDigito && !vistoPunto) {
                sb.append('.');
                vistoPunto = true;
            } else if (vistoDigito) {
                break;
            } else if (ch == '-' && sb.length() == 0) {
                sb.append(ch);
            } else {
                return null;
            }
        }
        if (!vistoDigito) return null;
        try {
            return Double.parseDouble(sb.toString());
        } catch (NumberFormatException e) {
            return null;
        }
    }

    /**
     * Recarga todas las pestañas (inventario, cocina, platos y resumen) desde la base de datos.
     * Si no hay sesión de admin, no hace nada; si la sesión ha caducado, vuelve al login (P08).
     */
    public void refrescarDatosActivos() {
        // Guarda de seguridad esencial: si el admin no ha iniciado sesión, no invocar
        // métodos protegidos
        if (!adminController.isSesionAdminActiva()) {
            return;
        }

        try {
            cargarTablaIngredientes();
            cargarTableroKanban();
            cargarTablaPlatosFijos();
            if (panelResumenDiario != null) {
                panelResumenDiario.refrescarDatos();
            }
        } catch (SecurityException ex) {
            UITheme.mostrarMensaje(this, ex.getMessage(), "Acceso Denegado", JOptionPane.ERROR_MESSAGE);
            mainFrame.mostrarPantalla("P08");
        }
    }

    /**
     * Vuelve a construir la pantalla con los colores del tema actual. Se llama al cambiar entre modo claro y oscuro.
     */
    public void refrescarTema() {
        initUI();
        refrescarDatosActivos();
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
