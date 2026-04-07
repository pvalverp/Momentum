package momentum.repository;

import momentum.model.Task;
import momentum.util.DatabaseConnection;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Repositorio del Componente de Tareas.
 * Gestiona la persistencia de Task mediante JDBC y MySQL.
 */
public class TaskRepository {

    // READ - Obtener todas las tareas
    public List<Task> findAll() {
        List<Task> tasks = new ArrayList<>();
        String sql = "SELECT * FROM tasks ORDER BY completed ASC, priority ASC, due_date ASC";
        try (PreparedStatement ps = DatabaseConnection.getConnection().prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                tasks.add(mapRow(rs));
            }
        } catch (SQLException e) {
            System.err.println("Error findAll tasks: " + e.getMessage());
        }
        return tasks;
    }

    // READ - Obtener por ID
    public Task findById(int id) {
        String sql = "SELECT * FROM tasks WHERE id = ?";
        try (PreparedStatement ps = DatabaseConnection.getConnection().prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return mapRow(rs);
            }
        } catch (SQLException e) {
            System.err.println("Error findById task: " + e.getMessage());
        }
        return null;
    }

    // CREATE - Insertar nueva tarea
    public boolean save(Task task) {
        String sql = "INSERT INTO tasks (title, description, priority, category, due_date, completed) VALUES (?,?,?,?,?,?)";
        try (PreparedStatement ps = DatabaseConnection.getConnection().prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, task.getTitle());
            ps.setString(2, task.getDescription());
            ps.setString(3, task.getPriority().name());
            ps.setString(4, task.getCategory());
            if (task.getDueDate() != null) {
                ps.setDate(5, Date.valueOf(task.getDueDate()));
            } else {
                ps.setNull(5, Types.DATE);
            }
            ps.setBoolean(6, task.isCompleted());
            int rows = ps.executeUpdate();
            if (rows > 0) {
                try (ResultSet gk = ps.getGeneratedKeys()) {
                    if (gk.next()) task.setId(gk.getInt(1));
                }
                return true;
            }
        } catch (SQLException e) {
            System.err.println("Error save task: " + e.getMessage());
        }
        return false;
    }

    // UPDATE - Actualizar tarea existente
    public boolean update(Task task) {
        String sql = "UPDATE tasks SET title=?, description=?, priority=?, category=?, due_date=?, completed=? WHERE id=?";
        try (PreparedStatement ps = DatabaseConnection.getConnection().prepareStatement(sql)) {
            ps.setString(1, task.getTitle());
            ps.setString(2, task.getDescription());
            ps.setString(3, task.getPriority().name());
            ps.setString(4, task.getCategory());
            if (task.getDueDate() != null) {
                ps.setDate(5, Date.valueOf(task.getDueDate()));
            } else {
                ps.setNull(5, Types.DATE);
            }
            ps.setBoolean(6, task.isCompleted());
            ps.setInt(7, task.getId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error update task: " + e.getMessage());
        }
        return false;
    }

    // DELETE - Eliminar tarea
    public boolean delete(int id) {
        String sql = "DELETE FROM tasks WHERE id = ?";
        try (PreparedStatement ps = DatabaseConnection.getConnection().prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error delete task: " + e.getMessage());
        }
        return false;
    }

    // MARK AS COMPLETED
    public boolean markCompleted(int id, boolean completed) {
        String sql = "UPDATE tasks SET completed = ? WHERE id = ?";
        try (PreparedStatement ps = DatabaseConnection.getConnection().prepareStatement(sql)) {
            ps.setBoolean(1, completed);
            ps.setInt(2, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error markCompleted: " + e.getMessage());
        }
        return false;
    }

    // FILTER - Filtrar por estado, prioridad y texto
    public List<Task> findByFilter(Boolean completed, Task.Priority priority, String searchText) {
        List<Task> tasks = new ArrayList<>();
        StringBuilder sql = new StringBuilder("SELECT * FROM tasks WHERE 1=1");
        List<Object> params = new ArrayList<>();

        if (completed != null) {
            sql.append(" AND completed = ?");
            params.add(completed);
        }
        if (priority != null) {
            sql.append(" AND priority = ?");
            params.add(priority.name());
        }
        if (searchText != null && !searchText.isBlank()) {
            sql.append(" AND (title LIKE ? OR description LIKE ? OR category LIKE ?)");
            String like = "%" + searchText.trim() + "%";
            params.add(like);
            params.add(like);
            params.add(like);
        }
        sql.append(" ORDER BY completed ASC, priority ASC, due_date ASC");

        try (PreparedStatement ps = DatabaseConnection.getConnection().prepareStatement(sql.toString())) {
            for (int i = 0; i < params.size(); i++) {
                Object p = params.get(i);
                if (p instanceof Boolean b) ps.setBoolean(i + 1, b);
                else ps.setString(i + 1, (String) p);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) tasks.add(mapRow(rs));
            }
        } catch (SQLException e) {
            System.err.println("Error findByFilter: " + e.getMessage());
        }
        return tasks;
    }

    // Tareas completadas hoy (para reporte diario)
    public List<Task> findCompletedToday() {
        List<Task> tasks = new ArrayList<>();
        String sql = "SELECT * FROM tasks WHERE completed = TRUE AND DATE(created_at) = CURDATE() ORDER BY title";
        try (PreparedStatement ps = DatabaseConnection.getConnection().prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) tasks.add(mapRow(rs));
        } catch (SQLException e) {
            System.err.println("Error findCompletedToday: " + e.getMessage());
        }
        return tasks;
    }

    // Mapeo de ResultSet -> Task
    private Task mapRow(ResultSet rs) throws SQLException {
        Task t = new Task();
        t.setId(rs.getInt("id"));
        t.setTitle(rs.getString("title"));
        t.setDescription(rs.getString("description"));
        t.setPriority(Task.Priority.fromString(rs.getString("priority")));
        t.setCategory(rs.getString("category"));
        Date d = rs.getDate("due_date");
        if (d != null) t.setDueDate(d.toLocalDate());
        t.setCompleted(rs.getBoolean("completed"));
        Timestamp ts = rs.getTimestamp("created_at");
        if (ts != null) t.setCreatedAt(ts.toLocalDateTime());
        return t;
    }
}
