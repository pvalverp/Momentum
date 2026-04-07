package momentum;

import com.formdev.flatlaf.FlatLightLaf;
import momentum.controller.FocusController;
import momentum.controller.HabitController;
import momentum.controller.TaskController;
import momentum.repository.FocusSessionRepository;
import momentum.repository.HabitLogRepository;
import momentum.repository.HabitRepository;
import momentum.repository.TaskRepository;
import momentum.service.FocusService;
import momentum.service.HabitService;
import momentum.service.TaskService;
import momentum.util.DatabaseConnection;
import momentum.view.MainFrame;

import javax.swing.*;
import java.awt.*;
import java.sql.SQLException;

/**
 * Punto de entrada del sistema Momentum.
 * Inicializa el Look & Feel, verifica la conexión a la base de datos,
 * ensambla el grafo de dependencias (repositorios → servicios → controladores → vistas)
 * y lanza la ventana principal.
 *
 * Estrategia de composición:
 *   Repositorios   acceso a datos via JDBC/MySQL
 *   Servicios      lógica de negocio (implementan interfaces)
 *   Controladores  coordinación Vista ↔ Modelo
 *   Vistas         Swing (JFrame / JPanels)
 */
public class Main {

    public static void main(String[] args) {
        try {
            FlatLightLaf.setup();
            UIManager.put("Button.arc",                  10);
            UIManager.put("Component.arc",               8);
            UIManager.put("TextComponent.arc",           6);
            UIManager.put("ScrollBar.showButtons",       false);
            UIManager.put("ScrollBar.thumbArc",          999);
            UIManager.put("TabbedPane.showTabSeparators", true);
            UIManager.put("Table.alternateRowColor",     new Color(249, 250, 251));
            UIManager.put("Table.rowHeight",             42);
        } catch (Exception e) {
            System.err.println("FlatLaf no disponible, usando L&F del sistema.");
        }

        SwingUtilities.invokeLater(() -> {
            if (!checkDatabaseConnection()) {
                showDbErrorDialog();
                return;
            }

            // 4. Construir capas (repositorio → servicio → controlador)
            TaskRepository         taskRepo     = new TaskRepository();
            HabitRepository        habitRepo    = new HabitRepository();
            HabitLogRepository     habitLogRepo = new HabitLogRepository();
            FocusSessionRepository focusRepo    = new FocusSessionRepository();

            TaskService  taskService  = new TaskService(taskRepo);
            HabitService habitService = new HabitService(habitRepo, habitLogRepo);
            FocusService focusService = new FocusService(focusRepo);

            TaskController  taskCtrl  = new TaskController(taskService);
            HabitController habitCtrl = new HabitController(habitService);
            FocusController focusCtrl = new FocusController(focusService);

            // 5. Lanzar MainFrame
            MainFrame frame = new MainFrame(taskCtrl, habitCtrl, focusCtrl);
            frame.loadInitialData();
            frame.setVisible(true);
        });
    }

    // Verificación de conexión a base de datos
    private static boolean checkDatabaseConnection() {
        try {
            DatabaseConnection.getConnection();
            return DatabaseConnection.isConnected();
        } catch (SQLException e) {
            System.err.println("Error de conexión: " + e.getMessage());
            return false;
        }
    }

    // Diálogo de error de conexión
    private static void showDbErrorDialog() {
        JPanel panel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 6, 6, 6);
        gbc.fill   = GridBagConstraints.HORIZONTAL;

        JLabel msg = new JLabel("<html><b>No se pudo conectar a MySQL.</b><br>" +
                "Verifica que el servidor esté corriendo y que la base de datos<br>" +
                "<i>momentum_db</i> exista. Edita <code>src/main/resources/db.properties</code><br>" +
                "con tus credenciales correctas.</html>");
        msg.setFont(new Font("SansSerif", Font.PLAIN, 13));

        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 2;
        panel.add(msg, gbc);

        gbc.gridy = 1; gbc.gridwidth = 1; gbc.weightx = 0;
        panel.add(new JLabel("Host/Base de datos:"), gbc);
        gbc.gridx = 1; gbc.weightx = 1;
        JTextField tfUrl = new JTextField("localhost:3306/momentum_db", 28);
        panel.add(tfUrl, gbc);

        gbc.gridx = 0; gbc.gridy = 2; gbc.weightx = 0;
        panel.add(new JLabel("Usuario:"), gbc);
        gbc.gridx = 1;
        JTextField tfUser = new JTextField("root", 20);
        panel.add(tfUser, gbc);

        gbc.gridx = 0; gbc.gridy = 3;
        panel.add(new JLabel("Contraseña:"), gbc);
        gbc.gridx = 1;
        JPasswordField tfPass = new JPasswordField(20);
        panel.add(tfPass, gbc);

        int res = JOptionPane.showConfirmDialog(null, panel,
                "Momentum — Configurar conexión",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.ERROR_MESSAGE);

        if (res == JOptionPane.OK_OPTION) {
            String urlInput = tfUrl.getText().trim();
            String jdbcUrl  = "jdbc:mysql://" + urlInput +
                    "?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true&useUnicode=true&characterEncoding=UTF-8";
            DatabaseConnection.configure(jdbcUrl, tfUser.getText().trim(), new String(tfPass.getPassword()));
            // Reintentar
            if (checkDatabaseConnection()) {
                // Si conectó, relanzar la app
                main(new String[]{});
            } else {
                JOptionPane.showMessageDialog(null,
                        "No se pudo conectar. Verifica los datos e intenta nuevamente.",
                        "Error de conexión", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
}
