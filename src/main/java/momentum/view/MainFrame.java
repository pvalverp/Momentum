package momentum.view;

import momentum.controller.FocusController;
import momentum.controller.HabitController;
import momentum.controller.TaskController;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.TextStyle;
import java.util.Locale;

/**
 * Vista principal del sistema Momentum.
 * Implementa el JFrame principal con barra lateral de navegación
 * y área de contenido con CardLayout para cambiar entre módulos.
 */
public class MainFrame extends JFrame {

    // Paleta de colores del sistema
    public static final Color BG_SIDEBAR      = new Color(15, 23, 42);
    public static final Color BG_SIDEBAR_ITEM = new Color(30, 41, 59);
    public static final Color BG_MAIN         = new Color(241, 245, 249);
    public static final Color BG_CARD         = Color.WHITE;

    public static final Color COLOR_PRIMARY   = new Color(99, 102, 241);   // Indigo
    public static final Color COLOR_TASKS     = new Color(59, 130, 246);   // Blue
    public static final Color COLOR_HABITS    = new Color(16, 185, 129);   // Emerald
    public static final Color COLOR_FOCUS     = new Color(245, 158, 11);   // Amber
    public static final Color COLOR_REPORT    = new Color(139, 92, 246);   // Violet

    public static final Color TEXT_WHITE      = Color.WHITE;
    public static final Color TEXT_PRIMARY    = new Color(17, 24, 39);
    public static final Color TEXT_SECONDARY  = new Color(107, 114, 128);
    public static final Color TEXT_MUTED      = new Color(156, 163, 175);
    public static final Color BORDER_LIGHT    = new Color(226, 232, 240);

    // Fuentes
    public static final Font FONT_TITLE    = new Font("SansSerif", Font.BOLD, 22);
    public static final Font FONT_SUBTITLE = new Font("SansSerif", Font.BOLD, 14);
    public static final Font FONT_BODY     = new Font("SansSerif", Font.PLAIN, 13);
    public static final Font FONT_SMALL    = new Font("SansSerif", Font.PLAIN, 11);
    public static final Font FONT_BOLD     = new Font("SansSerif", Font.BOLD, 13);

    // Componentes
    private final CardLayout   cardLayout    = new CardLayout();
    private final JPanel       contentPanel  = new JPanel(cardLayout);
    private final JPanel       sidebarPanel  = new JPanel();

    private JLabel             activeNavIndicator;
    private final ButtonGroup  navGroup      = new ButtonGroup();

    // Panels de módulos
    private TaskPanel    taskPanel;
    private HabitPanel   habitPanel;
    private FocusPanel   focusPanel;
    private ReportPanel  reportPanel;

    // Controladores
    private final TaskController  taskController;
    private final HabitController habitController;
    private final FocusController focusController;

    // Constructor
    public MainFrame(TaskController taskController,
                     HabitController habitController,
                     FocusController focusController) {
        this.taskController  = taskController;
        this.habitController = habitController;
        this.focusController = focusController;
        initUI();
    }

    // Inicialización de la UI
    private void initUI() {
        setTitle("Momentum — Productividad Personal");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(1100, 720));
        setSize(1200, 780);
        setLocationRelativeTo(null);

