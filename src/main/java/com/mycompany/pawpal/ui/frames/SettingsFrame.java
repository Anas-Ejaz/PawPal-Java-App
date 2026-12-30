package com.mycompany.pawpal.ui.frames;

import com.mycompany.pawpal.data.Database;
import com.mycompany.pawpal.data.SampleData;
import com.mycompany.pawpal.ui.Theme;
import com.mycompany.pawpal.util.Session;
import com.mycompany.pawpal.util.Validators;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

/**
 * User Settings frame: update profile, change password, view XAMPP MySQL settings.
 */
public class SettingsFrame extends BaseInternalFrame {

    private final JTextField nameField = new JTextField(20);
    private final JTextField subtitleField = new JTextField(20);
    private final JPasswordField currentPass = new JPasswordField(20);
    private final JPasswordField newPass = new JPasswordField(20);

    public SettingsFrame() {
        super("Settings", 600, 460);

        JPanel root = new JPanel(new BorderLayout(12, 12));
        root.setBackground(Theme.BG_PANEL);
        root.setBorder(new EmptyBorder(16, 18, 16, 18));
        setContentPane(root);

        root.add(Theme.titleLabel("Account & Database Settings"), BorderLayout.NORTH);

        JPanel center = new JPanel();
        center.setOpaque(false);
        center.setLayout(new BoxLayout(center, BoxLayout.Y_AXIS));

        // Profile card
        JPanel pCard = Theme.cardPanel();
        pCard.setLayout(new GridBagLayout());
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(4, 4, 4, 4);
        g.fill = GridBagConstraints.HORIZONTAL;
        g.gridx = 0; g.gridy = 0; g.gridwidth = 2;
        pCard.add(new JLabel("<html><b>Profile Details</b></html>"), g);
        g.gridwidth = 1; g.gridy++;
        pCard.add(new JLabel("Display Name:"), g); g.gridx = 1; pCard.add(nameField, g);
        g.gridx = 0; g.gridy++;
        pCard.add(new JLabel("Subtitle / Role Info:"), g); g.gridx = 1; pCard.add(subtitleField, g);
        g.gridx = 1; g.gridy++;
        JButton saveProfile = Theme.primaryButton("Save Profile");
        saveProfile.addActionListener(e -> saveProfile());
        pCard.add(saveProfile, g);
        center.add(pCard);
        center.add(Box.createVerticalStrut(12));

        // Password card
        JPanel pwCard = Theme.cardPanel();
        pwCard.setLayout(new GridBagLayout());
        g = new GridBagConstraints();
        g.insets = new Insets(4, 4, 4, 4);
        g.fill = GridBagConstraints.HORIZONTAL;
        g.gridx = 0; g.gridy = 0; g.gridwidth = 2;
        pwCard.add(new JLabel("<html><b>Change Password</b></html>"), g);
        g.gridwidth = 1; g.gridy++;
        pwCard.add(new JLabel("Current Password:"), g); g.gridx = 1; pwCard.add(currentPass, g);
        g.gridx = 0; g.gridy++;
        pwCard.add(new JLabel("New Password (6+ chars):"), g); g.gridx = 1; pwCard.add(newPass, g);
        g.gridx = 1; g.gridy++;
        JButton changePw = Theme.successButton("Update Password");
        changePw.addActionListener(e -> updatePassword());
        pwCard.add(changePw, g);
        center.add(pwCard);
        center.add(Box.createVerticalStrut(12));

        // DB info card
        JPanel dbCard = Theme.cardPanel();
        dbCard.setLayout(new BorderLayout());
        JLabel dbLbl = new JLabel("<html><b>XAMPP MySQL Database:</b> " + Database.DB_NAME
                + " (user: " + Database.USER + ")<br>"
                + "<b>Status:</b> " + (Database.isConnected() ? "Connected" : "Offline Mode") + "</html>");
        dbCard.add(dbLbl, BorderLayout.CENTER);
        center.add(dbCard);

        root.add(new JScrollPane(center), BorderLayout.CENTER);
        refreshData();
    }

    @Override
    public void refreshData() {
        nameField.setText(Session.name());
        subtitleField.setText(Session.subtitle());
    }

    private void saveProfile() {
        String name = nameField.getText().trim();
        if (!Validators.notBlank(name)) { Theme.showError(this, "Name cannot be empty."); return; }
        String err = SampleData.updateProfile(Session.email(), name, subtitleField.getText().trim());
        if (err != null) Theme.showError(this, err);
        else Theme.showInfo(this, "Profile updated!");
    }

    private void updatePassword() {
        String cur = new String(currentPass.getPassword());
        String nw = new String(newPass.getPassword());
        if (!Validators.password(nw)) { Theme.showError(this, "New password must be at least 6 characters."); return; }
        String err = SampleData.changePassword(Session.email(), cur, nw);
        if (err != null) Theme.showError(this, err);
        else {
            currentPass.setText("");
            newPass.setText("");
            Theme.showInfo(this, "Password changed successfully!");
        }
    }
}
