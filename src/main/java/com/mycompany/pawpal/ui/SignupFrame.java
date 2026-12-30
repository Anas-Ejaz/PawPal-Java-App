package com.mycompany.pawpal.ui;

import com.mycompany.pawpal.data.SampleData;
import com.mycompany.pawpal.model.Role;
import com.mycompany.pawpal.ui.Theme.GradientPanel;
import com.mycompany.pawpal.util.Validators;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.geom.RoundRectangle2D;

/**
 * Restores the exact original PawPal Signup screen (pink/lavender split design,
 * role pill toggles, specialty toggle, confirm password, terms checkbox)
 * + adds Show / Hide Password toggle buttons on both password fields.
 */
public class SignupFrame extends JFrame {

    private final ButtonGroup roleGroup = new ButtonGroup();
    private final JToggleButton ownerBtn = Theme.roleToggle("Pet Owner");
    private final JToggleButton doctorBtn = Theme.roleToggle("Doctor");

    private final JTextField nameField = new JTextField(20);
    private final JTextField emailField = new JTextField(20);
    private final JTextField specialtyField = new JTextField("General Medicine", 20);
    private final JPanel specialtyBox = new JPanel();
    private final JPasswordField passField = new JPasswordField(20);
    private final JPasswordField confirmField = new JPasswordField(20);
    private final JCheckBox termsBox = new JCheckBox("I agree to the terms and privacy policy");
    private final JLabel errorLabel = new JLabel(" ");

    public SignupFrame() {
        super("PawPal - Create Account");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1060, 740);
        setMinimumSize(new Dimension(880, 620));
        setLocationRelativeTo(null);

        GradientPanel bg = new GradientPanel(Theme.GRAD_PINK_LIGHT, Theme.GRAD_LAVENDER, 0);
        bg.setLayout(new GridBagLayout());
        bg.setBorder(new EmptyBorder(20, 24, 20, 24));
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

