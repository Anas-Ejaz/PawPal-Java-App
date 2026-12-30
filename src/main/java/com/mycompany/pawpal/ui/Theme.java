package com.mycompany.pawpal.ui;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.geom.RoundRectangle2D;

/**
 * Restores the exact original PawPal UI/UX design tokens in Java Swing:
 *  - Soft pink-to-lavender pastel gradients (#FFD6E8 -> #E9DDFF)
 *  - Magenta primary pills (#D1236B -> #E24A85)
 *  - Plum hero headings (#4A0D3A)
 *  - Crisp white rounded cards with soft blush borders (#FDE0EE)
 *  - White sidebar with blush profile card (#FFF0F7)
 */
public final class Theme {
    private Theme() {}

    // ===== Original PawPal Palette (from pawpal.css) =====
    public static final Color GRAD_PINK_LIGHT = new Color(0xFF, 0xD6, 0xE8); // #FFD6E8
    public static final Color GRAD_LAVENDER   = new Color(0xE9, 0xDD, 0xFF); // #E9DDFF
    public static final Color HERO_PINK       = new Color(0xFF, 0xC9, 0xE0); // #FFC9E0
    public static final Color HERO_PEACH      = new Color(0xFF, 0xD6, 0xD6); // #FFD6D6
    public static final Color HERO_LAVENDER   = new Color(0xE6, 0xD5, 0xFF); // #E6D5FF

    public static final Color PRIMARY         = new Color(0xD1, 0x23, 0x6B); // #D1236B
    public static final Color PRIMARY_LIGHT   = new Color(0xE2, 0x4A, 0x85); // #E24A85
    public static final Color PRIMARY_DARK    = new Color(0xA3, 0x12, 0x4F); // #A3124F
    public static final Color LOGO_TEXT       = new Color(0xC0, 0x17, 0x6A); // #C0176A
    public static final Color LOGO_PINK_A     = new Color(0xFF, 0x8F, 0xB0); // #FF8FB0
    public static final Color LOGO_PINK_B     = new Color(0xFF, 0x6F, 0x9C); // #FF6F9C
    public static final Color PLUM            = new Color(0x4A, 0x0D, 0x3A); // #4A0D3A

    public static final Color ACCENT          = new Color(0xE2, 0x4A, 0x85); // #E24A85
    public static final Color SUCCESS         = new Color(0x0B, 0x5D, 0x3B); // #0B5D3B
    public static final Color SUCCESS_BG      = new Color(0xDC, 0xF7, 0xEA); // #DCF7EA
    public static final Color DANGER          = new Color(0xC0, 0x17, 0x6A); // #C0176A
    public static final Color WARNING         = new Color(0x7A, 0x4A, 0x00); // #7A4A00
    public static final Color WARNING_BG      = new Color(0xFF, 0xF1, 0xC9); // #FFF1C9

    public static final Color BG_DESKTOP      = new Color(0xFF, 0xFA, 0xFC); // #FFFAFC
    public static final Color BG_PANEL        = new Color(0xFF, 0xFA, 0xFC); // #FFFAFC
    public static final Color BG_CARD         = Color.WHITE;
    public static final Color BG_SOFT         = new Color(0xFF, 0xF0, 0xF7); // #FFF0F7
    public static final Color BG_BADGE        = new Color(0xFF, 0xE0, 0xEE); // #FFE0EE
    public static final Color BG_SIDEBAR      = Color.WHITE;

    public static final Color TEXT_DARK       = new Color(0x1F, 0x24, 0x37); // #1F2437
    public static final Color TEXT_MUTED      = new Color(0x6B, 0x6F, 0x85); // #6B6F85
    public static final Color BORDER          = new Color(0xFD, 0xE0, 0xEE); // #FDE0EE
    public static final Color BORDER_STRONG   = new Color(0xFB, 0xCF, 0xE3); // #FBCFE3

    public static final Font FONT_TITLE  = new Font("Segoe UI", Font.BOLD, 22);
    public static final Font FONT_HEADER = new Font("Segoe UI", Font.BOLD, 15);
    public static final Font FONT_BODY   = new Font("Segoe UI", Font.PLAIN, 13);
    public static final Font FONT_SMALL  = new Font("Segoe UI", Font.PLAIN, 11);
    public static final Font FONT_BOLD   = new Font("Segoe UI", Font.BOLD, 13);

