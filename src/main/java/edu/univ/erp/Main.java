package edu.univ.erp;

import edu.univ.erp.ui.auth.LoginFrame;
import javax.swing.*;

public class Main {
    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            e.printStackTrace(); // It's okay to fail here, it just defaults to Java Look
        }

        // 2. Launch the Application
        SwingUtilities.invokeLater(() -> {
            System.out.println("--- System Starting ---");

            // This is the entry point: Opening the Login Window
            LoginFrame loginFrame = new LoginFrame();
            loginFrame.setVisible(true);

            System.out.println("--- Login Window Opened ---");
        });
    }
}