        JPanel form = new JPanel();
        form.setOpaque(false);
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));
        form.setBorder(new EmptyBorder(26, 48, 22, 40));

        JPanel brandRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        brandRow.setOpaque(false);
        brandRow.setAlignmentX(Component.LEFT_ALIGNMENT);
        brandRow.add(Theme.logoTile(38));
        JLabel logo = new JLabel("PawPal");
        logo.setFont(new Font("Segoe UI", Font.BOLD, 22));
        logo.setForeground(Theme.LOGO_TEXT);
        brandRow.add(logo);
        form.add(brandRow);
        form.add(Box.createVerticalStrut(12));

        JLabel title = new JLabel("Create your account");
        title.setFont(new Font("Segoe UI", Font.BOLD, 26));
        title.setForeground(Theme.TEXT_DARK);
        title.setAlignmentX(Component.LEFT_ALIGNMENT);
        form.add(title);

        JLabel sub = Theme.mutedLabel("Join PawPal as a pet parent or a doctor.");
        sub.setAlignmentX(Component.LEFT_ALIGNMENT);
        form.add(sub);
        form.add(Box.createVerticalStrut(12));

        roleGroup.add(ownerBtn);
        roleGroup.add(doctorBtn);
        ownerBtn.setSelected(true);
        JPanel roles = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        roles.setOpaque(false);
        roles.setAlignmentX(Component.LEFT_ALIGNMENT);
        roles.add(ownerBtn);
        roles.add(doctorBtn);
        ownerBtn.addActionListener(e -> toggleSpecialty());
        doctorBtn.addActionListener(e -> toggleSpecialty());
        form.add(roles);
        form.add(Box.createVerticalStrut(12));

        form.add(fieldLabel("Full name"));
        form.add(Box.createVerticalStrut(4));
        Theme.styleField(nameField);
        nameField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        nameField.setAlignmentX(Component.LEFT_ALIGNMENT);
        form.add(nameField);
        form.add(Box.createVerticalStrut(10));

        form.add(fieldLabel("Email"));
        form.add(Box.createVerticalStrut(4));
        Theme.styleField(emailField);
        emailField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        emailField.setAlignmentX(Component.LEFT_ALIGNMENT);
        form.add(emailField);
        form.add(Box.createVerticalStrut(10));

        specialtyBox.setOpaque(false);
        specialtyBox.setLayout(new BoxLayout(specialtyBox, BoxLayout.Y_AXIS));
        specialtyBox.setAlignmentX(Component.LEFT_ALIGNMENT);
        specialtyBox.add(fieldLabel("Specialty"));
        specialtyBox.add(Box.createVerticalStrut(4));
        Theme.styleField(specialtyField);
        specialtyField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        specialtyField.setAlignmentX(Component.LEFT_ALIGNMENT);
        specialtyBox.add(specialtyField);
        specialtyBox.add(Box.createVerticalStrut(10));
        specialtyBox.setVisible(false);
        form.add(specialtyBox);

        form.add(fieldLabel("Password"));
        form.add(Box.createVerticalStrut(4));
        JPanel passRow = Theme.passwordFieldWithToggle(passField);
        passRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        passRow.setAlignmentX(Component.LEFT_ALIGNMENT);
        form.add(passRow);
        form.add(Box.createVerticalStrut(10));

        form.add(fieldLabel("Confirm password"));
        form.add(Box.createVerticalStrut(4));
        JPanel confirmRow = Theme.passwordFieldWithToggle(confirmField);
        confirmRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        confirmRow.setAlignmentX(Component.LEFT_ALIGNMENT);
        form.add(confirmRow);
        form.add(Box.createVerticalStrut(8));

        termsBox.setOpaque(false);
        termsBox.setFont(Theme.FONT_SMALL);
        termsBox.setForeground(Theme.TEXT_DARK);
        termsBox.setAlignmentX(Component.LEFT_ALIGNMENT);
        form.add(termsBox);
        form.add(Box.createVerticalStrut(6));

        errorLabel.setForeground(Theme.DANGER);
        errorLabel.setFont(Theme.FONT_SMALL);
        errorLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        form.add(errorLabel);
        form.add(Box.createVerticalStrut(8));

        JButton createBtn = Theme.primaryButton("Create account");
        createBtn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        createBtn.setAlignmentX(Component.LEFT_ALIGNMENT);
        createBtn.addActionListener(e -> createAccount());
        form.add(createBtn);
        form.add(Box.createVerticalStrut(10));

        JPanel links = new JPanel(new FlowLayout(FlowLayout.LEFT, 4, 0));
        links.setOpaque(false);
        links.setAlignmentX(Component.LEFT_ALIGNMENT);
        links.add(Theme.mutedLabel("Already have an account?"));
        links.add(linkButton("Log in", () -> {
            new LoginFrame().setVisible(true);
            dispose();
        }));
        form.add(links);

        JButton backBtn = linkButton("← Back to start", () -> {
            new LandingFrame().setVisible(true);
            dispose();
        });
        backBtn.setAlignmentX(Component.LEFT_ALIGNMENT);
        form.add(backBtn);

        JScrollPane scroll = new JScrollPane(form);
        scroll.setBorder(null);
        scroll.setOpaque(false);
        scroll.getViewport().setOpaque(false);

        JPanel artWrap = new JPanel(new BorderLayout());
        artWrap.setOpaque(false);
        artWrap.setPreferredSize(new Dimension(440, 0));
        artWrap.setBorder(new EmptyBorder(14, 0, 14, 14));
        artWrap.add(Theme.artPanel(
                "Join the PawPal<br>family today.",
                "Pet owners track visits & health;<br>doctors manage schedules & notes."), BorderLayout.CENTER);

        shell.add(scroll, BorderLayout.CENTER);
        shell.add(artWrap, BorderLayout.EAST);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.BOTH;
        gbc.weightx = 1;
        gbc.weighty = 1;
        bg.add(shell, gbc);
    }

    private void toggleSpecialty() {
        specialtyBox.setVisible(doctorBtn.isSelected());
        revalidate();
        repaint();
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

    private void createAccount() {
        Role role = doctorBtn.isSelected() ? Role.DOCTOR : Role.OWNER;
        String name = nameField.getText().trim();
        String email = emailField.getText().trim();
        String password = new String(passField.getPassword());
        String confirm = new String(confirmField.getPassword());
        String specialty = specialtyField.getText().trim();

        if (!Validators.notBlank(name)) { errorLabel.setText("Please enter your full name."); return; }
        if (!Validators.email(email)) { errorLabel.setText("Please enter a valid email address."); return; }
        if (role == Role.DOCTOR && !Validators.notBlank(specialty)) {
            errorLabel.setText("Please enter your veterinary specialty.");
            return;
        }
        if (!Validators.password(password)) { errorLabel.setText("Password must be at least 6 characters."); return; }
        if (!password.equals(confirm)) { errorLabel.setText("Passwords do not match."); return; }
        if (!termsBox.isSelected()) { errorLabel.setText("Please agree to the terms and privacy policy."); return; }

        String err = SampleData.register(role, name, email, password, specialty);
        if (err != null) {
            errorLabel.setText(err);
            return;
        }

        Theme.showInfo(this, "Account created successfully! You can now log in.");
        new LoginFrame().setVisible(true);
        dispose();
    }
}
