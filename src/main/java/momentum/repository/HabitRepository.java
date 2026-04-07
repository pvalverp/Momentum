package momentum.repository;

import momentum.model.Habit;
import momentum.util.DatabaseConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Repositorio del Componente de Hábitos.
 * Gestiona la persistencia de Habit mediante JDBC y MySQL.
 */
public class HabitRepository {

    public List<Habit> findAll() {
        List<Habit> list = new ArrayList<>();
        String sql = "SELECT * FROM habits ORDER BY active DESC, name ASC";
        try (PreparedStatement ps = DatabaseConnection.getConnection().prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) list.add(mapRow(rs));
        } catch (SQLException e) {
            System.err.println("Error findAll habits: " + e.getMessage());
        }
        return list;
    }

    public List<Habit> findActive() {
        List<Habit> list = new ArrayList<>();
        String sql = "SELECT * FROM habits WHERE active = TRUE ORDER BY name ASC";
        try (PreparedStatement ps = DatabaseConnection.getConnection().prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) list.add(mapRow(rs));
        } catch (SQLException e) {
            System.err.println("Error findActive habits: " + e.getMessage());
        }
        return list;
    }

    public Habit findById(int id) {
        String sql = "SELECT * FROM habits WHERE id = ?";
        try (PreparedStatement ps = DatabaseConnection.getConnection().prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return mapRow(rs);
            }
        } catch (SQLException e) {
            System.err.println("Error findById habit: " + e.getMessage());
        }
        return null;
    }

    public boolean save(Habit habit) {
        String sql = "INSERT INTO habits (name, description, active) VALUES (?,?,?)";
        try (PreparedStatement ps = DatabaseConnection.getConnection().prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, habit.getName());
            ps.setString(2, habit.getDescription());
            ps.setBoolean(3, habit.isActive());
            int rows = ps.executeUpdate();
            if (rows > 0) {
                try (ResultSet gk = ps.getGeneratedKeys()) {
                    if (gk.next()) habit.setId(gk.getInt(1));
                }
                return true;
            }
        } catch (SQLException e) {
            System.err.println("Error save habit: " + e.getMessage());
        }
        return false;
    }

    public boolean update(Habit habit) {
        String sql = "UPDATE habits SET name=?, description=?, active=? WHERE id=?";
        try (PreparedStatement ps = DatabaseConnection.getConnection().prepareStatement(sql)) {
            ps.setString(1, habit.getName());
            ps.setString(2, habit.getDescription());
            ps.setBoolean(3, habit.isActive());
            ps.setInt(4, habit.getId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error update habit: " + e.getMessage());
        }
        return false;
    }

    public boolean delete(int id) {
        String sql = "DELETE FROM habits WHERE id = ?";
        try (PreparedStatement ps = DatabaseConnection.getConnection().prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error delete habit: " + e.getMessage());
        }
        return false;
    }

    private Habit mapRow(ResultSet rs) throws SQLException {
        Habit h = new Habit();
        h.setId(rs.getInt("id"));
        h.setName(rs.getString("name"));
        h.setDescription(rs.getString("description"));
        h.setActive(rs.getBoolean("active"));
        Timestamp ts = rs.getTimestamp("created_at");
        if (ts != null) h.setCreatedAt(ts.toLocalDateTime());
        return h;
    }
}
