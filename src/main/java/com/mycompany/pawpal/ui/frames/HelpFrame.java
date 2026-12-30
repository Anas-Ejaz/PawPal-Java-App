package com.mycompany.pawpal.ui.frames;

import com.mycompany.pawpal.ui.Theme;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

/**
 * Simple Help & XAMPP Setup guide inside an MDI internal frame.
 */
public class HelpFrame extends BaseInternalFrame {

    public HelpFrame() {
        super("Help & FAQ", 640, 440);

        JPanel root = new JPanel(new BorderLayout(10, 10));
        root.setBackground(Theme.BG_PANEL);
        root.setBorder(new EmptyBorder(16, 18, 16, 18));
        setContentPane(root);

        root.add(Theme.titleLabel("Help & XAMPP MySQL Setup"), BorderLayout.NORTH);

        JTextArea text = new JTextArea();
        text.setEditable(false);
        text.setLineWrap(true);
        text.setWrapStyleWord(true);
        text.setFont(Theme.FONT_BODY);
        text.setBackground(Color.WHITE);
        text.setBorder(new EmptyBorder(12, 12, 12, 12));
        text.setText(
                "1. HOW THIS MDI APP WORKS\n"
                        + "   • Every feature opens as a separate child window (JInternalFrame)\n"
                        + "     inside the main desktop workspace (JDesktopPane).\n"
                        + "   • Use the 'Window' menu at the top to Cascade, Tile Horizontally,\n"
                        + "     Tile Vertically, Minimize All, or Close All windows.\n\n"
                        + "2. XAMPP MYSQL SETUP (database: pawpal)\n"
                        + "   • Open XAMPP Control Panel and start Apache + MySQL.\n"
                        + "   • Open http://localhost/phpmyadmin and import:\n"
                        + "     database/pawpal_schema.sql\n"
                        + "     (Or simply run the app — it auto-creates the tables!)\n\n"
                        + "3. SEPARATE DATABASE TABLES\n"
                        + "   • users          - login accounts (Admin, Doctor, Owner)\n"
                        + "   • doctors        - separate table for veterinarians\n"
                        + "   • owners         - separate table for pet owners\n"
                        + "   • patients       - separate table for pets / clinic patients\n"
                        + "   • appointments   - links patients and doctors\n"
                        + "   • medical_notes  - doctor notes linked to patients\n"
                        + "   • messages       - live MySQL chat between users\n\n"
                        + "4. DEMO ACCOUNTS (Password: demo123)\n"
                        + "   • Owner  : owner@pawpal.local\n"
                        + "   • Doctor : doctor@pawpal.local\n"
                        + "   • Admin  : admin@pawpal.local\n"
        );
        root.add(new JScrollPane(text), BorderLayout.CENTER);
    }
}
