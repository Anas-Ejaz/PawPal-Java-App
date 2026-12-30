package com.mycompany.pawpal;

import com.mycompany.pawpal.data.Database;
import com.mycompany.pawpal.data.SampleData;
import com.mycompany.pawpal.ui.LandingFrame;
import com.mycompany.pawpal.ui.Theme;

import javax.swing.*;

/**
 * Entry point for the PawPal Java Swing MDI Application.
 * Opens the original Landing screen first ("Care that wags back.").
 */
public class Main {
    public static void main(String[] args) {
        Theme.installLookAndFeel();
        // Connect to XAMPP MySQL database ("pawpal") and load all tables
        Database.testConnection();
        SampleData.loadFromDatabase();

        SwingUtilities.invokeLater(() -> new LandingFrame().setVisible(true));
    }
}
