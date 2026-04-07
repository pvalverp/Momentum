package momentum.view;

import momentum.controller.HabitController;
import momentum.model.Habit;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.util.List;

/**
 * Vista del Componente de Hábitos.
 * Muestra hábitos activos, permite marcar cumplimiento diario
 * y visualiza el porcentaje de cumplimiento semanal.
 */
public class HabitPanel extends JPanel {

    private final HabitController controller;
    private JPanel habitsContainer;
    private JLabel lblTotalHabits;
    private JLabel lblCompletedToday;

    public HabitPanel(HabitController controller) {
        this.controller = controller;
        controller.setHabitPanel(this);
        initUI();
    }

    private void initUI() {
        setBackground(MainFrame.BG_MAIN);
        setLayout(new BorderLayout());
        setBorder(new EmptyBorder(24, 24, 24, 24));
        add(buildHeader(), BorderLayout.NORTH);
        add(buildContent(), BorderLayout.CENTER);
    }

    private JPanel buildHeader() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(MainFrame.BG_MAIN);
        header.setBorder(new EmptyBorder(0, 0, 20, 0));

        JLabel title = new JLabel("Mis Hábitos");
        title.setFont(MainFrame.FONT_TITLE);
        title.setForeground(MainFrame.TEXT_PRIMARY);

        JLabel subtitle = new JLabel("Registra y da seguimiento a tus hábitos diarios");
        subtitle.setFont(MainFrame.FONT_BODY);
        subtitle.setForeground(MainFrame.TEXT_SECONDARY);

        JPanel titlePanel = new JPanel();
        titlePanel.setLayout(new BoxLayout(titlePanel, BoxLayout.Y_AXIS));
        titlePanel.setBackground(MainFrame.BG_MAIN);
        titlePanel.add(title);
        titlePanel.add(Box.createVerticalStrut(4));
        titlePanel.add(subtitle);

        JButton btnNew = TaskPanel.createButton("+ Nuevo Hábito", MainFrame.COLOR_HABITS);
        btnNew.addActionListener(e -> openHabitForm(null));

