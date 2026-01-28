/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.taskmanager.model;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Pruebas de la clase Task")
class TaskTest {

    private Task task;

    @BeforeEach
    void setUp() {
        task = new Task(1, "Tarea de prueba", "Descripción de prueba", Priority.HIGH);
    }

    @Test
    @DisplayName("Crear tarea con todos los parámetros")
    void testCreateTaskWithAllParameters() {
        assertNotNull(task);
        assertEquals(1, task.getId());
        assertEquals("Tarea de prueba", task.getTitle());
        assertEquals(Priority.HIGH, task.getPriority());
        assertFalse(task.isCompleted());
    }

    @Test
    @DisplayName("Crear tarea con constructor simplificado")
    void testCreateTaskWithSimpleConstructor() {
        Task simpleTask = new Task(2, "Tarea simple");
        assertEquals(2, simpleTask.getId());
        assertEquals("Tarea simple", simpleTask.getTitle());
        assertEquals(Priority.MEDIUM, simpleTask.getPriority());
    }

    @Test
    @DisplayName("No permitir título vacío")
    void testEmptyTitleThrowsException() {
        assertThrows(IllegalArgumentException.class, () -> {
            new Task(1, "", "desc", Priority.LOW);
        });
    }

    @Test
    @DisplayName("No permitir título null")
    void testNullTitleThrowsException() {
        assertThrows(IllegalArgumentException.class, () -> {
            new Task(1, null, "desc", Priority.LOW);
        });
    }

    @Test
    @DisplayName("Marcar tarea como completada")
    void testMarkAsCompleted() {
        assertFalse(task.isCompleted());
        task.markAsCompleted();
        assertTrue(task.isCompleted());
        assertNotNull(task.getCompletedAt());
    }

    @Test
    @DisplayName("Marcar tarea como pendiente")
    void testMarkAsPending() {
        task.markAsCompleted();
        assertTrue(task.isCompleted());
        
        task.markAsPending();
        assertFalse(task.isCompleted());
        assertNull(task.getCompletedAt());
    }

    @Test
    @DisplayName("Actualizar título válido")
    void testSetValidTitle() {
        task.setTitle("Nuevo título");
        assertEquals("Nuevo título", task.getTitle());
    }

    @Test
    @DisplayName("No permitir actualizar título a vacío")
    void testSetEmptyTitleThrowsException() {
        assertThrows(IllegalArgumentException.class, () -> {
            task.setTitle("");
        });
    }

    @Test
    @DisplayName("Comparar tareas por ID")
    void testEquals() {
        Task task1 = new Task(1, "Tarea 1");
        Task task2 = new Task(1, "Tarea 2");
        Task task3 = new Task(2, "Tarea 3");
        
        assertEquals(task1, task2);
        assertNotEquals(task1, task3);
    }
}