package momentum.repository;

import momentum.model.HabitLog;
import momentum.util.DatabaseConnection;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Repositorio del registro diario de hábitos.
 * Pertenece al Componente de Hábitos.
 */
public class HabitLogRepository {

    /**
     * Verifica si ya existe un registro para un hábito en una fecha.
     */
    public HabitLog findByHabitAndDate(int habitId, LocalDate date) {
        String sql = "SELECT * FROM habit_logs WHERE habit_id = ? AND log_date = ?";
        try (PreparedStatement ps = DatabaseConnection.getConnection().prepareStatement(sql)) {
            ps.setInt(1, habitId);
            ps.setDate(2, Date.valueOf(date));
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return mapRow(rs);
            }
        } catch (SQLException e) {
            System.err.println("Error findByHabitAndDate: " + e.getMessage());
        }
        return null;
    }

    /**
     * Inserta o actualiza el registro del día (UPSERT).
     */
    public boolean upsert(int habitId, LocalDate date, boolean completed) {
        String sql = "INSERT INTO habit_logs (habit_id, log_date, completed) VALUES (?,?,?) " +
                     "ON DUPLICATE KEY UPDATE completed = VALUES(completed)";
        try (PreparedStatement ps = DatabaseConnection.getConnection().prepareStatement(sql)) {
            ps.setInt(1, habitId);
            ps.setDate(2, Date.valueOf(date));
            ps.setBoolean(3, completed);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error upsert habit_log: " + e.getMessage());
        }
        return false;
    }

    /**
     * Registros de la última semana para un hábito (para calcular % semanal).
     */
    public List<HabitLog> findLastWeek(int habitId) {
        List<HabitLog> list = new ArrayList<>();
        String sql = "SELECT * FROM habit_logs WHERE habit_id = ? " +
                     "AND log_date >= DATE_SUB(CURDATE(), INTERVAL 6 DAY) AND log_date <= CURDATE() " +
                     "ORDER BY log_date ASC";
        try (PreparedStatement ps = DatabaseConnection.getConnection().prepareStatement(sql)) {
            ps.setInt(1, habitId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(mapRow(rs));
            }
        } catch (SQLException e) {
            System.err.println("Error findLastWeek: " + e.getMessage());
        }
        return list;
    }

    /**
     * Hábitos completados hoy (para reporte diario).
     */
    public List<Integer> findCompletedHabitIdsToday() {
        List<Integer> ids = new ArrayList<>();
        String sql = "SELECT habit_id FROM habit_logs WHERE log_date = CURDATE() AND completed = TRUE";
        try (PreparedStatement ps = DatabaseConnection.getConnection().prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) ids.add(rs.getInt("habit_id"));
        } catch (SQLException e) {
            System.err.println("Error findCompletedToday: " + e.getMessage());
        }
        return ids;
    }

    private HabitLog mapRow(ResultSet rs) throws SQLException {
        HabitLog hl = new HabitLog();
        hl.setId(rs.getInt("id"));
        hl.setHabitId(rs.getInt("habit_id"));
        Date d = rs.getDate("log_date");
        if (d != null) hl.setLogDate(d.toLocalDate());
        hl.setCompleted(rs.getBoolean("completed"));
        return hl;
    }
}
