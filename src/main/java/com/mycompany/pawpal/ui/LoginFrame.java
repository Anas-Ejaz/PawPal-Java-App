package com.mycompany.pawpal.ui;

import com.mycompany.pawpal.data.Database;
import com.mycompany.pawpal.data.SampleData;
import com.mycompany.pawpal.data.SampleData.User;
import com.mycompany.pawpal.model.Role;
import com.mycompany.pawpal.ui.Theme.GradientPanel;
import com.mycompany.pawpal.util.Session;
import com.mycompany.pawpal.util.Validators;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.geom.RoundRectangle2D;

/**
 * Restores the exact original PawPal Login screen (pink/lavender split design,
 * role pill toggles, rounded inputs) + adds a Show / Hide Password toggle button.
 */
public class LoginFrame extends JFrame {

    private final ButtonGroup roleGroup = new ButtonGroup();
    private final JToggleButton adminBtn = Theme.roleToggle("Admin");
    private final JToggleButton doctorBtn = Theme.roleToggle("Doctor");
    private final JToggleButton ownerBtn = Theme.roleToggle("Pet Owner");

    private final JTextField emailField = new JTextField(22);
    private final JPasswordField passField = new JPasswordField(22);
    private final JLabel errorLabel = new JLabel(" ");
    private final JLabel hintLabel = new JLabel(" ");

    public LoginFrame() {
        super("PawPal - Log in");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1040, 680);
        setMinimumSize(new Dimension(860, 560));
        setLocationRelativeTo(null);

        GradientPanel bg = new GradientPanel(Theme.GRAD_PINK_LIGHT, Theme.GRAD_LAVENDER, 0);
        bg.setLayout(new GridBagLayout());
        bg.setBorder(new EmptyBorder(24, 24, 24, 24));
        setContentPane(bg);

