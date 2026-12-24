/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package app;

/**
 *
 * @author HP
 */

import javax.swing.SwingUtilities;

public class Main {
    public static void main(String[] args) {
        // Start the app on the Event Dispatch Thread (EDT)
        SwingUtilities.invokeLater(() -> {
            AppController controller = new AppController();
            controller.start();
        });
    }
}
