package com.mycompany.pawpal.ui;

import com.mycompany.pawpal.ui.Theme.GradientPanel;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.geom.RoundRectangle2D;

/**
 * Restores the exact original PawPal landing screen ("Care that wags back.") in Swing.
 */
public class LandingFrame extends JFrame {

    public LandingFrame() {
        super("PawPal - Vet Care, Simplified");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1080, 680);
        setMinimumSize(new Dimension(880, 560));
        setLocationRelativeTo(null);

        GradientPanel bg = new GradientPanel(Theme.GRAD_PINK_LIGHT, Theme.GRAD_LAVENDER, 0);
        bg.setLayout(new GridBagLayout());
        bg.setBorder(new EmptyBorder(24, 24, 24, 24));
        setContentPane(bg);

        JPanel shell = new JPanel(new GridLayout(1, 2, 0, 0)) {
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
        shell.setPreferredSize(new Dimension(1020, 620));

        // Left: brand + hero copy + buttons + chips
        JPanel left = new JPanel();
        left.setOpaque(false);
        left.setLayout(new BoxLayout(left, BoxLayout.Y_AXIS));
        left.setBorder(new EmptyBorder(36, 44, 36, 36));

        JPanel brandRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        brandRow.setOpaque(false);
        brandRow.setAlignmentX(Component.LEFT_ALIGNMENT);
        brandRow.add(Theme.logoTile(44));
        JPanel brandText = new JPanel();
        brandText.setOpaque(false);
        brandText.setLayout(new BoxLayout(brandText, BoxLayout.Y_AXIS));
        JLabel logo = new JLabel("PawPal");
        logo.setFont(new Font("Segoe UI", Font.BOLD, 22));
        logo.setForeground(Theme.LOGO_TEXT);
        JLabel subLogo = new JLabel("VET CARE, SIMPLIFIED");
        subLogo.setFont(new Font("Segoe UI", Font.BOLD, 10));
        subLogo.setForeground(Theme.PRIMARY_DARK);
        brandText.add(logo);
        brandText.add(subLogo);
        brandRow.add(brandText);
        left.add(brandRow);

        left.add(Box.createVerticalGlue());

        JLabel title = new JLabel("<html>Care that<br>wags back.</html>");
        title.setFont(new Font("Segoe UI", Font.BOLD, 42));
        title.setForeground(Theme.TEXT_DARK);
        title.setAlignmentX(Component.LEFT_ALIGNMENT);
        left.add(title);
        left.add(Box.createVerticalStrut(14));

        JLabel desc = new JLabel("<html><body style='width:340px'>Book vet visits, follow doctor notes and keep every pet happy. One cozy place for pet parents, doctors and clinic admins.</body></html>");
        desc.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        desc.setForeground(Theme.TEXT_MUTED);
        desc.setAlignmentX(Component.LEFT_ALIGNMENT);
        left.add(desc);
        left.add(Box.createVerticalStrut(24));

        JPanel btns = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0));
        btns.setOpaque(false);
        btns.setAlignmentX(Component.LEFT_ALIGNMENT);
        JButton signupBtn = Theme.primaryButton("Create account");
        signupBtn.addActionListener(e -> {
            new SignupFrame().setVisible(true);
            dispose();
        });
        JButton loginBtn = Theme.secondaryButton("Log in");
        loginBtn.addActionListener(e -> {
            new LoginFrame().setVisible(true);
            dispose();
        });
        btns.add(signupBtn);
        btns.add(loginBtn);
        left.add(btns);
        left.add(Box.createVerticalStrut(20));

        JPanel chips = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        chips.setOpaque(false);
        chips.setAlignmentX(Component.LEFT_ALIGNMENT);
        chips.add(Theme.chip("Easy booking", Theme.BG_BADGE, Theme.PRIMARY_DARK));
        chips.add(Theme.chip("Doctor notes", new Color(0xE0, 0xEE, 0xFF), new Color(0x1D, 0x4E, 0x89)));
        chips.add(Theme.chip("No overlaps", Theme.SUCCESS_BG, Theme.SUCCESS));
        left.add(chips);

        left.add(Box.createVerticalGlue());

        // Right: pastel artwork panel
        JPanel art = Theme.artPanel(
                "Happy pets,<br>organized clinics.",
                "Appointments, medical notes & live chat<br>powered by Java Swing MDI & XAMPP MySQL.");
        JPanel artWrap = new JPanel(new BorderLayout());
        artWrap.setOpaque(false);
        artWrap.setBorder(new EmptyBorder(14, 0, 14, 14));
        artWrap.add(art, BorderLayout.CENTER);

        shell.add(left);
        shell.add(artWrap);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.BOTH;
        gbc.weightx = 1;
        gbc.weighty = 1;
        bg.add(shell, gbc);
    }
}
