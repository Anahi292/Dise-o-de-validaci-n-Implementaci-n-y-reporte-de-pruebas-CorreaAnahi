/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.taskmanager.service;

import com.taskmanager.model.Priority;
import com.taskmanager.model.Task;
import org.junit.jupiter.api.*;
import java.util.List;
import java.util.Optional;
import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Pruebas de TaskService")
class TaskServiceTest {

    private TaskService service;

    @BeforeEach
    void setUp() {
        service = new TaskService();
    }

    @Test
    @DisplayName("Crear tarea incrementa ID automáticamente")
    void testCreateTask() {
        Task task1 = service.createTask("Tarea 1", "Desc 1", Priority.HIGH);
        Task task2 = service.createTask("Tarea 2", "Desc 2", Priority.LOW);

        assertEquals(1, task1.getId());
        assertEquals(2, task2.getId());
        assertEquals(2, service.getTotalTasks());
    }

    @Test
    @DisplayName("Obtener todas las tareas")
    void testGetAllTasks() {
        service.createTask("Tarea 1", "", Priority.MEDIUM);
        service.createTask("Tarea 2", "", Priority.HIGH);

        List<Task> tasks = service.getAllTasks();
        assertEquals(2, tasks.size());
    }

    @Test
    @DisplayName("Obtener tarea por ID existente")
    void testGetTaskById() {
        Task created = service.createTask("Tarea test", "desc", Priority.LOW);
        Optional<Task> found = service.getTaskById(created.getId());

        assertTrue(found.isPresent());
        assertEquals("Tarea test", found.get().getTitle());
    }

    @Test
    @DisplayName("Obtener tarea por ID inexistente")
    void testGetTaskByIdNotFound() {
        Optional<Task> found = service.getTaskById(999);
        assertFalse(found.isPresent());
    }

    @Test
    @DisplayName("Obtener tareas pendientes")
    void testGetPendingTasks() {
        Task task1 = service.createTask("Pendiente", "", Priority.MEDIUM);
        Task task2 = service.createTask("Completada", "", Priority.HIGH);
        service.completeTask(task2.getId());

        List<Task> pending = service.getPendingTasks();
        assertEquals(1, pending.size());
        assertEquals(task1.getId(), pending.get(0).getId());
    }

    @Test
    @DisplayName("Obtener tareas completadas")
    void testGetCompletedTasks() {
        Task task1 = service.createTask("Tarea 1", "", Priority.MEDIUM);
        Task task2 = service.createTask("Tarea 2", "", Priority.HIGH);
        service.completeTask(task1.getId());

        List<Task> completed = service.getCompletedTasks();
        assertEquals(1, completed.size());
        assertTrue(completed.get(0).isCompleted());
    }

    @Test
    @DisplayName("Filtrar tareas por prioridad")
    void testGetTasksByPriority() {
        service.createTask("Alta 1", "", Priority.HIGH);
        service.createTask("Media", "", Priority.MEDIUM);
        service.createTask("Alta 2", "", Priority.HIGH);

        List<Task> highPriority = service.getTasksByPriority(Priority.HIGH);
        assertEquals(2, highPriority.size());
    }

    @Test
    @DisplayName("Buscar tareas por título")
    void testSearchTasksByTitle() {
        service.createTask("Comprar leche", "", Priority.MEDIUM);
        service.createTask("Comprar pan", "", Priority.LOW);
        service.createTask("Estudiar Java", "", Priority.HIGH);

        List<Task> results = service.searchTasksByTitle("comprar");
        assertEquals(2, results.size());
    }

    @Test
    @DisplayName("Búsqueda case-insensitive")
    void testSearchCaseInsensitive() {
        service.createTask("TAREA IMPORTANTE", "", Priority.HIGH);

        List<Task> results = service.searchTasksByTitle("tarea");
        assertEquals(1, results.size());
    }

    @Test
    @DisplayName("Actualizar tarea existente")
    void testUpdateTask() {
        Task task = service.createTask("Original", "desc", Priority.LOW);

        boolean updated = service.updateTask(
            task.getId(),
            "Actualizada",
            "nueva desc",
            Priority.URGENT
        );

        assertTrue(updated);
        Task found = service.getTaskById(task.getId()).get();
        assertEquals("Actualizada", found.getTitle());
    }

    @Test
    @DisplayName("Completar tarea")
    void testCompleteTask() {
        Task task = service.createTask("Tarea", "", Priority.MEDIUM);

        boolean completed = service.completeTask(task.getId());

        assertTrue(completed);
        assertTrue(task.isCompleted());
    }

    @Test
    @DisplayName("Eliminar tarea existente")
    void testDeleteTask() {
        Task task = service.createTask("A eliminar", "", Priority.LOW);
        assertEquals(1, service.getTotalTasks());

        boolean deleted = service.deleteTask(task.getId());

        assertTrue(deleted);
        assertEquals(0, service.getTotalTasks());
    }

    @Test
    @DisplayName("Calcular porcentaje de progreso")
    void testGetProgressPercentage() {
        service.createTask("T1", "", Priority.MEDIUM);
        Task task2 = service.createTask("T2", "", Priority.HIGH);

        service.completeTask(task2.getId());

        assertEquals(50.0, service.getProgressPercentage(), 0.01);
    }

    @Test
    @DisplayName("Ordenar tareas por prioridad")
    void testGetTasksSortedByPriority() {
        service.createTask("Baja", "", Priority.LOW);
        service.createTask("Urgente", "", Priority.URGENT);
        service.createTask("Media", "", Priority.MEDIUM);

        List<Task> sorted = service.getTasksSortedByPriority();

        assertEquals(Priority.URGENT, sorted.get(0).getPriority());
        assertEquals(Priority.MEDIUM, sorted.get(1).getPriority());
        assertEquals(Priority.LOW, sorted.get(2).getPriority());
    }

    @Test
    @DisplayName("Limpiar tareas completadas")
    void testClearCompletedTasks() {
        Task task1 = service.createTask("T1", "", Priority.MEDIUM);
        Task task2 = service.createTask("T2", "", Priority.HIGH);

        service.completeTask(task1.getId());

        int removed = service.clearCompletedTasks();

        assertEquals(1, removed);
        assertEquals(1, service.getTotalTasks());
    }
}