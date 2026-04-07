package momentum.service;

import momentum.model.FocusSession;
import momentum.repository.FocusSessionRepository;

import java.time.LocalDate;
import java.util.List;

/**
 * Implementación del servicio del Componente de Enfoque.
 * Gestiona la lógica de negocio de las sesiones de concentración.
 */
public class FocusService implements IFocusService {

    private final FocusSessionRepository focusRepository;

    public FocusService(FocusSessionRepository focusRepository) {
        this.focusRepository = focusRepository;
    }

    @Override
    public List<FocusSession> getAllSessions() {
        return focusRepository.findAll();
    }

    @Override
    public List<FocusSession> getTodaySessions() {
        return focusRepository.findToday();
    }

    @Override
    public boolean saveSession(FocusSession session) {
        if (session.getDurationMinutes() <= 0) return false;
        return focusRepository.save(session);
    }

    @Override
    public boolean updateSession(FocusSession session) {
        if (session.getId() <= 0) return false;
        return focusRepository.update(session);
    }

    @Override
    public boolean deleteSession(int id) {
        return focusRepository.delete(id);
    }

    @Override
    public int getTotalMinutesToday() {
        return focusRepository.findToday().stream()
                .filter(FocusSession::isCompleted)
                .mapToInt(FocusSession::getDurationMinutes)
                .sum();
    }

    @Override
    public int getCompletedSessionsCount(LocalDate date) {
        if (date.equals(LocalDate.now())) {
            return (int) focusRepository.findToday().stream()
                    .filter(FocusSession::isCompleted)
                    .count();
        }
        return 0;
    }
}
