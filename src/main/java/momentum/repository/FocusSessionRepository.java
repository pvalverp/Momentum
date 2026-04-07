package momentum.repository;

import momentum.model.FocusSession;
import momentum.util.DatabaseConnection;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Repositorio del Componente de Enfoque.
 * Gestiona la persistencia de FocusSession mediante JDBC y MySQL.
 */
public class FocusSessionRepository {

    public List<FocusSession> findAll() {
        List<FocusSession> list = new ArrayList<>();
        String sql = "SELECT * FROM focus_sessions ORDER BY session_date DESC, start_time DESC";
        try (PreparedStatement ps = DatabaseConnection.getConnection().prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) list.add(mapRow(rs));
        } catch (SQLException e) {
            System.err.println("Error findAll focus: " + e.getMessage());
        }
        return list;
    }

    public boolean save(FocusSession session) {
        String sql = "INSERT INTO focus_sessions (duration_minutes, start_time, end_time, completed, notes, session_date) " +
                     "VALUES (?,?,?,?,?,?)";
        try (PreparedStatement ps = DatabaseConnection.getConnection().prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, session.getDurationMinutes());
            if (session.getStartTime() != null)
                ps.setTimestamp(2, Timestamp.valueOf(session.getStartTime()));
            else ps.setNull(2, Types.TIMESTAMP);
            if (session.getEndTime() != null)
                ps.setTimestamp(3, Timestamp.valueOf(session.getEndTime()));
            else ps.setNull(3, Types.TIMESTAMP);
            ps.setBoolean(4, session.isCompleted());
            ps.setString(5, session.getNotes());
            if (session.getSessionDate() != null)
                ps.setDate(6, Date.valueOf(session.getSessionDate()));
            else
                ps.setDate(6, Date.valueOf(LocalDate.now()));
            int rows = ps.executeUpdate();
            if (rows > 0) {
                try (ResultSet gk = ps.getGeneratedKeys()) {
                    if (gk.next()) session.setId(gk.getInt(1));
                }
                return true;
            }
        } catch (SQLException e) {
            System.err.println("Error save focus: " + e.getMessage());
        }
        return false;
    }

    public boolean update(FocusSession session) {
        String sql = "UPDATE focus_sessions SET duration_minutes=?, start_time=?, end_time=?, completed=?, notes=? WHERE id=?";
        try (PreparedStatement ps = DatabaseConnection.getConnection().prepareStatement(sql)) {
            ps.setInt(1, session.getDurationMinutes());
            if (session.getStartTime() != null)
                ps.setTimestamp(2, Timestamp.valueOf(session.getStartTime()));
            else ps.setNull(2, Types.TIMESTAMP);
            if (session.getEndTime() != null)
                ps.setTimestamp(3, Timestamp.valueOf(session.getEndTime()));
            else ps.setNull(3, Types.TIMESTAMP);
            ps.setBoolean(4, session.isCompleted());
            ps.setString(5, session.getNotes());
            ps.setInt(6, session.getId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error update focus: " + e.getMessage());
        }
        return false;
    }

    public boolean delete(int id) {
        String sql = "DELETE FROM focus_sessions WHERE id = ?";
        try (PreparedStatement ps = DatabaseConnection.getConnection().prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error delete focus: " + e.getMessage());
        }
        return false;
    }

    public List<FocusSession> findToday() {
        List<FocusSession> list = new ArrayList<>();
        String sql = "SELECT * FROM focus_sessions WHERE session_date = CURDATE() ORDER BY start_time DESC";
        try (PreparedStatement ps = DatabaseConnection.getConnection().prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) list.add(mapRow(rs));
        } catch (SQLException e) {
            System.err.println("Error findToday focus: " + e.getMessage());
        }
        return list;
    }

    private FocusSession mapRow(ResultSet rs) throws SQLException {
        FocusSession fs = new FocusSession();
        fs.setId(rs.getInt("id"));
        fs.setDurationMinutes(rs.getInt("duration_minutes"));
        Timestamp st = rs.getTimestamp("start_time");
        if (st != null) fs.setStartTime(st.toLocalDateTime());
        Timestamp et = rs.getTimestamp("end_time");
        if (et != null) fs.setEndTime(et.toLocalDateTime());
        fs.setCompleted(rs.getBoolean("completed"));
        fs.setNotes(rs.getString("notes"));
        Date d = rs.getDate("session_date");
        if (d != null) fs.setSessionDate(d.toLocalDate());
        return fs;
    }
}
