/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.taskmanager.ui;

import com.taskmanager.model.Priority;
import com.taskmanager.model.Task;
import com.taskmanager.service.TaskService;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

public class TaskManagerUI extends JFrame {
    private final TaskService taskService;
    private JTable taskTable;
    private DefaultTableModel tableModel;
    private JLabel statsLabel;

    public TaskManagerUI() {
        this.taskService = new TaskService();
        initializeUI();
        updateStatistics();
    }

    private void initializeUI() {
        setTitle("Task Manager - Sistema de Gestión de Tareas");
        setSize(900, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Header
        JPanel headerPanel = new JPanel(new BorderLayout());
        JLabel titleLabel = new JLabel("GESTOR DE TAREAS", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 24));
        headerPanel.add(titleLabel, BorderLayout.NORTH);

        statsLabel = new JLabel("", SwingConstants.CENTER);
        statsLabel.setFont(new Font("Arial", Font.PLAIN, 14));
        headerPanel.add(statsLabel, BorderLayout.SOUTH);

        mainPanel.add(headerPanel, BorderLayout.NORTH);

        // Tabla
        String[] columnNames = {"ID", "Título", "Descripción", "Prioridad", "Estado"};
        tableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        taskTable = new JTable(tableModel);
        taskTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        taskTable.setRowHeight(25);

        taskTable.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) {
                    int row = taskTable.getSelectedRow();
                    if (row != -1) {
                        int id = (int) tableModel.getValueAt(row, 0);
                        toggleTaskCompletion(id);
                    }
                }
            }
        });

        JScrollPane scrollPane = new JScrollPane(taskTable);
        mainPanel.add(scrollPane, BorderLayout.CENTER);

        // Botones
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
        
        JButton addButton = new JButton("➕ Nueva Tarea");
        addButton.addActionListener(e -> showAddTaskDialog());
        
        JButton editButton = new JButton("✏️ Editar");
        editButton.addActionListener(e -> showEditTaskDialog());
        
        JButton deleteButton = new JButton("🗑️ Eliminar");
        deleteButton.addActionListener(e -> deleteSelectedTask());
        
        JButton completeButton = new JButton("✓ Completar");
        completeButton.addActionListener(e -> completeSelectedTask());
        
        JButton refreshButton = new JButton("🔄 Actualizar");
        refreshButton.addActionListener(e -> refreshTaskList());

        buttonPanel.add(addButton);
        buttonPanel.add(editButton);
        buttonPanel.add(completeButton);
        buttonPanel.add(deleteButton);
        buttonPanel.add(refreshButton);

        mainPanel.add(buttonPanel, BorderLayout.SOUTH);
        add(mainPanel);
    }

    private void showAddTaskDialog() {
        JDialog dialog = new JDialog(this, "Nueva Tarea", true);
        dialog.setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        gbc.gridx = 0; gbc.gridy = 0;
        dialog.add(new JLabel("Título:"), gbc);
        gbc.gridx = 1;
        JTextField titleField = new JTextField(20);
        dialog.add(titleField, gbc);

        gbc.gridx = 0; gbc.gridy = 1;
        dialog.add(new JLabel("Descripción:"), gbc);
        gbc.gridx = 1;
        JTextField descField = new JTextField(20);
        dialog.add(descField, gbc);

        gbc.gridx = 0; gbc.gridy = 2;
        dialog.add(new JLabel("Prioridad:"), gbc);
        gbc.gridx = 1;
        JComboBox<Priority> priorityCombo = new JComboBox<>(Priority.values());
        priorityCombo.setSelectedItem(Priority.MEDIUM);
        dialog.add(priorityCombo, gbc);

        JPanel btnPanel = new JPanel();
        JButton saveBtn = new JButton("Guardar");
        JButton cancelBtn = new JButton("Cancelar");

        saveBtn.addActionListener(e -> {
            String title = titleField.getText().trim();
            if (!title.isEmpty()) {
                taskService.createTask(
                    title,
                    descField.getText().trim(),
                    (Priority) priorityCombo.getSelectedItem()
                );
                refreshTaskList();
                dialog.dispose();
            } else {
                JOptionPane.showMessageDialog(dialog, "El título es obligatorio");
            }
        });

        cancelBtn.addActionListener(e -> dialog.dispose());

        btnPanel.add(saveBtn);
        btnPanel.add(cancelBtn);

        gbc.gridx = 0; gbc.gridy = 3; gbc.gridwidth = 2;
        dialog.add(btnPanel, gbc);

        dialog.pack();
        dialog.setLocationRelativeTo(this);
        dialog.setVisible(true);
    }

    private void showEditTaskDialog() {
        int row = taskTable.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Seleccione una tarea para editar");
            return;
        }

        int id = (int) tableModel.getValueAt(row, 0);
        Task task = taskService.getTaskById(id).orElse(null);
        if (task == null) return;

        JDialog dialog = new JDialog(this, "Editar Tarea", true);
        dialog.setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        gbc.gridx = 0; gbc.gridy = 0;
        dialog.add(new JLabel("Título:"), gbc);
        gbc.gridx = 1;
        JTextField titleField = new JTextField(task.getTitle(), 20);
        dialog.add(titleField, gbc);

        gbc.gridx = 0; gbc.gridy = 1;
        dialog.add(new JLabel("Descripción:"), gbc);
        gbc.gridx = 1;
        JTextField descField = new JTextField(task.getDescription(), 20);
        dialog.add(descField, gbc);

        gbc.gridx = 0; gbc.gridy = 2;
        dialog.add(new JLabel("Prioridad:"), gbc);
        gbc.gridx = 1;
        JComboBox<Priority> priorityCombo = new JComboBox<>(Priority.values());
        priorityCombo.setSelectedItem(task.getPriority());
        dialog.add(priorityCombo, gbc);

        JPanel btnPanel = new JPanel();
        JButton saveBtn = new JButton("Guardar");
        JButton cancelBtn = new JButton("Cancelar");

        saveBtn.addActionListener(e -> {
            String title = titleField.getText().trim();
            if (!title.isEmpty()) {
                taskService.updateTask(
                    id,
                    title,
                    descField.getText().trim(),
                    (Priority) priorityCombo.getSelectedItem()
                );
                refreshTaskList();
                dialog.dispose();
            } else {
                JOptionPane.showMessageDialog(dialog, "El título es obligatorio");
            }
        });

        cancelBtn.addActionListener(e -> dialog.dispose());

        btnPanel.add(saveBtn);
        btnPanel.add(cancelBtn);

        gbc.gridx = 0; gbc.gridy = 3; gbc.gridwidth = 2;
        dialog.add(btnPanel, gbc);

        dialog.pack();
        dialog.setLocationRelativeTo(this);
        dialog.setVisible(true);
    }

    private void deleteSelectedTask() {
        int row = taskTable.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Seleccione una tarea para eliminar");
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(
            this,
            "¿Está seguro de eliminar esta tarea?",
            "Confirmar eliminación",
            JOptionPane.YES_NO_OPTION
        );

        if (confirm == JOptionPane.YES_OPTION) {
            int id = (int) tableModel.getValueAt(row, 0);
            taskService.deleteTask(id);
            refreshTaskList();
        }
    }

    private void completeSelectedTask() {
        int row = taskTable.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Seleccione una tarea");
            return;
        }

        int id = (int) tableModel.getValueAt(row, 0);
        toggleTaskCompletion(id);
    }

    private void toggleTaskCompletion(int id) {
        Task task = taskService.getTaskById(id).orElse(null);
        if (task != null) {
            if (task.isCompleted()) {
                task.markAsPending();
            } else {
                task.markAsCompleted();
            }
            refreshTaskList();
        }
    }

    private void refreshTaskList() {
        tableModel.setRowCount(0);
        for (Task task : taskService.getAllTasks()) {
            tableModel.addRow(new Object[] {
                task.getId(),
                task.getTitle(),
                task.getDescription(),
                task.getPriority().getDisplayName(),
                task.isCompleted() ? "✓ Completada" : "Pendiente"
            });
        }
        updateStatistics();
    }

    private void updateStatistics() {
        int total = taskService.getTotalTasks();
        int completed = taskService.getCompletedTasksCount();
        double progress = taskService.getProgressPercentage();
        
        statsLabel.setText(String.format(
            "Total: %d tareas | Completadas: %d | Pendientes: %d | Progreso: %.1f%%",
            total, completed, total - completed, progress
        ));
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            TaskManagerUI ui = new TaskManagerUI();
            ui.setVisible(true);
        });
    }
}