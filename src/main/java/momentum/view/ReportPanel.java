package momentum.view;

import momentum.controller.FocusController;
import momentum.controller.HabitController;
import momentum.controller.TaskController;
import momentum.model.FocusSession;
import momentum.model.Habit;
import momentum.model.Task;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.TextStyle;
import java.util.List;
import java.util.Locale;

/**
 * Vista del Reporte Diario.
 * Consolida las tareas completadas hoy, los hábitos cumplidos
 * y las sesiones de enfoque del día en un panel unificado.
 */
public class ReportPanel extends JPanel {

    private final TaskController  taskController;
    private final HabitController habitController;
    private final FocusController focusController;

    private final JLabel lblStatTasksVal  = makeStatValue("0");
    private final JLabel lblStatHabitsVal = makeStatValue("0");
    private final JLabel lblStatFocusVal  = makeStatValue("0 min");

    private final JPanel tasksListPanel  = makeListInner();
    private final JPanel habitsListPanel = makeListInner();
    private final JPanel focusListPanel  = makeListInner();

    public ReportPanel(TaskController taskController,
                       HabitController habitController,
                       FocusController focusController) {
        this.taskController  = taskController;
        this.habitController = habitController;
        this.focusController = focusController;
        initUI();
    }

    private void initUI() {
        setBackground(MainFrame.BG_MAIN);
        setLayout(new BorderLayout());
        setBorder(new EmptyBorder(24, 24, 24, 24));
        add(buildHeader(),  BorderLayout.NORTH);
        add(buildContent(), BorderLayout.CENTER);
    }

    // Header
    private JPanel buildHeader() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(MainFrame.BG_MAIN);
        header.setBorder(new EmptyBorder(0, 0, 20, 0));

        JPanel titleBlock = new JPanel();
        titleBlock.setLayout(new BoxLayout(titleBlock, BoxLayout.Y_AXIS));
        titleBlock.setBackground(MainFrame.BG_MAIN);

        JLabel title = new JLabel("Reporte Diario");
        title.setFont(MainFrame.FONT_TITLE);
        title.setForeground(MainFrame.TEXT_PRIMARY);

        LocalDate today   = LocalDate.now();
        String dayName    = today.getDayOfWeek().getDisplayName(TextStyle.FULL, new Locale("es", "CR"));
        String dateStr    = today.format(DateTimeFormatter.ofPattern("d 'de' MMMM, yyyy", new Locale("es")));
        JLabel lblDate    = new JLabel(capitalize(dayName) + " — " + dateStr);
        lblDate.setFont(MainFrame.FONT_BODY);
        lblDate.setForeground(MainFrame.TEXT_SECONDARY);

        titleBlock.add(title);
        titleBlock.add(Box.createVerticalStrut(4));
        titleBlock.add(lblDate);

        JButton btnRefresh = TaskPanel.createSmallButton("Actualizar", MainFrame.COLOR_REPORT);
        btnRefresh.addActionListener(e -> refresh());

