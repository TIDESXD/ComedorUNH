import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridLayout;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.time.LocalDate;
import java.util.ArrayList;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import javax.swing.border.CompoundBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;

public class ComedorUNHGUI extends JFrame {
    private static final long serialVersionUID = 1L;

    // Paleta moderna con degradados suaves
    private static final Color SIDEBAR_TOP = new Color(15, 23, 42);
    private static final Color SIDEBAR_BOTTOM = new Color(28, 43, 74);
    private static final Color SIDEBAR_HOVER = new Color(41, 63, 102);
    private static final Color SIDEBAR_ACTIVE = new Color(37, 99, 235);

    private static final Color MAIN_BG = new Color(241, 245, 249);
    private static final Color CARD_BG = Color.WHITE;
    private static final Color CARD_BORDER = new Color(226, 232, 240);
    private static final Color TEXT_DARK = new Color(15, 23, 42);
    private static final Color TEXT_MUTED = new Color(100, 116, 139);

    private static final Color PRIMARY = new Color(37, 99, 235);
    private static final Color PRIMARY_DARK = new Color(29, 78, 216);
    private static final Color SUCCESS = new Color(16, 185, 129);
    private static final Color SUCCESS_DARK = new Color(5, 150, 105);
    private static final Color WARNING = new Color(245, 158, 11);
    private static final Color WARNING_DARK = new Color(217, 119, 6);
    private static final Color DANGER = new Color(239, 68, 68);
    private static final Color DANGER_DARK = new Color(220, 38, 38);
    private static final Color SLATE = new Color(100, 116, 139);
    private static final Color SLATE_DARK = new Color(71, 85, 105);

    private final GestorComedor gestor = new GestorComedor();
    private final String hoy = LocalDate.now().toString();

    private final CardLayout cardLayout = new CardLayout();
    private final JPanel contentPanel = new JPanel(cardLayout);
    private final ArrayList<RoundedButton> navButtons = new ArrayList<>();
    private int navActiva = 0;

    // Labels dinamicos del Dashboard
    private JLabel lblTotalEst, lblEnCola, lblTotalHoy;
    private JLabel lblDesayunos, lblAlmuerzos, lblCenas;
    private JLabel lblSiguienteCola, lblColaBadge;

    // Tablas
    private DefaultTableModel modeloEstudiantes;
    private DefaultTableModel modeloCola;
    private DefaultTableModel modeloHistorial;
    private JTable tablaEstudiantes;

    // Inputs
    private JTextField txtCod, txtNom, txtCar, txtBuscarEst, txtCodCola;
    private JComboBox<String> cmbBeneficio, cmbTurno;

    public ComedorUNHGUI() {
        setTitle("Sistema de Control de Comedor Universitario - UNH");
        setSize(1120, 710);
        setMinimumSize(new Dimension(960, 620));
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        add(crearSidebar(), BorderLayout.WEST);

        contentPanel.setBackground(MAIN_BG);
        contentPanel.add(crearPanelDashboard(), "DASHBOARD");
        contentPanel.add(crearPanelEstudiantes(), "ESTUDIANTES");
        contentPanel.add(crearPanelCola(), "COLA");
        contentPanel.add(crearPanelHistorial(), "HISTORIAL");

        add(contentPanel, BorderLayout.CENTER);

        actualizarTodo();
        activarNav(0);
    }

