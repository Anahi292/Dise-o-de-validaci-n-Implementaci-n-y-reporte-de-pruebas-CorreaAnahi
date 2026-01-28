/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.taskmanager.service;

import com.taskmanager.model.Priority;
import com.taskmanager.model.Task;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

public class TaskService {
    private final List<Task> tasks;
    private int nextId;

    public TaskService() {
        this.tasks = new ArrayList<>();
        this.nextId = 1;
    }

    public Task createTask(String title, String description, Priority priority) {
        Task task = new Task(nextId++, title, description, priority);
        tasks.add(task);
        return task;
    }

    public List<Task> getAllTasks() {
        return new ArrayList<>(tasks);
    }

    public Optional<Task> getTaskById(int id) {
        return tasks.stream()
                .filter(t -> t.getId() == id)
                .findFirst();
    }

    public List<Task> getPendingTasks() {
        return tasks.stream()
                .filter(t -> !t.isCompleted())
                .collect(Collectors.toList());
    }

    public List<Task> getCompletedTasks() {
        return tasks.stream()
                .filter(Task::isCompleted)
                .collect(Collectors.toList());
    }

    public List<Task> getTasksByPriority(Priority priority) {
        return tasks.stream()
                .filter(t -> t.getPriority() == priority)
                .collect(Collectors.toList());
    }

    public List<Task> searchTasksByTitle(String searchTerm) {
        if (searchTerm == null || searchTerm.trim().isEmpty()) {
            return new ArrayList<>();
        }
        String lowerSearchTerm = searchTerm.toLowerCase();
        return tasks.stream()
                .filter(t -> t.getTitle().toLowerCase().contains(lowerSearchTerm))
                .collect(Collectors.toList());
    }

    public boolean updateTask(int id, String title, String description, Priority priority) {
        Optional<Task> taskOpt = getTaskById(id);
        if (taskOpt.isPresent()) {
            Task task = taskOpt.get();
            task.setTitle(title);
            task.setDescription(description);
            task.setPriority(priority);
            return true;
        }
        return false;
    }

    public boolean completeTask(int id) {
        Optional<Task> taskOpt = getTaskById(id);
        if (taskOpt.isPresent()) {
            taskOpt.get().markAsCompleted();
            return true;
        }
        return false;
    }

    public boolean deleteTask(int id) {
        return tasks.removeIf(t -> t.getId() == id);
    }

    public int getTotalTasks() {
        return tasks.size();
    }

    public int getCompletedTasksCount() {
        return (int) tasks.stream()
                .filter(Task::isCompleted)
                .count();
    }

    public double getProgressPercentage() {
        if (tasks.isEmpty()) {
            return 0.0;
        }
        return (getCompletedTasksCount() * 100.0) / getTotalTasks();
    }

    public List<Task> getTasksSortedByPriority() {
        return tasks.stream()
                .sorted(Comparator.comparing(Task::getPriority).reversed())
                .collect(Collectors.toList());
    }

    public int clearCompletedTasks() {
        int removedCount = (int) tasks.stream()
                .filter(Task::isCompleted)
                .count();
        tasks.removeIf(Task::isCompleted);
        return removedCount;
    }
}