        header.add(titleBlock, BorderLayout.WEST);
        header.add(btnRefresh, BorderLayout.EAST);
        return header;
    }

    // Contenido principal (scroll)
    private JScrollPane buildContent() {
        JPanel content = new JPanel();
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));
        content.setBackground(MainFrame.BG_MAIN);

        // Fila de tarjetas resumen
        JPanel statsRow = new JPanel(new GridLayout(1, 3, 16, 0));
        statsRow.setBackground(MainFrame.BG_MAIN);
        statsRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 110));

        statsRow.add(buildStatCard(lblStatTasksVal,  "Tareas completadas hoy",  MainFrame.COLOR_TASKS));
        statsRow.add(buildStatCard(lblStatHabitsVal, "Hábitos cumplidos hoy",   MainFrame.COLOR_HABITS));
        statsRow.add(buildStatCard(lblStatFocusVal,  "Tiempo de enfoque hoy",   MainFrame.COLOR_FOCUS));

        content.add(statsRow);
        content.add(Box.createVerticalStrut(20));

        // Fila de listas de detalle
        JPanel detailRow = new JPanel(new GridLayout(1, 3, 16, 0));
        detailRow.setBackground(MainFrame.BG_MAIN);

        detailRow.add(buildListCard("Tareas Completadas",  tasksListPanel,  MainFrame.COLOR_TASKS));
        detailRow.add(buildListCard("Hábitos Cumplidos",   habitsListPanel, MainFrame.COLOR_HABITS));
        detailRow.add(buildListCard("Sesiones de Enfoque", focusListPanel,  MainFrame.COLOR_FOCUS));

        content.add(detailRow);
        content.add(Box.createVerticalGlue());

        JScrollPane scroll = new JScrollPane(content);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.getViewport().setBackground(MainFrame.BG_MAIN);
        scroll.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        return scroll;
    }

    // Refrescar datos (llamado por MainFrame al cambiar pestaña)
    public void refresh() {
        // Tareas completadas hoy
        List<Task> tasks = taskController.getService().getCompletedToday();
        lblStatTasksVal.setText(String.valueOf(tasks.size()));
        tasksListPanel.removeAll();
        if (tasks.isEmpty()) {
            tasksListPanel.add(buildEmptyLabel("Sin tareas completadas hoy"));
        } else {
            for (Task t : tasks) {
                tasksListPanel.add(buildItemRow("✓  " + t.getTitle(), MainFrame.COLOR_TASKS));
                tasksListPanel.add(Box.createVerticalStrut(4));
            }
        }

        // Hábitos completados hoy
        List<Habit> habits = habitController.getService().getHabitsCompletedToday();
        lblStatHabitsVal.setText(String.valueOf(habits.size()));
        habitsListPanel.removeAll();
        if (habits.isEmpty()) {
            habitsListPanel.add(buildEmptyLabel("Sin hábitos completados hoy"));
        } else {
            for (Habit h : habits) {
                habitsListPanel.add(buildItemRow("✓  " + h.getName(), MainFrame.COLOR_HABITS));
                habitsListPanel.add(Box.createVerticalStrut(4));
            }
        }

        // Sesiones de enfoque de hoy
        List<FocusSession> sessions = focusController.getService().getTodaySessions();
        int totalMin = focusController.getService().getTotalMinutesToday();
        lblStatFocusVal.setText(totalMin + " min");
        focusListPanel.removeAll();
        if (sessions.isEmpty()) {
            focusListPanel.add(buildEmptyLabel("Sin sesiones hoy"));
        } else {
            DateTimeFormatter tf = DateTimeFormatter.ofPattern("HH:mm");
            for (FocusSession s : sessions) {
                String label = s.getDurationMinutes() + " min";
                if (s.getStartTime() != null) label += "  (" + s.getStartTime().format(tf) + ")";
                label += s.isCompleted() ? "  ✓" : "  (incompleta)";
                focusListPanel.add(buildItemRow(label, MainFrame.COLOR_FOCUS));
                focusListPanel.add(Box.createVerticalStrut(4));
            }
        }

        tasksListPanel.revalidate();  tasksListPanel.repaint();
        habitsListPanel.revalidate(); habitsListPanel.repaint();
        focusListPanel.revalidate();  focusListPanel.repaint();
        revalidate();
        repaint();
    }

    // Builders de sub-componentes
    private JPanel buildStatCard(JLabel valueLabel, String description, Color color) {
        JPanel card = new HabitPanel.RoundedPanel(12, MainFrame.BG_CARD);
        card.setLayout(new BorderLayout());

        // Barra de color superior
        JPanel topBar = new JPanel();
        topBar.setBackground(color);
        topBar.setPreferredSize(new Dimension(0, 5));

        // Contenido
        JPanel inner = new JPanel();
        inner.setLayout(new BoxLayout(inner, BoxLayout.Y_AXIS));
        inner.setBackground(MainFrame.BG_CARD);
        inner.setBorder(new EmptyBorder(16, 20, 16, 20));

        JLabel desc = new JLabel(description);
        desc.setFont(MainFrame.FONT_BODY);
        desc.setForeground(MainFrame.TEXT_SECONDARY);

        inner.add(valueLabel);
        inner.add(Box.createVerticalStrut(4));
        inner.add(desc);

        card.add(topBar, BorderLayout.NORTH);
        card.add(inner,  BorderLayout.CENTER);
        return card;
    }

    private JPanel buildListCard(String title, JPanel listInner, Color color) {
        JPanel card = new HabitPanel.RoundedPanel(12, MainFrame.BG_CARD);
        card.setLayout(new BorderLayout());
        card.setBorder(new EmptyBorder(20, 20, 20, 20));

        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(MainFrame.FONT_SUBTITLE);
        titleLabel.setForeground(color);
        titleLabel.setBorder(new EmptyBorder(0, 0, 12, 0));

        JScrollPane scroll = new JScrollPane(listInner);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.getViewport().setBackground(MainFrame.BG_CARD);

        card.add(titleLabel, BorderLayout.NORTH);
        card.add(scroll,     BorderLayout.CENTER);
        return card;
    }

    private JPanel buildItemRow(String text, Color accent) {
        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.setBackground(MainFrame.BG_CARD);
        wrapper.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));

        JPanel row = new JPanel(new BorderLayout());
        row.setBackground(MainFrame.BG_CARD);
        row.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 3, 0, 0, accent),
                new EmptyBorder(8, 12, 8, 8)
        ));

        JLabel lbl = new JLabel(text);
        lbl.setFont(MainFrame.FONT_BODY);
        lbl.setForeground(MainFrame.TEXT_PRIMARY);
        row.add(lbl, BorderLayout.CENTER);
        wrapper.add(row, BorderLayout.CENTER);
        return wrapper;
    }

    private JLabel buildEmptyLabel(String text) {
        JLabel lbl = new JLabel(text);
        lbl.setFont(MainFrame.FONT_BODY);
        lbl.setForeground(MainFrame.TEXT_MUTED);
        lbl.setBorder(new EmptyBorder(12, 4, 0, 0));
        return lbl;
    }

    // Fábricas estáticas
    private static JLabel makeStatValue(String initial) {
        JLabel lbl = new JLabel(initial);
        lbl.setFont(new Font("SansSerif", Font.BOLD, 36));
        lbl.setForeground(MainFrame.TEXT_PRIMARY);
        return lbl;
    }

    private static JPanel makeListInner() {
        JPanel p = new JPanel();
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.setBackground(MainFrame.BG_CARD);
        return p;
    }

    private String capitalize(String s) {
        if (s == null || s.isEmpty()) return s;
        return Character.toUpperCase(s.charAt(0)) + s.substring(1);
    }
}
