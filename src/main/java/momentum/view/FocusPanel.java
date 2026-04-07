package momentum.view;

import momentum.controller.FocusController;
import momentum.model.FocusSession;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * Vista del Componente de Enfoque.
 * Muestra un temporizador configurable tipo Pomodoro, con controles
 * de inicio/pausa/reinicio y un historial de sesiones del día.
 */
public class FocusPanel extends JPanel {

    private final FocusController controller;

    // Timer display
    private JLabel  lblTimer;
    private JLabel  lblStatus;

    // Configuración
    private JSpinner spinnerMinutes;

    // Botones
    private JButton btnStart, btnPause, btnReset;

    // Stats
    private JLabel lblTotalMin, lblSessionCount;

    // Historial
    private JPanel sessionsContainer;

    private static final DateTimeFormatter TIME_FMT = DateTimeFormatter.ofPattern("HH:mm");

    public FocusPanel(FocusController controller) {
        this.controller = controller;
        controller.setFocusPanel(this);
        initUI();
    }

    private void initUI() {
        setBackground(MainFrame.BG_MAIN);
        setLayout(new BorderLayout());
        setBorder(new EmptyBorder(24, 24, 24, 24));

        add(buildHeader(), BorderLayout.NORTH);

        JPanel center = new JPanel(new GridLayout(1, 2, 20, 0));
        center.setBackground(MainFrame.BG_MAIN);
        center.add(buildTimerCard());
        center.add(buildHistoryCard());
        add(center, BorderLayout.CENTER);
    }

    // ----------------------------------------------------------------
    // Header
    // ----------------------------------------------------------------
    private JPanel buildHeader() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(MainFrame.BG_MAIN);
        header.setBorder(new EmptyBorder(0, 0, 20, 0));

        JLabel title = new JLabel("Modo Enfoque");
        title.setFont(MainFrame.FONT_TITLE);
        title.setForeground(MainFrame.TEXT_PRIMARY);

        JLabel subtitle = new JLabel("Trabaja en bloques de concentración profunda");
        subtitle.setFont(MainFrame.FONT_BODY);
        subtitle.setForeground(MainFrame.TEXT_SECONDARY);

        JPanel titlePanel = new JPanel();
        titlePanel.setLayout(new BoxLayout(titlePanel, BoxLayout.Y_AXIS));
        titlePanel.setBackground(MainFrame.BG_MAIN);
        titlePanel.add(title);
        titlePanel.add(Box.createVerticalStrut(4));
        titlePanel.add(subtitle);