    // ==================== BARRA LATERAL CON DEGRADADO ====================
    private JPanel crearSidebar() {
        GradientPanel sidebar = new GradientPanel(SIDEBAR_TOP, SIDEBAR_BOTTOM);
        sidebar.setLayout(new BorderLayout());
        sidebar.setPreferredSize(new Dimension(248, 0));

        // Marca superior
        JPanel brand = new JPanel();
        brand.setOpaque(false);
        brand.setLayout(new BoxLayout(brand, BoxLayout.Y_AXIS));
        brand.setBorder(new EmptyBorder(26, 22, 20, 22));

        RoundedPanel badge = new RoundedPanel(14, new Color(37, 99, 235));
        badge.setLayout(new BorderLayout());
        badge.setMaximumSize(new Dimension(48, 48));
        badge.setPreferredSize(new Dimension(48, 48));
        badge.setAlignmentX(Component.LEFT_ALIGNMENT);
        JLabel lblIcono = new JLabel("UNH", SwingConstants.CENTER);
        lblIcono.setFont(new Font("Segoe UI", Font.BOLD, 14));
        lblIcono.setForeground(Color.WHITE);
        badge.add(lblIcono, BorderLayout.CENTER);

        JLabel lblUni = new JLabel("COMEDOR UNH");
        lblUni.setFont(new Font("Segoe UI", Font.BOLD, 20));
        lblUni.setForeground(Color.WHITE);
        lblUni.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lblSub = new JLabel("Control de Atencion Estudiantil");
        lblSub.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lblSub.setForeground(new Color(148, 163, 184));
        lblSub.setAlignmentX(Component.LEFT_ALIGNMENT);

        brand.add(badge);
        brand.add(Box.createVerticalStrut(12));
        brand.add(lblUni);
        brand.add(Box.createVerticalStrut(3));
        brand.add(lblSub);

        // Menu de navegacion
        JPanel menu = new JPanel();
        menu.setOpaque(false);
        menu.setLayout(new BoxLayout(menu, BoxLayout.Y_AXIS));
        menu.setBorder(new EmptyBorder(10, 14, 12, 14));

        JLabel lblSeccion = new JLabel("MENU PRINCIPAL");
        lblSeccion.setFont(new Font("Segoe UI", Font.BOLD, 11));
        lblSeccion.setForeground(new Color(100, 116, 139));
        lblSeccion.setBorder(new EmptyBorder(0, 10, 10, 0));
        lblSeccion.setAlignmentX(Component.LEFT_ALIGNMENT);
        menu.add(lblSeccion);

        menu.add(crearNavBtn("  Panel Principal", "DASHBOARD", 0));
        menu.add(Box.createVerticalStrut(8));
        menu.add(crearNavBtn("  Estudiantes", "ESTUDIANTES", 1));
        menu.add(Box.createVerticalStrut(8));
        menu.add(crearNavBtn("  Cola de Atencion", "COLA", 2));
        menu.add(Box.createVerticalStrut(8));
        menu.add(crearNavBtn("  Historial y Reporte", "HISTORIAL", 3));

        // Pie de barra lateral
        JPanel footerWrap = new JPanel(new BorderLayout());
        footerWrap.setOpaque(false);
        footerWrap.setBorder(new EmptyBorder(14, 14, 18, 14));

        RoundedPanel footerCard = new RoundedPanel(12, new Color(15, 23, 42, 180));
        footerCard.setLayout(new GridLayout(2, 1, 0, 4));
        footerCard.setBorder(new EmptyBorder(12, 14, 12, 14));

        JLabel lblFecha = new JLabel("Fecha: " + hoy);
        lblFecha.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lblFecha.setForeground(new Color(203, 213, 225));

        lblColaBadge = new JLabel("En cola: 0 estudiantes");
        lblColaBadge.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lblColaBadge.setForeground(new Color(52, 211, 153));

        footerCard.add(lblFecha);
        footerCard.add(lblColaBadge);
        footerWrap.add(footerCard, BorderLayout.CENTER);

        sidebar.add(brand, BorderLayout.NORTH);
        sidebar.add(menu, BorderLayout.CENTER);
        sidebar.add(footerWrap, BorderLayout.SOUTH);
        return sidebar;
    }

    private RoundedButton crearNavBtn(String texto, String vista, int index) {
        RoundedButton btn = new RoundedButton(texto, new Color(0, 0, 0, 0), SIDEBAR_HOVER, 10);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btn.setForeground(new Color(203, 213, 225));
        btn.setHorizontalAlignment(SwingConstants.LEFT);
        btn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
        btn.setPreferredSize(new Dimension(210, 44));
        btn.setAlignmentX(Component.LEFT_ALIGNMENT);
        btn.setBorder(new EmptyBorder(0, 14, 0, 14));

        btn.addActionListener(e -> {
            actualizarTodo();
            cardLayout.show(contentPanel, vista);
            activarNav(index);
        });

        btn.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                if (navActiva != index) {
                    btn.setCustomColors(SIDEBAR_HOVER, SIDEBAR_HOVER);
                }
            }

