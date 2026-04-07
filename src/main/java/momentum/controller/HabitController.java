package momentum.controller;

import momentum.model.Habit;
import momentum.service.IHabitService;
import momentum.view.HabitPanel;

import javax.swing.*;
import java.util.List;

/**
 * Controlador del Componente de Hábitos.
 * Coordina la interacción entre HabitPanel (Vista) y HabitService (Modelo).
 */
public class HabitController {

    private final IHabitService habitService;
    private HabitPanel habitPanel;

    public HabitController(IHabitService habitService) {
        this.habitService = habitService;
    }

    public void setHabitPanel(HabitPanel habitPanel) {
        this.habitPanel = habitPanel;
    }

    // Cargar hábitos con estado del día

    public void loadHabits() {
        List<Habit> habits = habitService.getHabitsWithTodayStatus();
        habitPanel.displayHabits(habits);
    }

    // CRUD
    public void createHabit(Habit habit) {
        boolean ok = habitService.createHabit(habit);
        if (ok) {
            showSuccess("Hábito creado exitosamente.");
            loadHabits();
        } else {
            showError("No se pudo crear el hábito.");
        }
    }

    public void updateHabit(Habit habit) {
        boolean ok = habitService.updateHabit(habit);
        if (ok) {
            showSuccess("Hábito actualizado.");
            loadHabits();
        } else {
            showError("No se pudo actualizar el hábito.");
        }
    }

    public void deleteHabit(int id) {
        int confirm = JOptionPane.showConfirmDialog(
                habitPanel,
                "¿Está seguro que desea eliminar este hábito?",
                "Confirmar eliminación",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE
        );
        if (confirm == JOptionPane.YES_OPTION) {
            boolean ok = habitService.deleteHabit(id);
            if (ok) {
                showSuccess("Hábito eliminado.");
                loadHabits();
            } else {
                showError("No se pudo eliminar el hábito.");
            }
        }
    }

    public void toggleDailyCompletion(int habitId, boolean completed) {
        habitService.toggleDailyCompletion(habitId, completed);
        loadHabits();
    }

    // Acceso al servicio (para uso del ReportPanel)

    public IHabitService getService() { return habitService; }


    // Mensajes

    private void showSuccess(String msg) {
        JOptionPane.showMessageDialog(habitPanel, msg, "Éxito", JOptionPane.INFORMATION_MESSAGE);
    }

    private void showError(String msg) {
        JOptionPane.showMessageDialog(habitPanel, msg, "Error", JOptionPane.ERROR_MESSAGE);
    }
}
