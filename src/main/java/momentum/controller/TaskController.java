package momentum.controller;

import momentum.model.Task;
import momentum.service.ITaskService;
import momentum.view.TaskPanel;

import javax.swing.*;
import java.util.List;

/**
 * Controlador del Componente de Tareas.
 * Coordina la interacción entre TaskPanel (Vista) y TaskService (Modelo).
 * Gestiona eventos de la interfaz gráfica y actualiza la vista con datos del servicio.
 */
public class TaskController {

    private final ITaskService taskService;
    private TaskPanel taskPanel;

    public TaskController(ITaskService taskService) {
        this.taskService = taskService;
    }

    public void setTaskPanel(TaskPanel taskPanel) {
        this.taskPanel = taskPanel;
    }

    // Cargar y refrescar la lista de tareas
    public void loadTasks() {
        List<Task> tasks = taskService.getAllTasks();
        taskPanel.displayTasks(tasks);
    }

    public void applyFilter(Boolean completed, Task.Priority priority, String searchText) {
        List<Task> filtered = taskService.filterTasks(completed, priority, searchText);
        taskPanel.displayTasks(filtered);
    }

    // CRUD
    public void createTask(Task task) {
        boolean ok = taskService.createTask(task);
        if (ok) {
            showSuccess("Tarea creada exitosamente.");
            loadTasks();
        } else {
            showError("No se pudo crear la tarea. Verifica los datos ingresados.");
        }
    }

    public void updateTask(Task task) {
        boolean ok = taskService.updateTask(task);
        if (ok) {
            showSuccess("Tarea actualizada.");
            loadTasks();
        } else {
            showError("No se pudo actualizar la tarea.");
        }
    }

    public void deleteTask(int id) {
        int confirm = JOptionPane.showConfirmDialog(
                taskPanel,
                "¿Está seguro que desea eliminar esta tarea?",
                "Confirmar eliminación",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE
        );
        if (confirm == JOptionPane.YES_OPTION) {
            boolean ok = taskService.deleteTask(id);
            if (ok) {
                showSuccess("Tarea eliminada.");
                loadTasks();
            } else {
                showError("No se pudo eliminar la tarea.");
            }
        }
    }

    public void toggleComplete(int id, boolean currentlyCompleted) {
        boolean ok = currentlyCompleted
                ? taskService.markAsIncomplete(id)
                : taskService.markAsCompleted(id);
        if (ok) loadTasks();
    }

    // Acceso al servicio (para uso del ReportPanel)
    public ITaskService getService() { return taskService; }

    // Mensajes
    private void showSuccess(String msg) {
        JOptionPane.showMessageDialog(taskPanel, msg, "Éxito", JOptionPane.INFORMATION_MESSAGE);
    }

    private void showError(String msg) {
        JOptionPane.showMessageDialog(taskPanel, msg, "Error", JOptionPane.ERROR_MESSAGE);
    }
}
