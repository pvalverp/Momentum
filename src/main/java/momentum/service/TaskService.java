package momentum.service;

import momentum.model.Task;
import momentum.repository.TaskRepository;

import java.util.List;

/**
 * Implementación del servicio del Componente de Tareas.
 * Contiene la lógica de negocio y delega la persistencia al repositorio.
 */
public class TaskService implements ITaskService {

    private final TaskRepository taskRepository;

    public TaskService(TaskRepository taskRepository) {
        this.taskRepository = taskRepository;
    }

    @Override
    public List<Task> getAllTasks() {
        return taskRepository.findAll();
    }

    @Override
    public Task getTaskById(int id) {
        return taskRepository.findById(id);
    }

    @Override
    public boolean createTask(Task task) {
        if (task.getTitle() == null || task.getTitle().isBlank()) return false;
        if (task.getPriority() == null) task.setPriority(Task.Priority.MEDIA);
        return taskRepository.save(task);
    }

    @Override
    public boolean updateTask(Task task) {
        if (task.getId() <= 0) return false;
        if (task.getTitle() == null || task.getTitle().isBlank()) return false;
        return taskRepository.update(task);
    }

    @Override
    public boolean deleteTask(int id) {
        return taskRepository.delete(id);
    }

    @Override
    public boolean markAsCompleted(int id) {
        return taskRepository.markCompleted(id, true);
    }

    @Override
    public boolean markAsIncomplete(int id) {
        return taskRepository.markCompleted(id, false);
    }

    @Override
    public List<Task> filterTasks(Boolean completed, Task.Priority priority, String searchText) {
        return taskRepository.findByFilter(completed, priority, searchText);
    }

    @Override
    public List<Task> getCompletedToday() {
        return taskRepository.findCompletedToday();
    }
}
