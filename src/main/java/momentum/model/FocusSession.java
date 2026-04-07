package momentum.model;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Modelo del Componente de Enfoque.
 * Representa una sesión de concentración (estilo Pomodoro).
 */
public class FocusSession {

    private int           id;
    private int           durationMinutes;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private boolean       completed;
    private String        notes;
    private LocalDate     sessionDate;

    // Constructores
    public FocusSession() {}

    public FocusSession(int durationMinutes) {
        this.durationMinutes = durationMinutes;
        this.completed       = false;
        this.sessionDate     = LocalDate.now();
    }

    // Getters y Setters
    public int getId()                              { return id; }
    public void setId(int id)                       { this.id = id; }

    public int getDurationMinutes()                 { return durationMinutes; }
    public void setDurationMinutes(int m)           { this.durationMinutes = m; }

    public LocalDateTime getStartTime()             { return startTime; }
    public void setStartTime(LocalDateTime t)       { this.startTime = t; }

    public LocalDateTime getEndTime()               { return endTime; }
    public void setEndTime(LocalDateTime t)         { this.endTime = t; }

    public boolean isCompleted()                    { return completed; }
    public void setCompleted(boolean completed)     { this.completed = completed; }

    public String getNotes()                        { return notes; }
    public void setNotes(String notes)              { this.notes = notes; }

    public LocalDate getSessionDate()               { return sessionDate; }
    public void setSessionDate(LocalDate d)         { this.sessionDate = d; }

    @Override
    public String toString() {
        return "FocusSession{id=" + id + ", duration=" + durationMinutes
                + "min, completed=" + completed + "}";
    }
}
