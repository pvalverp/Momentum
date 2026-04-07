package momentum.service;

import momentum.model.Habit;
import java.util.List;

/**
 * Interfaz del servicio del Componente de Hábitos.
 * Define el contrato de operaciones de negocio sobre hábitos.
 */
public interface IHabitService {
    List<Habit> getAllHabits();
    List<Habit> getActiveHabits();
    Habit getHabitById(int id);
    boolean createHabit(Habit habit);
    boolean updateHabit(Habit habit);
    boolean deleteHabit(int id);
    boolean toggleDailyCompletion(int habitId, boolean completed);
    double calculateWeeklyPercentage(int habitId);
    List<Habit> getHabitsWithTodayStatus();
    List<Habit> getHabitsCompletedToday();
}
