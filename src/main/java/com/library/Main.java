package com.library;

import com.formdev.flatlaf.FlatDarkLaf;

import com.library.ui.LoginWindow;

import javax.swing.*;

public class Main {
    public static void main(String[] args) {
        
        // Set Look and Feel to FlatLaf
        try {
            UIManager.setLookAndFeel(new FlatDarkLaf()); // Using Dark Theme as per modern aesthetics
            
            // Set some global UI properties if desired
            UIManager.put( "Button.arc", 10 );
            UIManager.put( "Component.arc", 10 );
            UIManager.put( "ProgressBar.arc", 10 );
            UIManager.put( "TextComponent.arc", 10 );
        } catch (Exception ex) {
            System.err.println("Failed to initialize LaF");
        }

        // Launch Application via Login Window
        SwingUtilities.invokeLater(() -> {
            LoginWindow loginWindow = new LoginWindow();
            loginWindow.setVisible(true);
        });
    }
}