        header.add(titlePanel, BorderLayout.WEST);
        header.add(btnNew,     BorderLayout.EAST);
        return header;
    }

    private JPanel buildContent() {
        JPanel content = new JPanel(new BorderLayout());
        content.setBackground(MainFrame.BG_MAIN);

        // Stats bar
        JPanel statsBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 16, 0));
        statsBar.setBackground(MainFrame.BG_MAIN);
        statsBar.setBorder(new EmptyBorder(0, 0, 16, 0));

        lblTotalHabits   = buildStatChip("0 hábitos activos",    MainFrame.COLOR_HABITS);
        lblCompletedToday= buildStatChip("0 completados hoy",    new Color(99, 102, 241));
        statsBar.add(lblTotalHabits);
        statsBar.add(lblCompletedToday);

        content.add(statsBar, BorderLayout.NORTH);

        // Contenedor de hábitos con scroll
        habitsContainer = new JPanel();
        habitsContainer.setLayout(new BoxLayout(habitsContainer, BoxLayout.Y_AXIS));
        habitsContainer.setBackground(MainFrame.BG_MAIN);

        JScrollPane scroll = new JScrollPane(habitsContainer);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.getViewport().setBackground(MainFrame.BG_MAIN);
        scroll.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
        content.add(scroll, BorderLayout.CENTER);

        return content;
    }

    // Actualizar vista con lista de hábitos
    public void displayHabits(List<Habit> habits) {
        habitsContainer.removeAll();

        long completedCount = habits.stream().filter(Habit::isCompletedToday).count();
        lblTotalHabits.setText("  " + habits.size() + " hábitos activos  ");
        lblCompletedToday.setText("  " + completedCount + " completados hoy  ");

        if (habits.isEmpty()) {
            JLabel empty = new JLabel("No hay hábitos activos. ¡Crea uno nuevo!");
            empty.setFont(MainFrame.FONT_BODY);
            empty.setForeground(MainFrame.TEXT_SECONDARY);
            empty.setAlignmentX(Component.CENTER_ALIGNMENT);
            empty.setBorder(new EmptyBorder(40, 0, 0, 0));
            habitsContainer.add(empty);
        } else {
            for (Habit h : habits) {
                habitsContainer.add(buildHabitCard(h));
                habitsContainer.add(Box.createVerticalStrut(10));
            }
        }

        habitsContainer.revalidate();
        habitsContainer.repaint();
    }

    // Tarjeta individual de hábito
    private JPanel buildHabitCard(Habit habit) {
        JPanel card = new RoundedPanel(12, MainFrame.BG_CARD);
        card.setLayout(new BorderLayout());
        card.setBorder(new EmptyBorder(16, 20, 16, 20));
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 90));

        // Izquierda: checkbox + nombre + descripción
        JPanel leftPanel = new JPanel();
        leftPanel.setLayout(new BoxLayout(leftPanel, BoxLayout.Y_AXIS));
        leftPanel.setBackground(MainFrame.BG_CARD);

        JPanel nameRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        nameRow.setBackground(MainFrame.BG_CARD);

        JCheckBox check = new JCheckBox();
        check.setSelected(habit.isCompletedToday());
        check.setBackground(MainFrame.BG_CARD);
        check.addActionListener(e -> controller.toggleDailyCompletion(habit.getId(), check.isSelected()));

        JLabel lblName = new JLabel(habit.getName());
        lblName.setFont(MainFrame.FONT_SUBTITLE);
        lblName.setForeground(habit.isCompletedToday() ? MainFrame.TEXT_SECONDARY : MainFrame.TEXT_PRIMARY);

        nameRow.add(check);
        nameRow.add(lblName);
        leftPanel.add(nameRow);

        if (habit.getDescription() != null && !habit.getDescription().isBlank()) {
            JLabel desc = new JLabel("   " + habit.getDescription());
            desc.setFont(MainFrame.FONT_SMALL);
            desc.setForeground(MainFrame.TEXT_MUTED);
            leftPanel.add(desc);
        }

        // Derecha: barra de progreso semanal + botones
        JPanel rightPanel = new JPanel(new BorderLayout(12, 0));
        rightPanel.setBackground(MainFrame.BG_CARD);

        // Barra progreso
        JPanel progressPanel = new JPanel();
        progressPanel.setLayout(new BoxLayout(progressPanel, BoxLayout.Y_AXIS));
        progressPanel.setBackground(MainFrame.BG_CARD);

        double pct = habit.getWeeklyPercentage();
        JLabel pctLabel = new JLabel(String.format("%.0f%% semanal", pct));
        pctLabel.setFont(new Font("SansSerif", Font.BOLD, 12));
        pctLabel.setForeground(pct >= 70 ? MainFrame.COLOR_HABITS :
                               pct >= 40 ? new Color(245, 158, 11) : new Color(239, 68, 68));
        pctLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JProgressBar bar = new JProgressBar(0, 100);
        bar.setValue((int) pct);
        bar.setStringPainted(false);
        bar.setPreferredSize(new Dimension(120, 8));
        bar.setMaximumSize(new Dimension(120, 8));
        bar.setForeground(pct >= 70 ? MainFrame.COLOR_HABITS :
                          pct >= 40 ? new Color(245, 158, 11) : new Color(239, 68, 68));
        bar.setBackground(MainFrame.BORDER_LIGHT);
        bar.setBorderPainted(false);
        bar.setAlignmentX(Component.CENTER_ALIGNMENT);

        progressPanel.add(pctLabel);
        progressPanel.add(Box.createVerticalStrut(4));
        progressPanel.add(bar);

        // Botones editar/eliminar
        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
        btnPanel.setBackground(MainFrame.BG_CARD);
        JButton btnEdit = TaskPanel.createSmallButton("Editar",   MainFrame.COLOR_HABITS);
        JButton btnDel  = TaskPanel.createSmallButton("Eliminar", new Color(239, 68, 68));
        btnEdit.setPreferredSize(new Dimension(80, 30));
        btnDel.setPreferredSize(new Dimension(80, 30));
        btnEdit.addActionListener(e -> openHabitForm(habit));
        btnDel.addActionListener(e  -> controller.deleteHabit(habit.getId()));
        btnPanel.add(btnEdit);
        btnPanel.add(btnDel);

        rightPanel.add(progressPanel, BorderLayout.CENTER);
        rightPanel.add(btnPanel,      BorderLayout.EAST);

        card.add(leftPanel,  BorderLayout.CENTER);
        card.add(rightPanel, BorderLayout.EAST);

        // Borde izquierdo de color si está completado
        if (habit.isCompletedToday()) {
            card.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createMatteBorder(0, 4, 0, 0, MainFrame.COLOR_HABITS),
                    new EmptyBorder(16, 16, 16, 20)
            ));
        }

        return card;
    }

    // Formulario de hábito
    private void openHabitForm(Habit habit) {
        JDialog dialog = new JDialog((Frame) SwingUtilities.getWindowAncestor(this),
                habit == null ? "Nuevo Hábito" : "Editar Hábito", true);
        dialog.setSize(420, 300);
        dialog.setLocationRelativeTo(this);
        dialog.setLayout(new BorderLayout());

        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(MainFrame.BG_CARD);
        form.setBorder(new EmptyBorder(20, 24, 8, 24));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 4, 8, 4);
        gbc.fill   = GridBagConstraints.HORIZONTAL;

        JTextField tfName = new JTextField(habit != null ? habit.getName()        : "", 25);
        JTextArea  taDesc = new JTextArea( habit != null ? habit.getDescription() : "", 3, 25);
        taDesc.setLineWrap(true); taDesc.setWrapStyleWord(true);
        JCheckBox cbActive = new JCheckBox("Hábito activo");
        cbActive.setSelected(habit == null || habit.isActive());
        cbActive.setBackground(MainFrame.BG_CARD);

        gbc.gridx = 0; gbc.gridy = 0; gbc.weightx = 0;
        JLabel lName = new JLabel("Nombre *:");
        lName.setFont(MainFrame.FONT_BOLD);
        form.add(lName, gbc);
        gbc.gridx = 1; gbc.weightx = 1;
        form.add(tfName, gbc);

        gbc.gridx = 0; gbc.gridy = 1; gbc.weightx = 0;
        JLabel lDesc = new JLabel("Descripción:");
        lDesc.setFont(MainFrame.FONT_BOLD);
        form.add(lDesc, gbc);
        gbc.gridx = 1; gbc.weightx = 1;
        form.add(new JScrollPane(taDesc), gbc);

        gbc.gridx = 1; gbc.gridy = 2;
        form.add(cbActive, gbc);

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 12));
        btnPanel.setBackground(MainFrame.BG_CARD);
        JButton btnCancel = TaskPanel.createSmallButton("Cancelar", MainFrame.TEXT_SECONDARY);
        JButton btnSave   = TaskPanel.createButton(habit == null ? "Crear" : "Guardar", MainFrame.COLOR_HABITS);

        btnCancel.addActionListener(e -> dialog.dispose());
        btnSave.addActionListener(e -> {
            String name = tfName.getText().trim();
            if (name.isEmpty()) {
                JOptionPane.showMessageDialog(dialog, "El nombre es obligatorio.", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            Habit h = habit != null ? habit : new Habit();
            h.setName(name);
            h.setDescription(taDesc.getText().trim());
            h.setActive(cbActive.isSelected());
            dialog.dispose();
            if (habit == null) controller.createHabit(h);
            else               controller.updateHabit(h);
        });

        btnPanel.add(btnCancel);
        btnPanel.add(btnSave);
        dialog.add(form,     BorderLayout.CENTER);
        dialog.add(btnPanel, BorderLayout.SOUTH);
        dialog.setVisible(true);
    }

    // Chip de estadística
    private JLabel buildStatChip(String text, Color color) {
        JLabel lbl = new JLabel("  " + text + "  ") {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(color.getRed(), color.getGreen(), color.getBlue(), 25));
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 20, 20);
                g2.setColor(color);
                g2.setStroke(new BasicStroke(1));
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 20, 20);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        lbl.setFont(MainFrame.FONT_BOLD);
        lbl.setForeground(color);
        lbl.setOpaque(false);
        lbl.setPreferredSize(new Dimension(180, 32));
        return lbl;
    }

    // Panel redondeado
    static class RoundedPanel extends JPanel {
        private final int radius;
        RoundedPanel(int radius, Color bg) {
            this.radius = radius;
            setBackground(bg);
            setOpaque(false);
        }
        @Override protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(getBackground());
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), radius, radius);
            g2.setColor(MainFrame.BORDER_LIGHT);
            g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, radius, radius);
            g2.dispose();
            super.paintComponent(g);
        }
    }
}
