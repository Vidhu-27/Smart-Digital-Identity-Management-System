package application;

import database.DatabaseHelper;
import ui.LoginFrame;

import javax.swing.*;

public class Main {
    public static void main(String[] args) {
        // Look and feel for a highly professional minimalist layout
        try {
            UIManager.setLookAndFeel("com.formdev.flatlaf.FlatDarkLaf");
            
            // Modern UI Parameters
            UIManager.put("Button.arc", 15);
            UIManager.put("Component.arc", 15);
            UIManager.put("TextComponent.arc", 15);
            UIManager.put("ScrollBar.showButtons", true);
            UIManager.put("ScrollBar.thumbArc", 999);
            UIManager.put("ScrollBar.thumbInsets", new java.awt.Insets(2, 2, 2, 2));
            
            java.awt.Font modernFont = new java.awt.Font("Segoe UI", java.awt.Font.PLAIN, 14);
            UIManager.put("defaultFont", modernFont);
            
            JFrame.setDefaultLookAndFeelDecorated(true);

        } catch (Exception e) {
            System.err.println("Failed to initialize FlatLaf. Falling back to default.");
        }

        // Initialize Database
        DatabaseHelper.initializeDatabase();

        // Launch Application UI
        SwingUtilities.invokeLater(() -> {
            new LoginFrame().setVisible(true);
        });
    }
}
