package momentum.model;

import java.time.LocalDateTime;

/**
 * Modelo del Componente de Hábitos.
 * Representa un hábito que el usuario desea cultivar diariamente.
 */
public class Habit {

    private int           id;
    private String        name;
    private String        description;
    private boolean       active;
    private LocalDateTime createdAt;

    // Campos calculados (no persistidos directamente)
    private boolean completedToday;
    private double  weeklyPercentage;

    // Constructores
    public Habit() {}

    public Habit(String name, String description) {
        this.name        = name;
        this.description = description;
        this.active      = true;
    }

    // Getters y Setters
    public int getId()                           { return id; }
    public void setId(int id)                    { this.id = id; }

    public String getName()                      { return name; }
    public void setName(String name)             { this.name = name; }

    public String getDescription()               { return description; }
    public void setDescription(String d)         { this.description = d; }

    public boolean isActive()                    { return active; }
    public void setActive(boolean active)        { this.active = active; }

    public LocalDateTime getCreatedAt()          { return createdAt; }
    public void setCreatedAt(LocalDateTime c)    { this.createdAt = c; }

    public boolean isCompletedToday()            { return completedToday; }
    public void setCompletedToday(boolean b)     { this.completedToday = b; }

    public double getWeeklyPercentage()          { return weeklyPercentage; }
    public void setWeeklyPercentage(double pct)  { this.weeklyPercentage = pct; }

    @Override
    public String toString() {
        return "Habit{id=" + id + ", name='" + name + "', active=" + active + "}";
    }
}
