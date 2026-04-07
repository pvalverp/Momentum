package momentum.service;

import momentum.model.Task;
import java.util.List;

/**
 * Interfaz del servicio del Componente de Tareas.
 * Define el contrato de operaciones de negocio sobre tareas.
 */
public interface ITaskService {
    List<Task> getAllTasks();
    Task getTaskById(int id);
    boolean createTask(Task task);
    boolean updateTask(Task task);
    boolean deleteTask(int id);
    boolean markAsCompleted(int id);
    boolean markAsIncomplete(int id);
    List<Task> filterTasks(Boolean completed, Task.Priority priority, String searchText);
    List<Task> getCompletedToday();
}