    // ===== Gradient / Rounded Panels =====

    /** Background panel with the signature PawPal pink-to-lavender diagonal gradient. */
    public static class GradientPanel extends JPanel {
        private final Color c1, c2;
        private final int radius;

        public GradientPanel(Color c1, Color c2, int radius) {
            this.c1 = c1;
            this.c2 = c2;
            this.radius = radius;
            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setPaint(new GradientPaint(0, 0, c1, getWidth(), getHeight(), c2));
            if (radius > 0) g2.fill(new RoundRectangle2D.Double(0, 0, getWidth(), getHeight(), radius, radius));
            else g2.fillRect(0, 0, getWidth(), getHeight());
            g2.dispose();
            super.paintComponent(g);
        }
    }

    /** Soft pink gradient artwork panel used on Landing, Login, and Signup screens. */
    public static JPanel artPanel(String headline, String caption) {
        JPanel p = new GradientPanel(HERO_PINK, HERO_LAVENDER, 24) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                // Decorative translucent circles
                g2.setColor(new Color(255, 255, 255, 90));
                g2.fillOval(getWidth() - 180, -60, 240, 240);
                g2.fillOval(-70, getHeight() - 190, 230, 230);
                g2.setColor(new Color(255, 255, 255, 130));
                int cx = getWidth() / 2;
                int cy = getHeight() / 2 - 20;
                drawPaw(g2, cx, cy, 56, new Color(209, 35, 107, 50));
                g2.dispose();
            }
        };
        p.setLayout(new GridBagLayout());
        JPanel inner = new JPanel();
        inner.setOpaque(false);
        inner.setLayout(new BoxLayout(inner, BoxLayout.Y_AXIS));
        inner.setBorder(new EmptyBorder(24, 28, 24, 28));

        JLabel title = new JLabel("<html><center>" + headline + "</center></html>", SwingConstants.CENTER);
        title.setFont(new Font("Segoe UI", Font.BOLD, 24));
        title.setForeground(PLUM);
        title.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel sub = new JLabel("<html><center>" + caption + "</center></html>", SwingConstants.CENTER);
        sub.setFont(FONT_BODY);
        sub.setForeground(PLUM);
        sub.setAlignmentX(Component.CENTER_ALIGNMENT);

        inner.add(title);
        inner.add(Box.createVerticalStrut(10));
        inner.add(sub);
        p.add(inner);
        return p;
    }

    /** Pink gradient rounded logo tile with a crisp drawn paw icon. */
    public static JComponent logoTile(int size) {
        JComponent tile = new JComponent() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setPaint(new GradientPaint(0, 0, LOGO_PINK_A, getWidth(), getHeight(), LOGO_PINK_B));
                g2.fill(new RoundRectangle2D.Double(0, 0, getWidth(), getHeight(), size * 0.34, size * 0.34));
                drawPaw(g2, getWidth() / 2, getHeight() / 2 + 2, (int) (size * 0.30), Color.WHITE);
                g2.dispose();
            }
        };
        tile.setPreferredSize(new Dimension(size, size));
        tile.setMinimumSize(new Dimension(size, size));
        tile.setMaximumSize(new Dimension(size, size));
        return tile;
    }

    public static void drawPaw(Graphics2D g2, int cx, int cy, int r, Color color) {
        g2.setColor(color);
        g2.fillOval(cx - r / 2, cy - r / 4, r, (int) (r * 0.82));
        int tr = Math.max(4, r / 3);
        g2.fillOval(cx - r + tr / 3, cy - r / 2 - tr / 2, tr, (int) (tr * 1.15));
        g2.fillOval(cx - tr / 2 - r / 5, cy - r + tr / 4, tr, (int) (tr * 1.15));
        g2.fillOval(cx + r / 5 - tr / 3, cy - r + tr / 4, tr, (int) (tr * 1.15));
        g2.fillOval(cx + r - tr - tr / 4, cy - r / 2 - tr / 2, tr, (int) (tr * 1.15));
    }

    // ===== Rounded Pill Buttons (matching .btn-primary / .btn-outline) =====

    public static JButton primaryButton(String text) {
        return pillGradientButton(text, PRIMARY, PRIMARY_LIGHT, Color.WHITE);
    }

    public static JButton successButton(String text) {
        return pillGradientButton(text, new Color(0x16, 0x8F, 0x5D), new Color(0x28, 0xB0, 0x76), Color.WHITE);
    }

    public static JButton dangerButton(String text) {
        return pillGradientButton(text, new Color(0xB8, 0x1D, 0x4E), new Color(0xDE, 0x3C, 0x6D), Color.WHITE);
    }

    private static JButton pillGradientButton(String text, Color c1, Color c2, Color fg) {
        JButton b = new JButton(text) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                Color a = getModel().isPressed() ? c1.darker() : c1;
                Color bCol = getModel().isRollover() ? c2.brighter() : c2;
                g2.setPaint(new GradientPaint(0, 0, a, getWidth(), 0, bCol));
                g2.fill(new RoundRectangle2D.Double(0, 0, getWidth(), getHeight(), getHeight(), getHeight()));
                g2.dispose();
                super.paintComponent(g);
            }
        };
        b.setContentAreaFilled(false);
        b.setOpaque(false);
        b.setBorderPainted(false);
        b.setFocusPainted(false);
        b.setForeground(fg);
        b.setFont(FONT_BOLD);
        b.setBorder(new EmptyBorder(10, 20, 10, 20));
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return b;
    }

    public static JButton secondaryButton(String text) {
        JButton b = new JButton(text) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(getModel().isRollover() ? BG_SOFT : Color.WHITE);
                g2.fill(new RoundRectangle2D.Double(0, 0, getWidth() - 1, getHeight() - 1, getHeight(), getHeight()));
                g2.setColor(BORDER_STRONG);
                g2.setStroke(new BasicStroke(1.5f));
                g2.draw(new RoundRectangle2D.Double(1, 1, getWidth() - 3, getHeight() - 3, getHeight(), getHeight()));
                g2.dispose();
                super.paintComponent(g);
            }
        };
        b.setContentAreaFilled(false);
        b.setOpaque(false);
        b.setBorderPainted(false);
        b.setFocusPainted(false);
        b.setForeground(PRIMARY_DARK);
        b.setFont(FONT_BOLD);
        b.setBorder(new EmptyBorder(9, 18, 9, 18));
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return b;
    }

    /** Pill role toggle button matching `.role-btn` in the original FXML. */
    public static JToggleButton roleToggle(String text) {
        JToggleButton tb = new JToggleButton(text) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                if (isSelected()) {
                    g2.setPaint(new GradientPaint(0, 0, PRIMARY, getWidth(), 0, PRIMARY_LIGHT));
                    g2.fill(new RoundRectangle2D.Double(0, 0, getWidth(), getHeight(), getHeight(), getHeight()));
                    setForeground(Color.WHITE);
                } else {
                    g2.setColor(getModel().isRollover() ? BG_SOFT : Color.WHITE);
                    g2.fill(new RoundRectangle2D.Double(0, 0, getWidth() - 1, getHeight() - 1, getHeight(), getHeight()));
                    g2.setColor(BORDER_STRONG);
                    g2.setStroke(new BasicStroke(1.5f));
                    g2.draw(new RoundRectangle2D.Double(1, 1, getWidth() - 3, getHeight() - 3, getHeight(), getHeight()));
                    setForeground(PRIMARY_DARK);
                }
                g2.dispose();
                super.paintComponent(g);
            }
        };
        tb.setContentAreaFilled(false);
        tb.setOpaque(false);
        tb.setBorderPainted(false);
        tb.setFocusPainted(false);
        tb.setFont(FONT_BOLD);
        tb.setBorder(new EmptyBorder(8, 16, 8, 16));
        tb.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return tb;
    }

    public static JLabel chip(String text, Color bg, Color fg) {
        JLabel l = new JLabel(text) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(bg);
                g2.fill(new RoundRectangle2D.Double(0, 0, getWidth(), getHeight(), getHeight(), getHeight()));
                g2.dispose();
                super.paintComponent(g);
            }
        };
        l.setOpaque(false);
        l.setForeground(fg);
        l.setFont(new Font("Segoe UI", Font.BOLD, 12));
        l.setBorder(new EmptyBorder(5, 13, 5, 13));
        return l;
    }

    // ===== Cards, Fields & Password Show/Hide Toggle =====

    public static JPanel cardPanel() {
        JPanel p = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(BG_CARD);
                g2.fill(new RoundRectangle2D.Double(0, 0, getWidth() - 1, getHeight() - 1, 20, 20));
                g2.setColor(BORDER);
                g2.draw(new RoundRectangle2D.Double(0, 0, getWidth() - 1, getHeight() - 1, 20, 20));
                g2.dispose();
            }
        };
        p.setOpaque(false);
        p.setBorder(new EmptyBorder(16, 18, 16, 18));
        return p;
    }

    public static JPanel statCard(String title, String value, String subtitle, Color accent) {
        JPanel card = cardPanel();
        card.setLayout(new BorderLayout(4, 4));
        card.setBackground(BG_SOFT);
        JLabel t = new JLabel(title);
        t.setFont(new Font("Segoe UI", Font.BOLD, 11));
        t.setForeground(PLUM);
        JLabel v = new JLabel(value);
        v.setFont(new Font("Segoe UI", Font.BOLD, 26));
        v.setForeground(PLUM);
        JLabel s = new JLabel(subtitle);
        s.setFont(FONT_SMALL);
        s.setForeground(accent);
        card.add(t, BorderLayout.NORTH);
        card.add(v, BorderLayout.CENTER);
        card.add(s, BorderLayout.SOUTH);
        return card;
    }

    public static void styleField(JTextField field) {
        field.setFont(FONT_BODY);
        field.setBackground(BG_SOFT);
        field.setForeground(TEXT_DARK);
        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_STRONG, 1, true),
                new EmptyBorder(7, 11, 7, 11)
        ));
    }

    /**
     * Builds a password field row with a clean Show / Hide toggle button right beside it.
     */
    public static JPanel passwordFieldWithToggle(JPasswordField passField) {
        styleField(passField);
        char defaultEcho = passField.getEchoChar();

        JButton toggle = new JButton("Show");
        toggle.setFont(new Font("Segoe UI", Font.BOLD, 12));
        toggle.setForeground(PRIMARY_DARK);
        toggle.setBackground(BG_BADGE);
        toggle.setFocusPainted(false);
        toggle.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_STRONG, 1, true),
                new EmptyBorder(6, 12, 6, 12)
        ));
        toggle.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        toggle.addActionListener(e -> {
            if (passField.getEchoChar() == 0) {
                passField.setEchoChar(defaultEcho);
                toggle.setText("Show");
            } else {
                passField.setEchoChar((char) 0);
                toggle.setText("Hide");
            }
        });

        JPanel row = new JPanel(new BorderLayout(6, 0));
        row.setOpaque(false);
        row.add(passField, BorderLayout.CENTER);
        row.add(toggle, BorderLayout.EAST);
        return row;
    }

    public static JLabel titleLabel(String text) {
        JLabel l = new JLabel(text);
        l.setFont(FONT_TITLE);
        l.setForeground(TEXT_DARK);
        return l;
    }

    public static JLabel mutedLabel(String text) {
        JLabel l = new JLabel(text);
        l.setFont(FONT_BODY);
        l.setForeground(TEXT_MUTED);
        return l;
    }

    public static void styleTable(JTable table) {
        table.setRowHeight(30);
        table.setFont(FONT_BODY);
        table.getTableHeader().setFont(FONT_BOLD);
        table.getTableHeader().setBackground(BG_SOFT);
        table.getTableHeader().setForeground(PLUM);
        table.setSelectionBackground(BG_BADGE);
        table.setSelectionForeground(PLUM);
        table.setGridColor(BORDER);
    }

    public static void showInfo(Component parent, String msg) {
        JOptionPane.showMessageDialog(parent, msg, "PawPal", JOptionPane.INFORMATION_MESSAGE);
    }

    public static void showError(Component parent, String msg) {
        JOptionPane.showMessageDialog(parent, msg, "PawPal - Notice", JOptionPane.ERROR_MESSAGE);
    }

    public static boolean confirm(Component parent, String msg) {
        return JOptionPane.showConfirmDialog(parent, msg, "Confirm", JOptionPane.YES_NO_OPTION)
                == JOptionPane.YES_OPTION;
    }

    public static void installLookAndFeel() {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {}
    }
}