            @Override
            public void mouseExited(MouseEvent e) {
                if (navActiva != index) {
                    btn.setCustomColors(new Color(0, 0, 0, 0), SIDEBAR_HOVER);
                }
            }
        });

        navButtons.add(btn);
        return btn;
    }

    private void activarNav(int index) {
        navActiva = index;
        for (int i = 0; i < navButtons.size(); i++) {
            RoundedButton b = navButtons.get(i);
            if (i == index) {
                b.setCustomColors(SIDEBAR_ACTIVE, PRIMARY_DARK);
                b.setForeground(Color.WHITE);
            } else {
                b.setCustomColors(new Color(0, 0, 0, 0), SIDEBAR_HOVER);
                b.setForeground(new Color(203, 213, 225));
            }
        }
    }

    // ==================== 1. PANEL PRINCIPAL ====================
    private JPanel crearPanelDashboard() {
        JPanel panel = crearBasePanel("Panel Principal", "Resumen en tiempo real del Comedor Universitario UNH");

        // Banner de bienvenida con degradado
        GradientPanel hero = new GradientPanel(new Color(37, 99, 235), new Color(30, 58, 138), 18);
        hero.setLayout(new BorderLayout(16, 0));
        hero.setBorder(new EmptyBorder(22, 26, 22, 26));
        hero.setMaximumSize(new Dimension(Integer.MAX_VALUE, 118));
        hero.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel heroText = new JPanel();
        heroText.setOpaque(false);
        heroText.setLayout(new BoxLayout(heroText, BoxLayout.Y_AXIS));

        JLabel heroTit = new JLabel("Bienvenido al Sistema de Control");
        heroTit.setFont(new Font("Segoe UI", Font.BOLD, 22));
        heroTit.setForeground(Color.WHITE);

        JLabel heroSub = new JLabel("Gestiona estudiantes, ordena la cola de espera (FIFO) y controla los turnos diarios.");
        heroSub.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        heroSub.setForeground(new Color(219, 234, 254));

        heroText.add(heroTit);
        heroText.add(Box.createVerticalStrut(6));
        heroText.add(heroSub);

        RoundedButton btnHeroReset = crearBoton("Finalizar Dia / Resetear", DANGER, DANGER_DARK);
        btnHeroReset.addActionListener(e -> accionResetearDia());
        JPanel heroRight = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 12));
        heroRight.setOpaque(false);
        heroRight.add(btnHeroReset);

        hero.add(heroText, BorderLayout.CENTER);
        hero.add(heroRight, BorderLayout.EAST);

        panel.add(hero);
        panel.add(Box.createVerticalStrut(20));

        // Tarjetas KPI
        JPanel gridCards = new JPanel(new GridLayout(1, 3, 18, 0));
        gridCards.setOpaque(false);
        gridCards.setMaximumSize(new Dimension(Integer.MAX_VALUE, 132));
        gridCards.setAlignmentX(Component.LEFT_ALIGNMENT);

        lblTotalEst = new JLabel("0");
        lblEnCola = new JLabel("0");
        lblTotalHoy = new JLabel("0");

        gridCards.add(crearKpiCard("ESTUDIANTES REGISTRADOS", "Padron activo", lblTotalEst, PRIMARY, new Color(239, 246, 255)));
        gridCards.add(crearKpiCard("EN COLA DE ESPERA", "Orden de llegada FIFO", lblEnCola, WARNING_DARK, new Color(255, 251, 235)));
        gridCards.add(crearKpiCard("RACIONES HOY", "Fecha: " + hoy, lblTotalHoy, SUCCESS_DARK, new Color(236, 253, 245)));

        panel.add(gridCards);
        panel.add(Box.createVerticalStrut(20));

        // Tarjeta de desglose por turno
        RoundedPanel cardTurnos = crearCard("Distribucion de Raciones de Hoy (" + hoy + ")");
        JPanel gridTurnos = new JPanel(new GridLayout(1, 3, 14, 0));
        gridTurnos.setOpaque(false);
        gridTurnos.setBorder(new EmptyBorder(6, 0, 14, 0));

        lblDesayunos = new JLabel("0");
        lblAlmuerzos = new JLabel("0");
        lblCenas = new JLabel("0");

        gridTurnos.add(crearMiniTurno("Desayunos", lblDesayunos, new Color(249, 115, 22)));
        gridTurnos.add(crearMiniTurno("Almuerzos", lblAlmuerzos, PRIMARY));
        gridTurnos.add(crearMiniTurno("Cenas", lblCenas, new Color(99, 102, 241)));

        cardTurnos.add(gridTurnos);

        JPanel accesos = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 4));
        accesos.setOpaque(false);
        RoundedButton b1 = crearBoton("Registrar Estudiante", PRIMARY, PRIMARY_DARK);
        b1.addActionListener(e -> { cardLayout.show(contentPanel, "ESTUDIANTES"); activarNav(1); });
        RoundedButton b2 = crearBoton("Gestionar Cola FIFO", WARNING, WARNING_DARK);
        b2.addActionListener(e -> { cardLayout.show(contentPanel, "COLA"); activarNav(2); });
        RoundedButton b3 = crearBoton("Ver Historial", SUCCESS, SUCCESS_DARK);
        b3.addActionListener(e -> { cardLayout.show(contentPanel, "HISTORIAL"); activarNav(3); });

        accesos.add(b1);
        accesos.add(b2);
        accesos.add(b3);
        cardTurnos.add(accesos);

        panel.add(cardTurnos);
        panel.add(Box.createVerticalGlue());
        return panel;
    }

    // ==================== 2. ESTUDIANTES ====================
    private JPanel crearPanelEstudiantes() {
        JPanel panel = crearBasePanel("Gestion de Estudiantes", "Registra, busca o elimina alumnos del sistema");

        RoundedPanel cardForm = crearCard("Registrar Nuevo Estudiante");
        JPanel formGrid = new JPanel(new GridLayout(2, 4, 12, 8));
        formGrid.setOpaque(false);

        txtCod = crearCampo();
        txtNom = crearCampo();
        txtCar = crearCampo();
        cmbBeneficio = new JComboBox<>(new String[]{"Regular", "Residencia"});
        cmbBeneficio.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        cmbBeneficio.setBackground(Color.WHITE);

        formGrid.add(crearLabel("Codigo UNH"));
        formGrid.add(crearLabel("Nombre Completo"));
        formGrid.add(crearLabel("Carrera Profesional"));
        formGrid.add(crearLabel("Condicion"));

        formGrid.add(txtCod);
        formGrid.add(txtNom);
        formGrid.add(txtCar);
        formGrid.add(cmbBeneficio);

        JPanel formActions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 12));
        formActions.setOpaque(false);
        RoundedButton btnLimpiar = crearBoton("Limpiar", SLATE, SLATE_DARK);
        btnLimpiar.addActionListener(e -> { txtCod.setText(""); txtNom.setText(""); txtCar.setText(""); });
        RoundedButton btnGuardar = crearBoton("Guardar Estudiante", PRIMARY, PRIMARY_DARK);
        btnGuardar.addActionListener(e -> accionRegistrarEstudiante());

        formActions.add(btnLimpiar);
        formActions.add(btnGuardar);

        cardForm.add(formGrid);
        cardForm.add(formActions);
        panel.add(cardForm);
        panel.add(Box.createVerticalStrut(16));

        RoundedPanel cardTabla = crearCard("Padron de Estudiantes");
        cardTabla.setLayout(new BorderLayout(0, 10));

        JPanel topTabla = new JPanel(new BorderLayout(10, 0));
        topTabla.setOpaque(false);

        JPanel buscarBox = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        buscarBox.setOpaque(false);
        txtBuscarEst = crearCampo();
        txtBuscarEst.setPreferredSize(new Dimension(190, 34));
        RoundedButton btnBuscar = crearBoton("Buscar Codigo", PRIMARY, PRIMARY_DARK);
        btnBuscar.addActionListener(e -> accionBuscarEstudiante());
        RoundedButton btnVerTodos = crearBoton("Ver Todos", SLATE, SLATE_DARK);
        btnVerTodos.addActionListener(e -> { txtBuscarEst.setText(""); cargarTablaEstudiantes(gestor.listarEstudiantes()); });
        buscarBox.add(txtBuscarEst);
        buscarBox.add(btnBuscar);
        buscarBox.add(btnVerTodos);

        RoundedButton btnEliminar = crearBoton("Eliminar Seleccionado", DANGER, DANGER_DARK);
        btnEliminar.addActionListener(e -> accionEliminarEstudiante());

        topTabla.add(buscarBox, BorderLayout.WEST);
        topTabla.add(btnEliminar, BorderLayout.EAST);

        modeloEstudiantes = new DefaultTableModel(new String[]{"Codigo", "Nombre Completo", "Carrera", "Condicion"}, 0) {
            private static final long serialVersionUID = 1L;
            @Override public boolean isCellEditable(int row, int col) { return false; }
        };
        tablaEstudiantes = new JTable(modeloEstudiantes);
        estilizarTabla(tablaEstudiantes);

        JScrollPane scroll = new JScrollPane(tablaEstudiantes);
        scroll.setBorder(new LineBorder(CARD_BORDER, 1, true));
        scroll.getViewport().setBackground(Color.WHITE);

        cardTabla.add(topTabla, BorderLayout.NORTH);
        cardTabla.add(scroll, BorderLayout.CENTER);
        panel.add(cardTabla);
        return panel;
    }

    // ==================== 3. COLA FIFO ====================
    private JPanel crearPanelCola() {
        JPanel panel = crearBasePanel("Cola de Atencion (FIFO)", "El primero en llegar es el primero en recibir su comida");

        JPanel topRow = new JPanel(new GridLayout(1, 2, 16, 0));
        topRow.setOpaque(false);
        topRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 150));
        topRow.setAlignmentX(Component.LEFT_ALIGNMENT);

        RoundedPanel cardAdd = crearCard("Agregar Estudiante a la Fila");
        JPanel rowAdd = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 14));
        rowAdd.setOpaque(false);
        txtCodCola = crearCampo();
        txtCodCola.setPreferredSize(new Dimension(170, 36));
        RoundedButton btnEncolar = crearBoton("Poner en Cola", PRIMARY, PRIMARY_DARK);
        btnEncolar.addActionListener(e -> accionEncolar());
        rowAdd.add(crearLabel("Codigo:"));
        rowAdd.add(txtCodCola);
        rowAdd.add(btnEncolar);
        cardAdd.add(rowAdd);

        RoundedPanel cardAtender = crearCard("Atender Siguiente en Turno");
        lblSiguienteCola = new JLabel("Siguiente: (cola vacia)");
        lblSiguienteCola.setFont(new Font("Segoe UI", Font.BOLD, 14));
        lblSiguienteCola.setForeground(PRIMARY_DARK);
        lblSiguienteCola.setBorder(new EmptyBorder(4, 0, 4, 0));

        JPanel rowAtender = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 8));
        rowAtender.setOpaque(false);
        cmbTurno = new JComboBox<>(new String[]{"Desayuno", "Almuerzo", "Cena"});
        cmbTurno.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        cmbTurno.setBackground(Color.WHITE);
        cmbTurno.setPreferredSize(new Dimension(125, 36));
        RoundedButton btnAtender = crearBoton("Atender Ahora", SUCCESS, SUCCESS_DARK);
        btnAtender.addActionListener(e -> accionAtender());
        rowAtender.add(crearLabel("Turno:"));
        rowAtender.add(cmbTurno);
        rowAtender.add(btnAtender);

        cardAtender.add(lblSiguienteCola);
        cardAtender.add(rowAtender);

        topRow.add(cardAdd);
        topRow.add(cardAtender);
        panel.add(topRow);
        panel.add(Box.createVerticalStrut(16));

        RoundedPanel cardListaCola = crearCard("Orden Actual de Espera");
        cardListaCola.setLayout(new BorderLayout(0, 8));
        modeloCola = new DefaultTableModel(new String[]{"Posicion", "Codigo", "Nombre del Estudiante", "Estado"}, 0) {
            private static final long serialVersionUID = 1L;
            @Override public boolean isCellEditable(int row, int col) { return false; }
        };
        JTable tablaCola = new JTable(modeloCola);
        estilizarTabla(tablaCola);

        JScrollPane scroll = new JScrollPane(tablaCola);
        scroll.setBorder(new LineBorder(CARD_BORDER, 1, true));
        scroll.getViewport().setBackground(Color.WHITE);
        cardListaCola.add(scroll, BorderLayout.CENTER);

        panel.add(cardListaCola);
        return panel;
    }

    // ==================== 4. HISTORIAL ====================
    private JPanel crearPanelHistorial() {
        JPanel panel = crearBasePanel("Historial de Comidas", "Registro de todas las raciones entregadas en el comedor");

        RoundedPanel cardHist = crearCard("Raciones Entregadas");
        cardHist.setLayout(new BorderLayout(0, 10));

        JPanel topHist = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        topHist.setOpaque(false);
        RoundedButton btnRefrescar = crearBoton("Actualizar Historial", PRIMARY, PRIMARY_DARK);
        btnRefrescar.addActionListener(e -> actualizarTodo());
        RoundedButton btnResetHist = crearBoton("Finalizar Dia / Resetear", DANGER, DANGER_DARK);
        btnResetHist.addActionListener(e -> accionResetearDia());
        topHist.add(btnRefrescar);
        topHist.add(btnResetHist);

        modeloHistorial = new DefaultTableModel(new String[]{"Fecha", "Turno", "Codigo Estudiante"}, 0) {
            private static final long serialVersionUID = 1L;
            @Override public boolean isCellEditable(int row, int col) { return false; }
        };
        JTable tablaHist = new JTable(modeloHistorial);
        estilizarTabla(tablaHist);

        JScrollPane scroll = new JScrollPane(tablaHist);
        scroll.setBorder(new LineBorder(CARD_BORDER, 1, true));
        scroll.getViewport().setBackground(Color.WHITE);

        cardHist.add(topHist, BorderLayout.NORTH);
        cardHist.add(scroll, BorderLayout.CENTER);
        panel.add(cardHist);
        return panel;
    }

    // ==================== ACCIONES ====================
    private void accionRegistrarEstudiante() {
        String cod = txtCod.getText().trim();
        String nom = txtNom.getText().trim();
        String car = txtCar.getText().trim();
        String ben = String.valueOf(cmbBeneficio.getSelectedItem());

        if (cod.isEmpty() || nom.isEmpty() || car.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Completa todos los campos.", "Aviso", JOptionPane.WARNING_MESSAGE);
            return;
        }
        Estudiante est = new Estudiante(cod, nom, car, ben);
        if (gestor.registrarEstudiante(est)) {
            JOptionPane.showMessageDialog(this, "Estudiante guardado correctamente.", "Exito", JOptionPane.INFORMATION_MESSAGE);
            txtCod.setText(""); txtNom.setText(""); txtCar.setText("");
            actualizarTodo();
        } else {
            JOptionPane.showMessageDialog(this, "Ese codigo ya existe.", "Duplicado", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void accionBuscarEstudiante() {
        String cod = txtBuscarEst.getText().trim();
        if (cod.isEmpty()) {
            cargarTablaEstudiantes(gestor.listarEstudiantes());
            return;
        }
        Estudiante e = gestor.buscarEstudiante(cod);
        ArrayList<Estudiante> res = new ArrayList<>();
        if (e != null) {
            res.add(e);
            cargarTablaEstudiantes(res);
        } else {
            JOptionPane.showMessageDialog(this, "No se encontro el codigo: " + cod, "Sin resultados", JOptionPane.INFORMATION_MESSAGE);
        }
    }

    private void accionEliminarEstudiante() {
        int fila = tablaEstudiantes.getSelectedRow();
        if (fila == -1) {
            JOptionPane.showMessageDialog(this, "Selecciona un estudiante de la tabla.", "Aviso", JOptionPane.WARNING_MESSAGE);
            return;
        }
        String cod = modeloEstudiantes.getValueAt(fila, 0).toString();
        String nom = modeloEstudiantes.getValueAt(fila, 1).toString();
        int conf = JOptionPane.showConfirmDialog(this,
                "Seguro que deseas eliminar a " + nom + " (" + cod + ")?",
                "Confirmar eliminacion", JOptionPane.YES_NO_OPTION);
        if (conf == JOptionPane.YES_OPTION) {
            gestor.eliminarEstudiante(cod);
            actualizarTodo();
        }
    }

    private void accionEncolar() {
        String cod = txtCodCola.getText().trim();
        if (cod.isEmpty()) return;
        Estudiante e = gestor.buscarEstudiante(cod);
        if (e == null) {
            JOptionPane.showMessageDialog(this, "Primero debes registrar al estudiante.", "No encontrado", JOptionPane.ERROR_MESSAGE);
        } else if (gestor.estaEnCola(cod)) {
            JOptionPane.showMessageDialog(this, e.getNombre() + " ya esta en la cola.", "Aviso", JOptionPane.WARNING_MESSAGE);
        } else {
            gestor.encolarEstudiante(cod);
            txtCodCola.setText("");
            actualizarTodo();
        }
    }

    private void accionAtender() {
        if (gestor.cantidadEnCola() == 0) {
            JOptionPane.showMessageDialog(this, "La cola esta vacia.", "Aviso", JOptionPane.WARNING_MESSAGE);
            return;
        }
        String sigCod = gestor.verSiguienteEnCola();
        String turno = String.valueOf(cmbTurno.getSelectedItem());
        if (gestor.yaComioEnTurno(sigCod, turno, hoy)) {
            gestor.atenderSiguiente(turno, hoy);
            JOptionPane.showMessageDialog(this,
                    "Atencion: el codigo " + sigCod + " ya habia registrado " + turno + " hoy.",
                    "Turno repetido", JOptionPane.WARNING_MESSAGE);
        } else {
            String atendido = gestor.atenderSiguiente(turno, hoy);
            JOptionPane.showMessageDialog(this,
                    "Racion de " + turno + " entregada al codigo: " + atendido,
                    "Atendido", JOptionPane.INFORMATION_MESSAGE);
        }
        actualizarTodo();
    }

    private void accionResetearDia() {
        String[] opciones = {"Solo atencion de hoy", "Resetear TODO", "Cancelar"};
        int seleccion = JOptionPane.showOptionDialog(
                this,
                "Elige que deseas reiniciar al finalizar el dia:\n\n"
                        + "• Solo atencion de hoy: vacia la cola y borra las raciones de hoy (conserva estudiantes).\n"
                        + "• Resetear TODO: borra cola, historial completo y estudiantes.",
                "Finalizar Dia / Resetear",
                JOptionPane.DEFAULT_OPTION,
                JOptionPane.WARNING_MESSAGE,
                null,
                opciones,
                opciones[2]);

        if (seleccion == 0) {
            gestor.resetearAtencionDia(hoy);
            actualizarTodo();
            JOptionPane.showMessageDialog(this, "Cola y raciones de hoy reiniciadas.", "Dia finalizado", JOptionPane.INFORMATION_MESSAGE);
        } else if (seleccion == 1) {
            int conf = JOptionPane.showConfirmDialog(this,
                    "Esta accion borrara todos los estudiantes y registros. ¿Continuar?",
                    "Confirmar reseteo total", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
            if (conf == JOptionPane.YES_OPTION) {
                gestor.resetearTodo();
                actualizarTodo();
                JOptionPane.showMessageDialog(this, "El sistema se reinicio por completo.", "Reseteo completado", JOptionPane.INFORMATION_MESSAGE);
            }
        }
    }

    private void actualizarTodo() {
        ArrayList<Estudiante> ests = gestor.listarEstudiantes();
        ArrayList<String> cola = gestor.obtenerCola();
        ArrayList<RegistroComida> regs = gestor.listarRegistros();
        int[] conteo = gestor.contarPorTurno(hoy);
        int totalHoy = conteo[0] + conteo[1] + conteo[2];

        lblTotalEst.setText(String.valueOf(ests.size()));
        lblEnCola.setText(String.valueOf(cola.size()));
        lblTotalHoy.setText(String.valueOf(totalHoy));
        lblColaBadge.setText("En cola: " + cola.size() + " estudiantes");

        lblDesayunos.setText(String.valueOf(conteo[0]));
        lblAlmuerzos.setText(String.valueOf(conteo[1]));
        lblCenas.setText(String.valueOf(conteo[2]));

        cargarTablaEstudiantes(ests);

        modeloCola.setRowCount(0);
        int pos = 1;
        for (String c : cola) {
            Estudiante e = gestor.buscarEstudiante(c);
            String nom = (e != null) ? e.getNombre() : "Desconocido";
            String estado = (pos == 1) ? "SIGUIENTE EN TURNO" : "Esperando";
            modeloCola.addRow(new Object[]{pos + "°", c, nom, estado});
            pos++;
        }
        if (cola.isEmpty()) {
            lblSiguienteCola.setText("Siguiente: (cola vacia)");
        } else {
            String sCod = cola.get(0);
            Estudiante sEst = gestor.buscarEstudiante(sCod);
            lblSiguienteCola.setText("Siguiente: " + sCod + " - " + (sEst != null ? sEst.getNombre() : ""));
        }

        modeloHistorial.setRowCount(0);
        for (RegistroComida r : regs) {
            modeloHistorial.addRow(new Object[]{r.getFecha(), r.getTurno(), r.getCodigoEstudiante()});
        }
    }

    private void cargarTablaEstudiantes(ArrayList<Estudiante> lista) {
        modeloEstudiantes.setRowCount(0);
        for (Estudiante e : lista) {
            modeloEstudiantes.addRow(new Object[]{e.getCodigo(), e.getNombre(), e.getCarrera(), e.getTipoBeneficio()});
        }
    }

    // ==================== HELPERS DE ESTILO ====================
    private JPanel crearBasePanel(String titulo, String subtitulo) {
        JPanel p = new JPanel();
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.setBackground(MAIN_BG);
        p.setBorder(new EmptyBorder(24, 28, 24, 28));

        JLabel t = new JLabel(titulo);
        t.setFont(new Font("Segoe UI", Font.BOLD, 25));
        t.setForeground(TEXT_DARK);
        t.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel s = new JLabel(subtitulo);
        s.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        s.setForeground(TEXT_MUTED);
        s.setAlignmentX(Component.LEFT_ALIGNMENT);

        p.add(t);
        p.add(Box.createVerticalStrut(3));
        p.add(s);
        p.add(Box.createVerticalStrut(18));
        return p;
    }

    private RoundedPanel crearCard(String titulo) {
        RoundedPanel c = new RoundedPanel(16, CARD_BG, CARD_BORDER);
        c.setLayout(new BoxLayout(c, BoxLayout.Y_AXIS));
        c.setBorder(new EmptyBorder(18, 20, 18, 20));
        c.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lbl = new JLabel(titulo);
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 15));
        lbl.setForeground(TEXT_DARK);
        lbl.setBorder(new EmptyBorder(0, 0, 10, 0));
        c.add(lbl);
        return c;
    }

    private JPanel crearKpiCard(String etiqueta, String subEtiqueta, JLabel valorLabel, Color acento, Color fondoSuave) {
        RoundedPanel card = new RoundedPanel(16, CARD_BG, CARD_BORDER);
        card.setLayout(new BorderLayout(0, 6));
        card.setBorder(new EmptyBorder(18, 20, 18, 20));

        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);

        JLabel lblTit = new JLabel(etiqueta);
        lblTit.setFont(new Font("Segoe UI", Font.BOLD, 11));
        lblTit.setForeground(TEXT_MUTED);

        RoundedPanel pill = new RoundedPanel(8, fondoSuave);
        pill.setPreferredSize(new Dimension(12, 12));
        pill.setBorder(new LineBorder(acento, 2, true));

        top.add(lblTit, BorderLayout.WEST);
        top.add(pill, BorderLayout.EAST);

        valorLabel.setFont(new Font("Segoe UI", Font.BOLD, 38));
        valorLabel.setForeground(acento);

        JLabel lblSub = new JLabel(subEtiqueta);
        lblSub.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lblSub.setForeground(TEXT_MUTED);

        card.add(top, BorderLayout.NORTH);
        card.add(valorLabel, BorderLayout.CENTER);
        card.add(lblSub, BorderLayout.SOUTH);
        return card;
    }

    private JPanel crearMiniTurno(String nombre, JLabel valor, Color color) {
        RoundedPanel box = new RoundedPanel(12, new Color(248, 250, 252), CARD_BORDER);
        box.setLayout(new BorderLayout(0, 4));
        box.setBorder(new EmptyBorder(12, 16, 12, 16));

        JLabel lbl = new JLabel(nombre);
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lbl.setForeground(TEXT_MUTED);

        valor.setFont(new Font("Segoe UI", Font.BOLD, 28));
        valor.setForeground(color);

        box.add(lbl, BorderLayout.NORTH);
        box.add(valor, BorderLayout.CENTER);
        return box;
    }

    private RoundedButton crearBoton(String texto, Color bg, Color hover) {
        RoundedButton b = new RoundedButton(texto, bg, hover, 10);
        b.setFont(new Font("Segoe UI", Font.BOLD, 13));
        b.setForeground(Color.WHITE);
        b.setBorder(new EmptyBorder(9, 18, 9, 18));
        return b;
    }

    private JTextField crearCampo() {
        JTextField tf = new JTextField();
        tf.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        tf.setBorder(new CompoundBorder(
                new LineBorder(new Color(203, 213, 225), 1, true),
                new EmptyBorder(6, 10, 6, 10)));
        return tf;
    }

    private JLabel crearLabel(String texto) {
        JLabel l = new JLabel(texto);
        l.setFont(new Font("Segoe UI", Font.BOLD, 12));
        l.setForeground(TEXT_MUTED);
        return l;
    }

    private void estilizarTabla(JTable tabla) {
        tabla.setRowHeight(34);
        tabla.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        tabla.setGridColor(new Color(241, 245, 249));
        tabla.setShowVerticalLines(false);
        tabla.setSelectionBackground(new Color(219, 234, 254));
        tabla.setSelectionForeground(TEXT_DARK);

        JTableHeader header = tabla.getTableHeader();
        header.setFont(new Font("Segoe UI", Font.BOLD, 13));
        header.setBackground(new Color(30, 41, 59));
        header.setForeground(Color.WHITE);
        header.setPreferredSize(new Dimension(0, 38));
        header.setReorderingAllowed(false);

        DefaultTableCellRenderer renderer = new DefaultTableCellRenderer() {
            private static final long serialVersionUID = 1L;
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                setBorder(new EmptyBorder(0, 10, 0, 10));
                if (!isSelected) {
                    c.setBackground(row % 2 == 0 ? Color.WHITE : new Color(248, 250, 252));
                    String txt = value != null ? value.toString() : "";
                    if ("SIGUIENTE EN TURNO".equals(txt)) {
                        c.setForeground(SUCCESS_DARK);
                        c.setFont(c.getFont().deriveFont(Font.BOLD));
                    } else if ("Residencia".equals(txt)) {
                        c.setForeground(PRIMARY_DARK);
                        c.setFont(c.getFont().deriveFont(Font.BOLD));
                    } else {
                        c.setForeground(TEXT_DARK);
                    }
                }
                return c;
            }
        };
        tabla.setDefaultRenderer(Object.class, renderer);
    }

    // ==================== COMPONENTES PERSONALIZADOS ====================
    private static class RoundedPanel extends JPanel {
        private static final long serialVersionUID = 1L;
        private final int radius;
        private final Color bgColor;
        private final Color borderColor;

        RoundedPanel(int radius, Color bgColor) {
            this(radius, bgColor, null);
        }

        RoundedPanel(int radius, Color bgColor, Color borderColor) {
            this.radius = radius;
            this.bgColor = bgColor;
            this.borderColor = borderColor;
            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(bgColor);
            g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, radius, radius);
            if (borderColor != null) {
                g2.setColor(borderColor);
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, radius, radius);
            }
            g2.dispose();
            super.paintComponent(g);
        }
    }

    private static class GradientPanel extends JPanel {
        private static final long serialVersionUID = 1L;
        private final Color c1;
        private final Color c2;
        private final int radius;

        GradientPanel(Color c1, Color c2) {
            this(c1, c2, 0);
        }

        GradientPanel(Color c1, Color c2, int radius) {
            this.c1 = c1;
            this.c2 = c2;
            this.radius = radius;
            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            GradientPaint gp = new GradientPaint(0, 0, c1, getWidth(), getHeight(), c2);
            g2.setPaint(gp);
            if (radius > 0) {
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), radius, radius);
            } else {
                g2.fillRect(0, 0, getWidth(), getHeight());
            }
            g2.dispose();
            super.paintComponent(g);
        }
    }

    private static class RoundedButton extends JButton {
        private static final long serialVersionUID = 1L;
        private Color baseColor;
        private Color hoverColor;
        private final int radius;
        private boolean hovered = false;

        RoundedButton(String text, Color baseColor, Color hoverColor, int radius) {
            super(text);
            this.baseColor = baseColor;
            this.hoverColor = hoverColor;
            this.radius = radius;
            setContentAreaFilled(false);
            setFocusPainted(false);
            setBorderPainted(false);
            setCursor(new Cursor(Cursor.HAND_CURSOR));
            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseEntered(MouseEvent e) {
                    hovered = true;
                    repaint();
                }

                @Override
                public void mouseExited(MouseEvent e) {
                    hovered = false;
                    repaint();
                }
            });
        }

        void setCustomColors(Color baseColor, Color hoverColor) {
            this.baseColor = baseColor;
            this.hoverColor = hoverColor;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(hovered ? hoverColor : baseColor);
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), radius, radius);
            g2.dispose();
            super.paintComponent(g);
        }
    }

    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
        } catch (Exception ignored) {
        }
        SwingUtilities.invokeLater(() -> new ComedorUNHGUI().setVisible(true));
    }
}