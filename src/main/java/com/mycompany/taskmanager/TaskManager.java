/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 */

package com.mycompany.taskmanager;

import com.taskmanager.ui.TaskManagerUI;
import javax.swing.SwingUtilities;

/**
 *
 * @author HP
 */
public class TaskManager {

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            TaskManagerUI ui = new TaskManagerUI();
            ui.setVisible(true);
        });
    }
}