        JPanel shell = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(Color.WHITE);
                g2.fill(new RoundRectangle2D.Double(0, 0, getWidth(), getHeight(), 32, 32));
                g2.dispose();
            }
        };
        shell.setOpaque(false);

        // Left: login form
        JPanel form = new JPanel();
        form.setOpaque(false);
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));
        form.setBorder(new EmptyBorder(36, 48, 30, 40));

        JPanel brandRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        brandRow.setOpaque(false);
        brandRow.setAlignmentX(Component.LEFT_ALIGNMENT);
        brandRow.add(Theme.logoTile(40));
        JLabel logo = new JLabel("PawPal");
        logo.setFont(new Font("Segoe UI", Font.BOLD, 22));
        logo.setForeground(Theme.LOGO_TEXT);
        brandRow.add(logo);
        form.add(brandRow);
        form.add(Box.createVerticalStrut(18));

        JLabel title = new JLabel("Welcome back");
        title.setFont(new Font("Segoe UI", Font.BOLD, 28));
        title.setForeground(Theme.TEXT_DARK);
        title.setAlignmentX(Component.LEFT_ALIGNMENT);
        form.add(title);

        JLabel sub = Theme.mutedLabel("Log in to continue. Choose your role first.");
        sub.setAlignmentX(Component.LEFT_ALIGNMENT);
        form.add(sub);
        form.add(Box.createVerticalStrut(16));

        // Role toggle pills
        roleGroup.add(adminBtn);
        roleGroup.add(doctorBtn);
        roleGroup.add(ownerBtn);
        ownerBtn.setSelected(true);

        JPanel roles = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        roles.setOpaque(false);
        roles.setAlignmentX(Component.LEFT_ALIGNMENT);
        roles.add(adminBtn);
        roles.add(doctorBtn);
        roles.add(ownerBtn);
        adminBtn.addActionListener(e -> fillDemoAccount(Role.ADMIN));
        doctorBtn.addActionListener(e -> fillDemoAccount(Role.DOCTOR));
        ownerBtn.addActionListener(e -> fillDemoAccount(Role.OWNER));
        form.add(roles);
        form.add(Box.createVerticalStrut(18));

        form.add(fieldLabel("Email"));
        form.add(Box.createVerticalStrut(5));
        Theme.styleField(emailField);
        emailField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        emailField.setAlignmentX(Component.LEFT_ALIGNMENT);
        form.add(emailField);
        form.add(Box.createVerticalStrut(14));

        form.add(fieldLabel("Password"));
        form.add(Box.createVerticalStrut(5));
        // Show / Hide Password toggle row!
        JPanel passRow = Theme.passwordFieldWithToggle(passField);
        passRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        passRow.setAlignmentX(Component.LEFT_ALIGNMENT);
        passField.addActionListener(e -> performLogin());
        form.add(passRow);
        form.add(Box.createVerticalStrut(8));

        errorLabel.setForeground(Theme.DANGER);
        errorLabel.setFont(Theme.FONT_SMALL);
        errorLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        form.add(errorLabel);
        form.add(Box.createVerticalStrut(10));

        JButton loginBtn = Theme.primaryButton("Log in");
        loginBtn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
        loginBtn.setAlignmentX(Component.LEFT_ALIGNMENT);
        loginBtn.addActionListener(e -> performLogin());
        form.add(loginBtn);
        getRootPane().setDefaultButton(loginBtn);
        form.add(Box.createVerticalStrut(12));

        hintLabel.setFont(Theme.FONT_SMALL);
        hintLabel.setForeground(Theme.TEXT_MUTED);
        hintLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        form.add(hintLabel);
        form.add(Box.createVerticalStrut(12));

        JPanel links = new JPanel(new FlowLayout(FlowLayout.LEFT, 4, 0));
        links.setOpaque(false);
        links.setAlignmentX(Component.LEFT_ALIGNMENT);
        links.add(Theme.mutedLabel("New to PawPal?"));
        links.add(linkButton("Create an account", () -> {
            new SignupFrame().setVisible(true);
            dispose();
        }));
        form.add(links);

        JButton backLink = linkButton("← Back to start", () -> {
            new LandingFrame().setVisible(true);
            dispose();
        });
        backLink.setAlignmentX(Component.LEFT_ALIGNMENT);
        form.add(backLink);

        form.add(Box.createVerticalGlue());
        JLabel dbLbl = new JLabel(Database.isConnected()
                ? "● MySQL Connected (" + Database.DB_NAME + ")"
                : "● MySQL offline — start XAMPP MySQL for database login");
        dbLbl.setFont(Theme.FONT_SMALL);
        dbLbl.setForeground(Database.isConnected() ? Theme.SUCCESS : Theme.WARNING);
        dbLbl.setAlignmentX(Component.LEFT_ALIGNMENT);
        form.add(dbLbl);

        // Right: original pink-lavender art panel
        JPanel artWrap = new JPanel(new BorderLayout());
        artWrap.setOpaque(false);
        artWrap.setPreferredSize(new Dimension(440, 0));
        artWrap.setBorder(new EmptyBorder(14, 0, 14, 14));
        artWrap.add(Theme.artPanel(
                "One cozy clinic<br>for every paw.",
                "Manage appointments, patients, doctors<br>and messages inside one MDI workspace."), BorderLayout.CENTER);

        shell.add(form, BorderLayout.CENTER);
        shell.add(artWrap, BorderLayout.EAST);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.BOTH;
        gbc.weightx = 1;
        gbc.weighty = 1;
        bg.add(shell, gbc);

        fillDemoAccount(Role.OWNER);
    }

    private Role selectedRole() {
        if (adminBtn.isSelected()) return Role.ADMIN;
        if (doctorBtn.isSelected()) return Role.DOCTOR;
        return Role.OWNER;
    }

    private void fillDemoAccount(Role r) {
        if (r == Role.ADMIN) {
            emailField.setText("admin@pawpal.local");
            hintLabel.setText("Demo Admin: admin@pawpal.local  /  demo123");
        } else if (r == Role.DOCTOR) {
            emailField.setText("doctor@pawpal.local");
            hintLabel.setText("Demo Doctor: doctor@pawpal.local  /  demo123");
        } else {
            emailField.setText("owner@pawpal.local");
            hintLabel.setText("Demo Owner: owner@pawpal.local  /  demo123");
        }
        passField.setText("demo123");
        errorLabel.setText(" ");
    }

    private JLabel fieldLabel(String text) {
        JLabel l = new JLabel(text);
        l.setFont(Theme.FONT_BOLD);
        l.setForeground(Theme.TEXT_DARK);
        l.setAlignmentX(Component.LEFT_ALIGNMENT);
        return l;
    }

    private JButton linkButton(String text, Runnable action) {
        JButton b = new JButton(text);
        b.setBorderPainted(false);
        b.setContentAreaFilled(false);
        b.setFocusPainted(false);
        b.setForeground(Theme.PRIMARY_DARK);
        b.setFont(Theme.FONT_BOLD);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.setBorder(new EmptyBorder(2, 2, 2, 2));
        b.addActionListener(e -> action.run());
        return b;
    }

    private void performLogin() {
        Role role = selectedRole();
        String email = emailField.getText().trim();
        String password = new String(passField.getPassword());

        if (!Validators.email(email)) {
            errorLabel.setText("Please enter a valid email address.");
            return;
        }
        if (!Validators.notBlank(password)) {
            errorLabel.setText("Please enter your password.");
            return;
        }

        User user = SampleData.authenticate(email, password, role);
        if (user == null) {
            errorLabel.setText("Invalid email, password, or role.");
            return;
        }

        Session.login(user.role, user.email, user.name, user.subtitle);
        dispose();
        new MainMdiFrame().setVisible(true);
    }
}
