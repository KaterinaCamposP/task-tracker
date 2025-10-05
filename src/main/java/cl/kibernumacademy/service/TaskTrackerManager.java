package cl.kibernumacademy.service;

import cl.kibernumacademy.model.TaskTracker;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class TaskTrackerManager {

    private final List<TaskTracker> tasks = new ArrayList<>();

    public void addTask(String title, String description) {
        tasks.add(new TaskTracker(title, description));
    }

    public boolean completeTask(String title) {
        TaskTracker task = findTaskByTitle(title);
        if (task != null) {
            task.markCompleted();
            return true;
        }
        return false;
    }

    public List<TaskTracker> getPendingTasks() {
        return tasks.stream()
                .filter(task -> !task.isCompleted())
                .collect(Collectors.toList());
    }

    public void clearTasks() {
        tasks.clear();
    }

    // Método auxiliar privado para encapsular la lógica de búsqueda
    private TaskTracker findTaskByTitle(String title) {
        return tasks.stream()
                .filter(task -> title.equals(task.getTitle()))
                .findFirst()
                .orElse(null);
    }
}