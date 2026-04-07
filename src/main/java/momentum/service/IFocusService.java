package momentum.service;

import momentum.model.FocusSession;
import java.util.List;

/**
 * Interfaz del servicio del Componente de Enfoque.
 * Define el contrato de operaciones de negocio sobre sesiones de concentración.
 */
public interface IFocusService {
    List<FocusSession> getAllSessions();
    List<FocusSession> getTodaySessions();
    boolean saveSession(FocusSession session);
    boolean updateSession(FocusSession session);
    boolean deleteSession(int id);
    int getTotalMinutesToday();
    int getCompletedSessionsCount(java.time.LocalDate date);
}
