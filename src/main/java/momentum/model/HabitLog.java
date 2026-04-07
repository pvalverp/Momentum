package momentum.model;

import java.time.LocalDate;

/**
 * Modelo del registro diario de cumplimiento de un hábito.
 * Pertenece al Componente de Hábitos.
 */
public class HabitLog {

    private int       id;
    private int       habitId;
    private LocalDate logDate;
    private boolean   completed;

    // Constructores
    public HabitLog() {}

    public HabitLog(int habitId, LocalDate logDate, boolean completed) {
        this.habitId   = habitId;
        this.logDate   = logDate;
        this.completed = completed;
    }

    // Getters y Setters
    public int getId()                         { return id; }
    public void setId(int id)                  { this.id = id; }

    public int getHabitId()                    { return habitId; }
    public void setHabitId(int habitId)        { this.habitId = habitId; }

    public LocalDate getLogDate()              { return logDate; }
    public void setLogDate(LocalDate logDate)  { this.logDate = logDate; }

    public boolean isCompleted()               { return completed; }
    public void setCompleted(boolean completed){ this.completed = completed; }

    @Override
    public String toString() {
        return "HabitLog{habitId=" + habitId + ", date=" + logDate + ", completed=" + completed + "}";
    }
}