        setLayout(new BorderLayout());
        add(buildSidebar(), BorderLayout.WEST);
        add(buildContent(), BorderLayout.CENTER);
    }

    // Sidebar
    private JPanel buildSidebar() {
        sidebarPanel.setBackground(BG_SIDEBAR);
        sidebarPanel.setPreferredSize(new Dimension(220, 0));
        sidebarPanel.setLayout(new BoxLayout(sidebarPanel, BoxLayout.Y_AXIS));

        // Logo / App name
        JPanel logoPanel = new JPanel(new BorderLayout());
        logoPanel.setBackground(BG_SIDEBAR);
        logoPanel.setBorder(new EmptyBorder(28, 20, 20, 20));
        logoPanel.setMaximumSize(new Dimension(220, 90));

        JLabel appName = new JLabel("Momentum");
        appName.setFont(new Font("SansSerif", Font.BOLD, 20));
        appName.setForeground(TEXT_WHITE);

        JLabel appSub = new JLabel("Productividad Personal");
        appSub.setFont(FONT_SMALL);
        appSub.setForeground(TEXT_MUTED);

        JPanel namePanel = new JPanel();
        namePanel.setLayout(new BoxLayout(namePanel, BoxLayout.Y_AXIS));
        namePanel.setBackground(BG_SIDEBAR);
        namePanel.add(appName);
        namePanel.add(Box.createVerticalStrut(2));
        namePanel.add(appSub);
        logoPanel.add(namePanel, BorderLayout.CENTER);
        sidebarPanel.add(logoPanel);

        // Separador
        sidebarPanel.add(buildSeparator());

        // Fecha de hoy
        JPanel datePanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        datePanel.setBackground(BG_SIDEBAR);
        datePanel.setBorder(new EmptyBorder(4, 20, 12, 4));
        datePanel.setMaximumSize(new Dimension(220, 40));
        LocalDate today = LocalDate.now();
        String dayName = today.getDayOfWeek().getDisplayName(TextStyle.FULL, new Locale("es", "CR"));
        String dateStr = today.format(DateTimeFormatter.ofPattern("d 'de' MMMM", new Locale("es")));
        JLabel dateLabel = new JLabel(capitalize(dayName) + ", " + dateStr);
        dateLabel.setFont(FONT_SMALL);
        dateLabel.setForeground(TEXT_MUTED);
        datePanel.add(dateLabel);
        sidebarPanel.add(datePanel);

        // Navegación
        JLabel navLabel = new JLabel("MÓDULOS");
        navLabel.setFont(new Font("SansSerif", Font.BOLD, 10));
        navLabel.setForeground(TEXT_MUTED);
        navLabel.setBorder(new EmptyBorder(0, 22, 8, 0));
        navLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        sidebarPanel.add(navLabel);

        addNavButton("  Tareas",        "TASKS",   COLOR_TASKS,   true);
        addNavButton("  Hábitos",       "HABITS",  COLOR_HABITS,  false);
        addNavButton("  Enfoque",       "FOCUS",   COLOR_FOCUS,   false);
        addNavButton("  Reporte Diario","REPORT",  COLOR_REPORT,  false);

        sidebarPanel.add(Box.createVerticalGlue());

        // Footer
        JPanel footer = new JPanel(new BorderLayout());
        footer.setBackground(BG_SIDEBAR);
        footer.setBorder(new EmptyBorder(12, 20, 20, 20));
        footer.setMaximumSize(new Dimension(220, 60));
        JLabel footerLabel = new JLabel("Universidad CENFOTEC");
        footerLabel.setFont(FONT_SMALL);
        footerLabel.setForeground(TEXT_MUTED);
        footer.add(footerLabel, BorderLayout.CENTER);
        sidebarPanel.add(footer);

        return sidebarPanel;
    }

    private void addNavButton(String text, String card, Color accentColor, boolean selected) {
        NavButton btn = new NavButton(text, accentColor);
        btn.setMaximumSize(new Dimension(220, 48));
        btn.setSelected(selected);

        btn.addActionListener(e -> {
            cardLayout.show(contentPanel, card);
            refreshPanel(card);
        });

        navGroup.add(btn);
        sidebarPanel.add(btn);
        sidebarPanel.add(Box.createVerticalStrut(4));
    }

    private void refreshPanel(String card) {
        SwingUtilities.invokeLater(() -> {
            switch (card) {
                case "TASKS"  -> taskController.loadTasks();
                case "HABITS" -> habitController.loadHabits();
                case "FOCUS"  -> focusController.loadSessions();
                case "REPORT" -> reportPanel.refresh();
            }
        });
    }

    // Área de contenido
    private JPanel buildContent() {
        contentPanel.setBackground(BG_MAIN);

        taskPanel   = new TaskPanel(taskController);
        habitPanel  = new HabitPanel(habitController);
        focusPanel  = new FocusPanel(focusController);
        reportPanel = new ReportPanel(taskController, habitController, focusController);

        taskController.setTaskPanel(taskPanel);
        habitController.setHabitPanel(habitPanel);
        focusController.setFocusPanel(focusPanel);

        contentPanel.add(taskPanel,   "TASKS");
        contentPanel.add(habitPanel,  "HABITS");
        contentPanel.add(focusPanel,  "FOCUS");
        contentPanel.add(reportPanel, "REPORT");

        cardLayout.show(contentPanel, "TASKS");
        return contentPanel;
    }

    // Carga inicial de datos
    public void loadInitialData() {
        taskController.loadTasks();
    }

    // Utilidades
    private Component buildSeparator() {
        JSeparator sep = new JSeparator();
        sep.setForeground(new Color(51, 65, 85));
        sep.setBackground(new Color(51, 65, 85));
        sep.setMaximumSize(new Dimension(200, 1));
        JPanel p = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 8));
        p.setBackground(BG_SIDEBAR);
        p.setMaximumSize(new Dimension(220, 17));
        p.add(sep);
        return p;
    }

    private String capitalize(String s) {
        if (s == null || s.isEmpty()) return s;
        return Character.toUpperCase(s.charAt(0)) + s.substring(1);
    }

    // Inner class: botón de navegación personalizado
    private static class NavButton extends JToggleButton {
        private final Color accent;
        private boolean hovered = false;

        NavButton(String text, Color accent) {
            super(text);
            this.accent = accent;
            setFont(new Font("SansSerif", Font.PLAIN, 13));
            setForeground(new Color(203, 213, 225));
            setFocusPainted(false);
            setBorderPainted(false);
            setContentAreaFilled(false);
            setOpaque(false);
            setHorizontalAlignment(SwingConstants.LEFT);
            setBorder(new EmptyBorder(0, 20, 0, 20));
            setPreferredSize(new Dimension(220, 44));

            addMouseListener(new MouseAdapter() {
                public void mouseEntered(MouseEvent e) { hovered = true;  repaint(); }
                public void mouseExited(MouseEvent  e) { hovered = false; repaint(); }
            });
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            int w = getWidth(), h = getHeight();

            if (isSelected()) {
                // Fondo activo
                g2.setColor(new Color(30, 41, 59));
                g2.fillRoundRect(8, 2, w - 16, h - 4, 10, 10);
                // Barra indicadora izquierda
                g2.setColor(accent);
                g2.fillRoundRect(8, 2, 4, h - 4, 4, 4);
                setForeground(Color.WHITE);
            } else if (hovered) {
                g2.setColor(new Color(30, 41, 59, 180));
                g2.fillRoundRect(8, 2, w - 16, h - 4, 10, 10);
                setForeground(new Color(226, 232, 240));
            } else {
                setForeground(new Color(148, 163, 184));
            }

            g2.dispose();
            super.paintComponent(g);
        }
    }
}
