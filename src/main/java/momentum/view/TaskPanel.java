package momentum.view;

import momentum.controller.TaskController;
import momentum.model.Task;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * Vista del Componente de Tareas.
 * Permite gestión completa (CRUD), filtros por estado/prioridad y búsqueda por texto.
 */
public class TaskPanel extends JPanel {

    private final TaskController controller;

    // Tabla
    private JTable          table;
    private DefaultTableModel tableModel;

    // Filtros
    private JTextField  searchField;
    private JComboBox<String> filterStatus;
    private JComboBox<String> filterPriority;

    // Botones
    private JButton btnNew, btnEdit, btnDelete, btnToggle, btnClear;

    private static final DateTimeFormatter DATE_FMT = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    public TaskPanel(TaskController controller) {
        this.controller = controller;
        controller.setTaskPanel(this);
        initUI();
    }

    // Construcción de la UI
    private void initUI() {
        setBackground(MainFrame.BG_MAIN);
        setLayout(new BorderLayout());
        setBorder(new EmptyBorder(24, 24, 24, 24));

        add(buildHeader(),  BorderLayout.NORTH);
        add(buildFilters(), BorderLayout.CENTER);
    }

    private JPanel buildHeader() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(MainFrame.BG_MAIN);
        header.setBorder(new EmptyBorder(0, 0, 16, 0));

        JLabel title = new JLabel("Gestión de Tareas");
        title.setFont(MainFrame.FONT_TITLE);
        title.setForeground(MainFrame.TEXT_PRIMARY);

        JLabel subtitle = new JLabel("Organiza y da seguimiento a tus tareas");
        subtitle.setFont(MainFrame.FONT_BODY);
        subtitle.setForeground(MainFrame.TEXT_SECONDARY);

        JPanel titlePanel = new JPanel();
        titlePanel.setLayout(new BoxLayout(titlePanel, BoxLayout.Y_AXIS));
        titlePanel.setBackground(MainFrame.BG_MAIN);
        titlePanel.add(title);
        titlePanel.add(Box.createVerticalStrut(4));
        titlePanel.add(subtitle);

        btnNew = createButton("+ Nueva Tarea", MainFrame.COLOR_TASKS);
        btnNew.addActionListener(e -> openTaskForm(null));

