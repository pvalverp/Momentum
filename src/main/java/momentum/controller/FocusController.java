package momentum.controller;

import momentum.model.FocusSession;
import momentum.service.IFocusService;
import momentum.view.FocusPanel;

import javax.swing.*;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Controlador del Componente de Enfoque.
 * Coordina la lógica del temporizador entre FocusPanel (Vista) y FocusService (Modelo).
 */
public class FocusController {

    private final IFocusService focusService;
    private FocusPanel focusPanel;

    // Estado del temporizador
    private Timer        swingTimer;
    private int          secondsRemaining;
    private int          totalSeconds;
    private boolean      running;
    private boolean      paused;
    private FocusSession currentSession;

    public FocusController(IFocusService focusService) {
        this.focusService = focusService;
    }

    public void setFocusPanel(FocusPanel focusPanel) {
        this.focusPanel = focusPanel;
    }

    // Control del temporizador

    public void startSession(int durationMinutes) {
        if (running && !paused) return;

        if (!paused) {
            // Nueva sesión
            totalSeconds     = durationMinutes * 60;
            secondsRemaining = totalSeconds;
            currentSession   = new FocusSession(durationMinutes);
            currentSession.setStartTime(LocalDateTime.now());
        }

        running = true;
        paused  = false;
        focusPanel.setButtonState(true, false);

        swingTimer = new Timer(1000, e -> tick());
        swingTimer.start();
    }

    private void tick() {
        if (secondsRemaining > 0) {
            secondsRemaining--;
            focusPanel.updateTimerDisplay(secondsRemaining);
        } else {
            completeSession();
        }
    }

    public void pauseSession() {
        if (swingTimer != null && running) {
            swingTimer.stop();
            running = false;
            paused  = true;
            focusPanel.setButtonState(false, true);
        }
    }

    public void resetSession() {
        if (swingTimer != null) swingTimer.stop();
        running          = false;
        paused           = false;
        secondsRemaining = 0;
        currentSession   = null;
        focusPanel.resetDisplay();
        focusPanel.setButtonState(false, false);
    }

    private void completeSession() {
        if (swingTimer != null) swingTimer.stop();
        running = false;
        paused  = false;

        currentSession.setEndTime(LocalDateTime.now());
        currentSession.setCompleted(true);
        focusService.saveSession(currentSession);

        focusPanel.resetDisplay();
        focusPanel.setButtonState(false, false);
        loadSessions();

        JOptionPane.showMessageDialog(
                focusPanel,
                "¡Sesión de enfoque completada! +" + currentSession.getDurationMinutes() + " minutos registrados.",
                "Sesión completada",
                JOptionPane.INFORMATION_MESSAGE
        );
        currentSession = null;
    }

    public boolean isRunning() { return running; }
    public boolean isPaused()  { return paused; }

    // Acceso al servicio (para uso del ReportPanel)
    public IFocusService getService() { return focusService; }

    // Historial de sesiones

    public void loadSessions() {
        List<FocusSession> sessions = focusService.getTodaySessions();
        focusPanel.displaySessions(sessions);
        focusPanel.updateStats(
                focusService.getTotalMinutesToday(),
                focusService.getCompletedSessionsCount(java.time.LocalDate.now())
        );
    }

    public void deleteSession(int id) {
        int confirm = JOptionPane.showConfirmDialog(
                focusPanel,
                "¿Eliminar esta sesión del historial?",
                "Confirmar",
                JOptionPane.YES_NO_OPTION
        );
        if (confirm == JOptionPane.YES_OPTION) {
            focusService.deleteSession(id);
            loadSessions();
        }
    }
}
