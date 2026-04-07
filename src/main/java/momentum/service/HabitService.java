package momentum.service;

import momentum.model.Habit;
import momentum.model.HabitLog;
import momentum.repository.HabitLogRepository;
import momentum.repository.HabitRepository;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Implementación del servicio del Componente de Hábitos.
 * Coordina la lógica de negocio entre HabitRepository y HabitLogRepository.
 */
public class HabitService implements IHabitService {

    private final HabitRepository    habitRepository;
    private final HabitLogRepository habitLogRepository;

    public HabitService(HabitRepository habitRepository, HabitLogRepository habitLogRepository) {
        this.habitRepository    = habitRepository;
        this.habitLogRepository = habitLogRepository;
    }

    @Override
    public List<Habit> getAllHabits() {
        return habitRepository.findAll();
    }

    @Override
    public List<Habit> getActiveHabits() {
        return habitRepository.findActive();
    }

    @Override
    public Habit getHabitById(int id) {
        return habitRepository.findById(id);
    }

    @Override
    public boolean createHabit(Habit habit) {
        if (habit.getName() == null || habit.getName().isBlank()) return false;
        return habitRepository.save(habit);
    }

    @Override
    public boolean updateHabit(Habit habit) {
        if (habit.getId() <= 0 || habit.getName() == null || habit.getName().isBlank()) return false;
        return habitRepository.update(habit);
    }

    @Override
    public boolean deleteHabit(int id) {
        return habitRepository.delete(id);
    }

    @Override
    public boolean toggleDailyCompletion(int habitId, boolean completed) {
        return habitLogRepository.upsert(habitId, LocalDate.now(), completed);
    }

    @Override
    public double calculateWeeklyPercentage(int habitId) {
        List<HabitLog> logs = habitLogRepository.findLastWeek(habitId);
        if (logs.isEmpty()) return 0.0;
        long done = logs.stream().filter(HabitLog::isCompleted).count();
        return (done * 100.0) / 7.0; // 7 días de la semana
    }

    @Override
    public List<Habit> getHabitsWithTodayStatus() {
        List<Habit> habits = habitRepository.findActive();
        List<Integer> completedIds = habitLogRepository.findCompletedHabitIdsToday();
        for (Habit h : habits) {
            h.setCompletedToday(completedIds.contains(h.getId()));
            h.setWeeklyPercentage(calculateWeeklyPercentage(h.getId()));
        }
        return habits;
    }

    @Override
    public List<Habit> getHabitsCompletedToday() {
        List<Integer> completedIds = habitLogRepository.findCompletedHabitIdsToday();
        List<Habit> result = new ArrayList<>();
        for (int id : completedIds) {
            Habit h = habitRepository.findById(id);
            if (h != null) result.add(h);
        }
        return result;
    }
}
