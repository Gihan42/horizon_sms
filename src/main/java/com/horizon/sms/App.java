package com.horizon.sms;

import com.formdev.flatlaf.FlatDarkLaf;
import com.horizon.sms.config.DatabaseConnection;
import com.horizon.sms.ui.LoginFrame;

import javax.swing.*;

public class App {
    public static void main(String[] args) {
        // 1. Setup FlatLaf Modern Look & Feel
        try {
            UIManager.setLookAndFeel(new FlatDarkLaf());
            // Customize styling tokens slightly
            UIManager.put("Button.arc", 12);
            UIManager.put("Component.arc", 12);
            UIManager.put("TextComponent.arc", 12);
            UIManager.put("ProgressBar.arc", 12);
            System.out.println("FlatLaf Look and Feel initialized.");
        } catch (Exception ex) {
            System.err.println("Failed to initialize modern FlatLaf theme. Reverting to default Swing Look and Feel.");
            ex.printStackTrace();
        }

        // 2. Auto-initialize Database Server, Tables, and Seeds
        try {
            DatabaseConnection.initializeDatabase();
        } catch (Exception ex) {
            System.err.println("Fatal: Database initialization failed. Check MySQL status or password.");
            ex.printStackTrace();
            JOptionPane.showMessageDialog(null, 
                "Unable to connect to MySQL database at localhost:3306.\n" +
                "Username: gihan, Password: 1234\n" +
                "Please verify that your MySQL server is running and the credentials are valid.",
                "Database Connection Error", 
                JOptionPane.ERROR_MESSAGE);
            System.exit(1);
        }

        // 3. Launch Login Frame on the Event Dispatch Thread
        SwingUtilities.invokeLater(() -> {
            try {
                LoginFrame loginFrame = new LoginFrame();
                loginFrame.setVisible(true);
            } catch (Exception e) {
                System.err.println("Failed to start the application UI.");
                e.printStackTrace();
            }
        });
    }
}