        header.add(titlePanel, BorderLayout.WEST);
        return header;
    }

    // ----------------------------------------------------------------
    // Tarjeta del temporizador
    // ----------------------------------------------------------------
    private JPanel buildTimerCard() {
        JPanel card = new HabitPanel.RoundedPanel(14, MainFrame.BG_CARD);
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBorder(new EmptyBorder(32, 32, 32, 32));

        // Título de sección
        JLabel sectionTitle = new JLabel("Temporizador");
        sectionTitle.setFont(MainFrame.FONT_SUBTITLE);
        sectionTitle.setForeground(MainFrame.TEXT_SECONDARY);
        sectionTitle.setAlignmentX(Component.CENTER_ALIGNMENT);

        // Display del timer
        lblTimer = new JLabel("25:00");
        lblTimer.setFont(new Font("SansSerif", Font.BOLD, 72));
        lblTimer.setForeground(MainFrame.COLOR_FOCUS);
        lblTimer.setAlignmentX(Component.CENTER_ALIGNMENT);
        lblTimer.setBorder(new EmptyBorder(20, 0, 8, 0));

        // Círculo decorativo detrás del timer (efecto visual)
        JPanel timerCircle = new JPanel() {
            @Override protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                int size = Math.min(getWidth(), getHeight()) - 20;
                int x = (getWidth() - size) / 2;
                int y = (getHeight() - size) / 2;
                g2.setColor(new Color(245, 158, 11, 15));
                g2.fillOval(x, y, size, size);
                g2.setColor(new Color(245, 158, 11, 40));
                g2.setStroke(new BasicStroke(3));
                g2.drawOval(x, y, size, size);
                g2.dispose();
            }
        };
        timerCircle.setBackground(MainFrame.BG_CARD);
        timerCircle.setLayout(new GridBagLayout());
        timerCircle.setPreferredSize(new Dimension(220, 220));
        timerCircle.setMaximumSize(new Dimension(220, 220));
        timerCircle.add(lblTimer);
        timerCircle.setAlignmentX(Component.CENTER_ALIGNMENT);

        // Status
        lblStatus = new JLabel("Listo para comenzar");
        lblStatus.setFont(MainFrame.FONT_BODY);
        lblStatus.setForeground(MainFrame.TEXT_SECONDARY);
        lblStatus.setAlignmentX(Component.CENTER_ALIGNMENT);

        // Configuración de duración
        JPanel configPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 8, 0));
        configPanel.setBackground(MainFrame.BG_CARD);
        configPanel.setBorder(new EmptyBorder(16, 0, 16, 0));

        JLabel durLabel = new JLabel("Duración (min):");
        durLabel.setFont(MainFrame.FONT_BOLD);
        durLabel.setForeground(MainFrame.TEXT_PRIMARY);

        SpinnerNumberModel spinModel = new SpinnerNumberModel(25, 1, 120, 5);
        spinnerMinutes = new JSpinner(spinModel);
        spinnerMinutes.setPreferredSize(new Dimension(80, 34));
        spinnerMinutes.setFont(MainFrame.FONT_BOLD);
        spinnerMinutes.addChangeListener(e -> {
            if (!controller.isRunning() && !controller.isPaused()) {
                int mins = (Integer) spinnerMinutes.getValue();
                updateTimerDisplay(mins * 60);
            }
        });

        configPanel.add(durLabel);
        configPanel.add(spinnerMinutes);

        // Botones
        JPanel btns = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 0));
        btns.setBackground(MainFrame.BG_CARD);

        btnStart = TaskPanel.createButton("Iniciar", MainFrame.COLOR_FOCUS);
        btnPause = TaskPanel.createSmallButton("Pausar", new Color(107, 114, 128));
        btnReset = TaskPanel.createSmallButton("Reiniciar", new Color(239, 68, 68));

        btnStart.setPreferredSize(new Dimension(130, 42));
        btnPause.setPreferredSize(new Dimension(110, 42));
        btnReset.setPreferredSize(new Dimension(110, 42));

        btnPause.setEnabled(false);

        btnStart.addActionListener(e -> {
            int mins = (Integer) spinnerMinutes.getValue();
            controller.startSession(mins);
        });
        btnPause.addActionListener(e -> controller.pauseSession());
        btnReset.addActionListener(e -> controller.resetSession());

        btns.add(btnStart);
        btns.add(btnPause);
        btns.add(btnReset);

        // Stats del día
        JPanel statsRow = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 0));
        statsRow.setBackground(MainFrame.BG_CARD);
        statsRow.setBorder(new EmptyBorder(16, 0, 0, 0));

        lblTotalMin     = buildMiniStat("0", "min hoy");
        lblSessionCount = buildMiniStat("0", "sesiones");
        statsRow.add(lblTotalMin);
        statsRow.add(new JSeparator(SwingConstants.VERTICAL) {{ setPreferredSize(new Dimension(1, 36)); }});
        statsRow.add(lblSessionCount);

        card.add(sectionTitle);
        card.add(timerCircle);
        card.add(lblStatus);
        card.add(configPanel);
        card.add(btns);
        card.add(statsRow);

        return card;
    }

    // Historial del día
    private JPanel buildHistoryCard() {
        JPanel card = new HabitPanel.RoundedPanel(14, MainFrame.BG_CARD);
        card.setLayout(new BorderLayout());
        card.setBorder(new EmptyBorder(24, 24, 24, 24));

        JLabel title = new JLabel("Sesiones de Hoy");
        title.setFont(MainFrame.FONT_SUBTITLE);
        title.setForeground(MainFrame.TEXT_PRIMARY);
        title.setBorder(new EmptyBorder(0, 0, 16, 0));

        sessionsContainer = new JPanel();
        sessionsContainer.setLayout(new BoxLayout(sessionsContainer, BoxLayout.Y_AXIS));
        sessionsContainer.setBackground(MainFrame.BG_CARD);

        JScrollPane scroll = new JScrollPane(sessionsContainer);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.getViewport().setBackground(MainFrame.BG_CARD);

        card.add(title,  BorderLayout.NORTH);
        card.add(scroll, BorderLayout.CENTER);
        return card;
    }

    // Métodos llamados por el controlador
    public void updateTimerDisplay(int secondsRemaining) {
        int min = secondsRemaining / 60;
        int sec = secondsRemaining % 60;
        lblTimer.setText(String.format("%02d:%02d", min, sec));

        // Cambiar color cuando queda poco tiempo
        if (secondsRemaining <= 60) {
            lblTimer.setForeground(new Color(239, 68, 68));
        } else if (secondsRemaining <= 300) {
            lblTimer.setForeground(new Color(245, 158, 11));
        } else {
            lblTimer.setForeground(MainFrame.COLOR_FOCUS);
        }
        lblStatus.setText("En progreso...");
        lblStatus.setForeground(MainFrame.COLOR_FOCUS);
    }

    public void resetDisplay() {
        int mins = (Integer) spinnerMinutes.getValue();
        lblTimer.setText(String.format("%02d:00", mins));
        lblTimer.setForeground(MainFrame.COLOR_FOCUS);
        lblStatus.setText("Listo para comenzar");
        lblStatus.setForeground(MainFrame.TEXT_SECONDARY);
    }

    public void setButtonState(boolean running, boolean paused) {
        btnStart.setEnabled(!running || paused);
        btnPause.setEnabled(running && !paused);
        btnReset.setEnabled(running || paused);
        btnStart.setText(paused ? "Reanudar" : "Iniciar");
        spinnerMinutes.setEnabled(!running && !paused);
    }

    public void displaySessions(List<FocusSession> sessions) {
        sessionsContainer.removeAll();
        if (sessions.isEmpty()) {
            JLabel empty = new JLabel("Sin sesiones hoy. ¡Empieza!");
            empty.setFont(MainFrame.FONT_BODY);
            empty.setForeground(MainFrame.TEXT_MUTED);
            empty.setBorder(new EmptyBorder(16, 0, 0, 0));
            sessionsContainer.add(empty);
        } else {
            for (FocusSession s : sessions) {
                sessionsContainer.add(buildSessionRow(s));
                sessionsContainer.add(Box.createVerticalStrut(8));
            }
        }
        sessionsContainer.revalidate();
        sessionsContainer.repaint();
    }

    public void updateStats(int totalMinutes, int sessionCount) {
        lblTotalMin.setText("<html><center><b>" + totalMinutes + "</b><br><small>min hoy</small></center></html>");
        lblSessionCount.setText("<html><center><b>" + sessionCount + "</b><br><small>sesiones</small></center></html>");
    }

    // Fila de sesión en el historial
    private JPanel buildSessionRow(FocusSession session) {
        JPanel row = new JPanel(new BorderLayout(8, 0));
        row.setBackground(new Color(249, 250, 251));
        row.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(MainFrame.BORDER_LIGHT, 1),
                new EmptyBorder(10, 14, 10, 14)
        ));
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 56));

        // Ícono de estado
        JLabel iconLabel = new JLabel(session.isCompleted() ? "✓" : "—");
        iconLabel.setFont(new Font("SansSerif", Font.BOLD, 16));
        iconLabel.setForeground(session.isCompleted() ? MainFrame.COLOR_HABITS : MainFrame.TEXT_MUTED);
        iconLabel.setPreferredSize(new Dimension(24, 24));

        // Info
        JPanel info = new JPanel();
        info.setLayout(new BoxLayout(info, BoxLayout.Y_AXIS));
        info.setBackground(new Color(249, 250, 251));

        JLabel durLabel = new JLabel(session.getDurationMinutes() + " minutos");
        durLabel.setFont(MainFrame.FONT_BOLD);
        durLabel.setForeground(MainFrame.TEXT_PRIMARY);

        String timeStr = session.getStartTime() != null
                ? session.getStartTime().format(TIME_FMT) + (session.getEndTime() != null ? " - " + session.getEndTime().format(TIME_FMT) : "")
                : session.getSessionDate() != null ? session.getSessionDate().toString() : "";
        JLabel timeLabel = new JLabel(timeStr);
        timeLabel.setFont(MainFrame.FONT_SMALL);
        timeLabel.setForeground(MainFrame.TEXT_MUTED);

        info.add(durLabel);
        info.add(timeLabel);

        // Botón eliminar
        JButton btnDel = new JButton("×");
        btnDel.setFont(new Font("SansSerif", Font.BOLD, 16));
        btnDel.setForeground(MainFrame.TEXT_MUTED);
        btnDel.setBorderPainted(false);
        btnDel.setContentAreaFilled(false);
        btnDel.setFocusPainted(false);
        btnDel.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btnDel.addActionListener(e -> controller.deleteSession(session.getId()));

        row.add(iconLabel, BorderLayout.WEST);
        row.add(info,      BorderLayout.CENTER);
        row.add(btnDel,    BorderLayout.EAST);
        return row;
    }

    // Mini stat widget
    private JLabel buildMiniStat(String value, String label) {
        JLabel l = new JLabel("<html><center><b>" + value + "</b><br><small>" + label + "</small></center></html>");
        l.setFont(new Font("SansSerif", Font.PLAIN, 13));
        l.setForeground(MainFrame.TEXT_PRIMARY);
        l.setHorizontalAlignment(SwingConstants.CENTER);
        l.setPreferredSize(new Dimension(80, 44));
        return l;
    }
}