        header.add(titlePanel, BorderLayout.WEST);
        header.add(btnNew,     BorderLayout.EAST);
        return header;
    }

    private JPanel buildFilters() {
        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.setBackground(MainFrame.BG_MAIN);

        // --- Fila de filtros ---
        JPanel filterBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        filterBar.setBackground(MainFrame.BG_MAIN);
        filterBar.setBorder(new EmptyBorder(0, 0, 12, 0));

        searchField = new JTextField(20);
        searchField.setFont(MainFrame.FONT_BODY);
        searchField.setPreferredSize(new Dimension(220, 34));
        searchField.putClientProperty("JTextField.placeholderText", "Buscar tareas...");
        searchField.addActionListener(e -> applyFilters());

        filterStatus = new JComboBox<>(new String[]{"Todos", "Pendientes", "Completadas"});
        filterStatus.setFont(MainFrame.FONT_BODY);
        filterStatus.setPreferredSize(new Dimension(140, 34));
        filterStatus.addActionListener(e -> applyFilters());

        filterPriority = new JComboBox<>(new String[]{"Todas", "Alta", "Media", "Baja"});
        filterPriority.setFont(MainFrame.FONT_BODY);
        filterPriority.setPreferredSize(new Dimension(120, 34));
        filterPriority.addActionListener(e -> applyFilters());

        btnClear = createSmallButton("Limpiar", MainFrame.TEXT_SECONDARY);
        btnClear.addActionListener(e -> clearFilters());

        filterBar.add(new JLabel("Buscar:"));
        filterBar.add(searchField);
        filterBar.add(Box.createHorizontalStrut(8));
        filterBar.add(new JLabel("Estado:"));
        filterBar.add(filterStatus);
        filterBar.add(Box.createHorizontalStrut(8));
        filterBar.add(new JLabel("Prioridad:"));
        filterBar.add(filterPriority);
        filterBar.add(Box.createHorizontalStrut(8));
        filterBar.add(btnClear);

        wrapper.add(filterBar, BorderLayout.NORTH);
        wrapper.add(buildTableCard(), BorderLayout.CENTER);
        return wrapper;
    }

    private JPanel buildTableCard() {
        JPanel card = new JPanel(new BorderLayout());
        card.setBackground(MainFrame.BG_CARD);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(MainFrame.BORDER_LIGHT, 1),
                new EmptyBorder(0, 0, 0, 0)
        ));
        card.putClientProperty("JComponent.roundRect", true);

        // Tabla
        String[] cols = {"#", "Título", "Categoría", "Prioridad", "Fecha Límite", "Estado"};
        tableModel = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
            @Override public Class<?> getColumnClass(int c) { return String.class; }
        };
        table = new JTable(tableModel);
        table.setFont(MainFrame.FONT_BODY);
        table.setRowHeight(42);
        table.setShowGrid(false);
        table.setIntercellSpacing(new Dimension(0, 0));
        table.setSelectionBackground(new Color(239, 246, 255));
        table.setSelectionForeground(MainFrame.TEXT_PRIMARY);
        table.setFillsViewportHeight(true);
        table.setBackground(MainFrame.BG_CARD);

        // Header de la tabla
        JTableHeader header = table.getTableHeader();
        header.setFont(new Font("SansSerif", Font.BOLD, 12));
        header.setBackground(new Color(248, 250, 252));
        header.setForeground(MainFrame.TEXT_SECONDARY);
        header.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, MainFrame.BORDER_LIGHT));
        header.setPreferredSize(new Dimension(0, 40));

        // Anchos de columna
        setColumnWidths(table, 40, 0, 130, 90, 110, 100);

        // Renderer personalizado
        table.setDefaultRenderer(String.class, new TaskCellRenderer());

        // Doble clic para editar
        table.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2 && table.getSelectedRow() >= 0) {
                    editSelectedTask();
                }
            }
        });

        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.getViewport().setBackground(MainFrame.BG_CARD);
        card.add(scroll, BorderLayout.CENTER);

        // Barra de acciones inferior
        card.add(buildActionBar(), BorderLayout.SOUTH);
        return card;
    }

    private JPanel buildActionBar() {
        JPanel bar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 10));
        bar.setBackground(new Color(248, 250, 252));
        bar.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, MainFrame.BORDER_LIGHT));

        btnToggle = createSmallButton("Completar/Reabrir", new Color(16, 185, 129));
        btnEdit   = createSmallButton("Editar",   MainFrame.COLOR_TASKS);
        btnDelete = createSmallButton("Eliminar", new Color(239, 68, 68));

        btnToggle.addActionListener(e -> toggleSelected());
        btnEdit.addActionListener(e   -> editSelectedTask());
        btnDelete.addActionListener(e -> deleteSelected());

        bar.add(btnToggle);
        bar.add(btnEdit);
        bar.add(btnDelete);
        return bar;
    }

    // Acciones
    private void applyFilters() {
        Boolean completed = switch (filterStatus.getSelectedIndex()) {
            case 1 -> false;
            case 2 -> true;
            default -> null;
        };
        Task.Priority priority = switch (filterPriority.getSelectedIndex()) {
            case 1 -> Task.Priority.ALTA;
            case 2 -> Task.Priority.MEDIA;
            case 3 -> Task.Priority.BAJA;
            default -> null;
        };
        String text = searchField.getText().trim().isEmpty() ? null : searchField.getText().trim();
        controller.applyFilter(completed, priority, text);
    }

    private void clearFilters() {
        searchField.setText("");
        filterStatus.setSelectedIndex(0);
        filterPriority.setSelectedIndex(0);
        controller.loadTasks();
    }

    private void editSelectedTask() {
        int row = table.getSelectedRow();
        if (row < 0) { showNoSelection(); return; }
        int id = Integer.parseInt(tableModel.getValueAt(row, 0).toString());
        // Reconstruir Task del modelo
        Task t = buildTaskFromRow(row, id);
        openTaskForm(t);
    }

    private void deleteSelected() {
        int row = table.getSelectedRow();
        if (row < 0) { showNoSelection(); return; }
        int id = Integer.parseInt(tableModel.getValueAt(row, 0).toString());
        controller.deleteTask(id);
    }

    private void toggleSelected() {
        int row = table.getSelectedRow();
        if (row < 0) { showNoSelection(); return; }
        int id = Integer.parseInt(tableModel.getValueAt(row, 0).toString());
        boolean isCompleted = "Completada".equals(tableModel.getValueAt(row, 5));
        controller.toggleComplete(id, isCompleted);
    }

    private void showNoSelection() {
        JOptionPane.showMessageDialog(this, "Selecciona una tarea primero.", "Aviso", JOptionPane.WARNING_MESSAGE);
    }

    // Formulario de tarea (crear / editar)
    private void openTaskForm(Task task) {
        JDialog dialog = new JDialog((Frame) SwingUtilities.getWindowAncestor(this),
                task == null ? "Nueva Tarea" : "Editar Tarea", true);
        dialog.setSize(480, 420);
        dialog.setLocationRelativeTo(this);
        dialog.setLayout(new BorderLayout());

        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(MainFrame.BG_CARD);
        form.setBorder(new EmptyBorder(20, 24, 8, 24));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 4, 6, 4);
        gbc.fill   = GridBagConstraints.HORIZONTAL;

        JTextField  tfTitle    = new JTextField(task != null ? task.getTitle()       : "", 25);
        JTextArea   taDesc     = new JTextArea( task != null ? task.getDescription() : "", 3, 25);
        taDesc.setLineWrap(true);
        taDesc.setWrapStyleWord(true);
        JScrollPane descScroll = new JScrollPane(taDesc);
        JComboBox<Task.Priority> cbPriority = new JComboBox<>(Task.Priority.values());
        if (task != null && task.getPriority() != null) cbPriority.setSelectedItem(task.getPriority());
        else cbPriority.setSelectedItem(Task.Priority.MEDIA);
        JTextField  tfCategory = new JTextField(task != null ? (task.getCategory() != null ? task.getCategory() : "") : "", 25);
        JTextField  tfDate     = new JTextField(task != null && task.getDueDate() != null
                ? task.getDueDate().format(DATE_FMT) : "", 10);
        tfDate.putClientProperty("JTextField.placeholderText", "dd/MM/yyyy");

        int r = 0;
        addFormRow(form, gbc, r++, "Título *:", tfTitle);
        addFormRow(form, gbc, r++, "Descripción:", descScroll);
        addFormRow(form, gbc, r++, "Prioridad *:", cbPriority);
        addFormRow(form, gbc, r++, "Categoría:", tfCategory);
        addFormRow(form, gbc, r,   "Fecha límite:", tfDate);

        // Botones
        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 12));
        btnPanel.setBackground(MainFrame.BG_CARD);
        JButton btnCancel = createSmallButton("Cancelar", MainFrame.TEXT_SECONDARY);
        JButton btnSave   = createButton(task == null ? "Crear Tarea" : "Guardar Cambios", MainFrame.COLOR_TASKS);
        btnCancel.addActionListener(e -> dialog.dispose());
        btnSave.addActionListener(e -> {
            String title = tfTitle.getText().trim();
            if (title.isEmpty()) {
                JOptionPane.showMessageDialog(dialog, "El título es obligatorio.", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            Task t = task != null ? task : new Task();
            t.setTitle(title);
            t.setDescription(taDesc.getText().trim());
            t.setPriority((Task.Priority) cbPriority.getSelectedItem());
            t.setCategory(tfCategory.getText().trim().isEmpty() ? null : tfCategory.getText().trim());
            String dateStr = tfDate.getText().trim();
            if (!dateStr.isEmpty()) {
                try {
                    t.setDueDate(LocalDate.parse(dateStr, DATE_FMT));
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(dialog, "Fecha inválida. Usa dd/MM/yyyy.", "Error", JOptionPane.ERROR_MESSAGE);
                    return;
                }
            } else {
                t.setDueDate(null);
            }
            dialog.dispose();
            if (task == null) controller.createTask(t);
            else              controller.updateTask(t);
        });
        btnPanel.add(btnCancel);
        btnPanel.add(btnSave);

        dialog.add(form,     BorderLayout.CENTER);
        dialog.add(btnPanel, BorderLayout.SOUTH);
        dialog.setVisible(true);
    }

    private void addFormRow(JPanel panel, GridBagConstraints gbc, int row, String label, Component field) {
        gbc.gridx = 0; gbc.gridy = row; gbc.weightx = 0;
        JLabel lbl = new JLabel(label);
        lbl.setFont(MainFrame.FONT_BOLD);
        lbl.setForeground(MainFrame.TEXT_PRIMARY);
        panel.add(lbl, gbc);
        gbc.gridx = 1; gbc.weightx = 1;
        panel.add(field, gbc);
    }

    private Task buildTaskFromRow(int row, int id) {
        Task t = new Task();
        t.setId(id);
        t.setTitle(tableModel.getValueAt(row, 1).toString());
        String cat = tableModel.getValueAt(row, 2).toString();
        t.setCategory(cat.isEmpty() ? null : cat);
        t.setPriority(Task.Priority.fromString(tableModel.getValueAt(row, 3).toString()));
        String dateStr = tableModel.getValueAt(row, 4).toString();
        if (!dateStr.isEmpty() && !dateStr.equals("—")) {
            try { t.setDueDate(LocalDate.parse(dateStr, DATE_FMT)); } catch (Exception ignored) {}
        }
        t.setCompleted("Completada".equals(tableModel.getValueAt(row, 5)));
        return t;
    }

    // Actualizar tabla desde el controlador
    public void displayTasks(List<Task> tasks) {
        tableModel.setRowCount(0);
        for (Task t : tasks) {
            tableModel.addRow(new Object[]{
                    t.getId(),
                    t.getTitle(),
                    t.getCategory() != null ? t.getCategory() : "",
                    t.getPriority() != null ? t.getPriority().getLabel() : "Media",
                    t.getDueDate() != null  ? t.getDueDate().format(DATE_FMT) : "—",
                    t.isCompleted()         ? "Completada" : "Pendiente"
            });
        }
    }

    // Fábrica de botones
    public static JButton createButton(String text, Color bg) {
        JButton btn = new JButton(text) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(getModel().isPressed()  ? bg.darker() :
                            getModel().isRollover() ? bg.brighter() : bg);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        btn.setFont(MainFrame.FONT_BOLD);
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setContentAreaFilled(false);
        btn.setOpaque(false);
        btn.setPreferredSize(new Dimension(160, 38));
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return btn;
    }

    public static JButton createSmallButton(String text, Color bg) {
        JButton btn = createButton(text, bg);
        btn.setPreferredSize(new Dimension(140, 32));
        btn.setFont(MainFrame.FONT_BODY);
        return btn;
    }

    private void setColumnWidths(JTable t, int... widths) {
        for (int i = 0; i < widths.length && i < t.getColumnCount(); i++) {
            TableColumn col = t.getColumnModel().getColumn(i);
            if (widths[i] > 0) {
                col.setPreferredWidth(widths[i]);
                col.setMaxWidth(widths[i] == 40 ? 50 : 9999);
            }
        }
    }

    // Renderer personalizado para la tabla
    private static class TaskCellRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value,
                boolean isSelected, boolean hasFocus, int row, int column) {
            super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
            setBorder(new EmptyBorder(0, 12, 0, 12));

            String status = table.getModel().getValueAt(row, 5).toString();
            boolean completed = "Completada".equals(status);

            if (!isSelected) {
                setBackground(row % 2 == 0 ? Color.WHITE : new Color(249, 250, 251));
                setForeground(completed ? MainFrame.TEXT_MUTED : MainFrame.TEXT_PRIMARY);
            }

            // Columna de estado con color
            if (column == 5) {
                setHorizontalAlignment(SwingConstants.CENTER);
                if (!isSelected) {
                    if (completed) {
                        setForeground(new Color(16, 185, 129));
                        setFont(MainFrame.FONT_BOLD);
                    } else {
                        setForeground(new Color(245, 158, 11));
                        setFont(MainFrame.FONT_BOLD);
                    }
                }
            } else if (column == 3) {
                // Prioridad con color
                setHorizontalAlignment(SwingConstants.CENTER);
                if (!isSelected) {
                    String prio = value != null ? value.toString() : "";
                    setForeground(switch (prio) {
                        case "Alta"  -> new Color(239, 68, 68);
                        case "Media" -> new Color(245, 158, 11);
                        case "Baja"  -> new Color(16, 185, 129);
                        default -> MainFrame.TEXT_PRIMARY;
                    });
                    setFont(MainFrame.FONT_BOLD);
                }
            } else {
                setHorizontalAlignment(SwingConstants.LEFT);
                if (!isSelected) setFont(column == 1 ? MainFrame.FONT_BOLD : MainFrame.FONT_BODY);
            }
            return this;
        }
    }
}
