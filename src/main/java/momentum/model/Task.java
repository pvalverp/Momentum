package momentum.model;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Modelo del Componente de Tareas.
 * Representa una tarea con prioridad, categoría, fecha límite y estado.
 */
public class Task {

    private int           id;
    private String        title;
    private String        description;
    private Priority      priority;
    private String        category;
    private LocalDate     dueDate;
    private boolean       completed;
    private LocalDateTime createdAt;

    // Enum de prioridad
    public enum Priority {
        ALTA("Alta"),
        MEDIA("Media"),
        BAJA("Baja");

        private final String label;

        Priority(String label) { this.label = label; }

        public String getLabel() { return label; }

        @Override
        public String toString() { return label; }

        public static Priority fromString(String value) {
            for (Priority p : values()) {
                if (p.name().equalsIgnoreCase(value) || p.label.equalsIgnoreCase(value)) {
                    return p;
                }
            }
            return MEDIA;
        }
    }

    // Constructores
    public Task() {}

    public Task(String title, String description, Priority priority,
                String category, LocalDate dueDate) {
        this.title       = title;
        this.description = description;
        this.priority    = priority;
        this.category    = category;
        this.dueDate     = dueDate;
        this.completed   = false;
    }

    // Getters y Setters
    public int getId()                          { return id; }
    public void setId(int id)                   { this.id = id; }

    public String getTitle()                    { return title; }
    public void setTitle(String title)          { this.title = title; }

    public String getDescription()              { return description; }
    public void setDescription(String d)        { this.description = d; }

    public Priority getPriority()               { return priority; }
    public void setPriority(Priority priority)  { this.priority = priority; }

    public String getCategory()                 { return category; }
    public void setCategory(String category)    { this.category = category; }

    public LocalDate getDueDate()               { return dueDate; }
    public void setDueDate(LocalDate dueDate)   { this.dueDate = dueDate; }

    public boolean isCompleted()                { return completed; }
    public void setCompleted(boolean completed) { this.completed = completed; }

    public LocalDateTime getCreatedAt()             { return createdAt; }
    public void setCreatedAt(LocalDateTime c)        { this.createdAt = c; }

    @Override
    public String toString() {
        return "Task{id=" + id + ", title='" + title + "', priority=" + priority
                + ", completed=" + completed + "}";
    }
}
