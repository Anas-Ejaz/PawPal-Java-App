package com.mycompany.pawpal.ui;

import com.mycompany.pawpal.data.Database;
import com.mycompany.pawpal.data.SampleData;
import com.mycompany.pawpal.model.Role;
import com.mycompany.pawpal.ui.frames.*;
import com.mycompany.pawpal.util.Session;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.geom.RoundRectangle2D;
import java.beans.PropertyVetoException;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

/**
 * Main MDI (Multiple Document Interface) parent window styled to match
 * the exact original PawPal UI/UX:
 *  - Crisp white sidebar with #FDE0EE border, pink gradient logo tile & active nav pill
 *  - Soft blush (#FFF0F7) profile card & outline pill Log out button
 *  - Pastel pink-to-lavender gradient JDesktopPane workspace
 *  - Classic MDI Window menu (Cascade, Tile H/V, Minimize All, Close All)
 */
public class MainMdiFrame extends JFrame {

    private final JDesktopPane desktop = new JDesktopPane() {
        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setPaint(new GradientPaint(0, 0, Theme.GRAD_PINK_LIGHT, getWidth(), getHeight(), Theme.GRAD_LAVENDER));
            g2.fillRect(0, 0, getWidth(), getHeight());
            g2.dispose();
        }
    };
    private final JLabel statusDbLabel = new JLabel();
    private final JLabel statusWindowsLabel = new JLabel("Open windows: 0");
    private final JMenu windowMenu = new JMenu("Window");
    private final List<NavPillButton> navButtons = new ArrayList<>();
    private String activeNavKey = "Dashboard";

    public MainMdiFrame() {
        super("PawPal - Vet Care, Simplified (" + Session.role() + " MDI)");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1280, 780);
        setMinimumSize(new Dimension(980, 620));
        setLocationRelativeTo(null);

        desktop.setDragMode(JDesktopPane.OUTLINE_DRAG_MODE);
        setJMenuBar(buildMenuBar());

        JPanel root = new JPanel(new BorderLayout());
        root.add(buildSidebar(), BorderLayout.WEST);
        root.add(desktop, BorderLayout.CENTER);
        root.add(buildStatusBar(), BorderLayout.SOUTH);
        setContentPane(root);

        openFrame("Dashboard", () -> new DashboardFrame(this));
        updateStatusBar();
    }

    // ==================== MENU BAR (Classic MDI) ====================

    private JMenuBar buildMenuBar() {
        JMenuBar bar = new JMenuBar();
        bar.setBackground(Color.WHITE);
        bar.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, Theme.BORDER));

        JMenu fileMenu = new JMenu("File");
        JMenuItem refreshItem = new JMenuItem("Refresh from MySQL");
        refreshItem.addActionListener(e -> refreshAllFrames());
        JMenuItem dbStatusItem = new JMenuItem("Database Connection Status");
        dbStatusItem.addActionListener(e -> showDatabaseStatus());
        JMenuItem logoutItem = new JMenuItem("Log out");
        logoutItem.addActionListener(e -> logout());
        JMenuItem exitItem = new JMenuItem("Exit");
        exitItem.addActionListener(e -> System.exit(0));
        fileMenu.add(refreshItem);
        fileMenu.add(dbStatusItem);
        fileMenu.addSeparator();
        fileMenu.add(logoutItem);
        fileMenu.add(exitItem);
        bar.add(fileMenu);

        JMenu featuresMenu = new JMenu("Features");
        addMenuItem(featuresMenu, "Dashboard", () -> new DashboardFrame(this));
        Role r = Session.role();
        if (r == Role.OWNER) {
            addMenuItem(featuresMenu, "My Pets (CRUD)", () -> new PetsFrame(this));
            addMenuItem(featuresMenu, "Pet Profile", PetProfileFrame::new);
            addMenuItem(featuresMenu, "Book Appointment", BookAppointmentFrame::new);
            addMenuItem(featuresMenu, "My Appointments", AppointmentsFrame::new);
            addMenuItem(featuresMenu, "Medical Notes", MedicalNotesFrame::new);
            addMenuItem(featuresMenu, "Chat / Messages", ChatFrame::new);
        } else if (r == Role.DOCTOR) {
            addMenuItem(featuresMenu, "Pending Requests", DoctorRequestsFrame::new);
            addMenuItem(featuresMenu, "Today's Schedule", DoctorScheduleFrame::new);
            addMenuItem(featuresMenu, "Patients", PatientsListFrame::new);
            addMenuItem(featuresMenu, "Medical Notes", MedicalNotesFrame::new);
            addMenuItem(featuresMenu, "Chat / Messages", ChatFrame::new);
        } else if (r == Role.ADMIN) {
            addMenuItem(featuresMenu, "Manage Doctors", AdminDoctorsFrame::new);
            addMenuItem(featuresMenu, "Manage Patients", () -> new PetsFrame(this));
            addMenuItem(featuresMenu, "Schedule Grid", AdminScheduleGridFrame::new);
            addMenuItem(featuresMenu, "Owners Directory", AdminOwnersFrame::new);
            addMenuItem(featuresMenu, "Reports & Charts", ReportsFrame::new);
            addMenuItem(featuresMenu, "Chat / Messages", ChatFrame::new);
        }
        featuresMenu.addSeparator();
        addMenuItem(featuresMenu, "Settings", SettingsFrame::new);
        bar.add(featuresMenu);

        rebuildWindowMenu();
        bar.add(windowMenu);

        JMenu helpMenu = new JMenu("Help");
        JMenuItem helpItem = new JMenuItem("Help & FAQ");
        helpItem.addActionListener(e -> openFrame("Help & FAQ", HelpFrame::new));
        JMenuItem aboutItem = new JMenuItem("About PawPal MDI");
        aboutItem.addActionListener(e -> Theme.showInfo(this,
                "PawPal Veterinary Clinic - Java Swing MDI Application\n"
                        + "Architecture: JFrame + JDesktopPane + JInternalFrame\n"
                        + "Database: XAMPP MySQL ('pawpal') with separate doctors & patients tables\n"
                        + "Chat: MySQL-backed messaging between Owners & Doctors"));
        helpMenu.add(helpItem);
        helpMenu.add(aboutItem);
        bar.add(helpMenu);

        return bar;
    }

    private void addMenuItem(JMenu menu, String label, Supplier<BaseInternalFrame> factory) {
        JMenuItem item = new JMenuItem(label);
        item.addActionListener(e -> openFrame(label, factory));
        menu.add(item);
    }

    private void rebuildWindowMenu() {
        windowMenu.removeAll();
        JMenuItem cascade = new JMenuItem("Cascade Windows");
        cascade.addActionListener(e -> cascadeWindows());
        JMenuItem tileH = new JMenuItem("Tile Horizontally");
        tileH.addActionListener(e -> tileWindows(true));
        JMenuItem tileV = new JMenuItem("Tile Vertically");
        tileV.addActionListener(e -> tileWindows(false));
        JMenuItem minAll = new JMenuItem("Minimize All");
        minAll.addActionListener(e -> minimizeAllWindows());
        JMenuItem closeAll = new JMenuItem("Close All");
        closeAll.addActionListener(e -> closeAllWindows());
        windowMenu.add(cascade);
        windowMenu.add(tileH);
        windowMenu.add(tileV);
        windowMenu.add(minAll);
        windowMenu.add(closeAll);

        JInternalFrame[] frames = desktop.getAllFrames();
        if (frames.length > 0) {
            windowMenu.addSeparator();
            for (JInternalFrame f : frames) {
                JMenuItem mi = new JMenuItem(f.getTitle());
                mi.addActionListener(e -> bringToFront(f));
                windowMenu.add(mi);
            }
        }
    }

    // ==================== ORIGINAL WHITE SIDEBAR ====================

    private JPanel buildSidebar() {
        JPanel side = new JPanel();
        side.setBackground(Color.WHITE);
        side.setPreferredSize(new Dimension(232, 0));
        side.setLayout(new BoxLayout(side, BoxLayout.Y_AXIS));
        side.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 0, 1, Theme.BORDER),
                new EmptyBorder(18, 14, 16, 14)
        ));

        // Logo header (matches original logo-tile + logo-text + logo-sub)
        JPanel logoRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        logoRow.setOpaque(false);
        logoRow.setAlignmentX(Component.LEFT_ALIGNMENT);
        logoRow.add(Theme.logoTile(42));
        JPanel logoText = new JPanel();
        logoText.setOpaque(false);
        logoText.setLayout(new BoxLayout(logoText, BoxLayout.Y_AXIS));
        JLabel title = new JLabel("PawPal");
        title.setFont(new Font("Segoe UI", Font.BOLD, 21));
        title.setForeground(Theme.LOGO_TEXT);
        JLabel sub = new JLabel("VET CARE, SIMPLIFIED");
        sub.setFont(new Font("Segoe UI", Font.BOLD, 9));
        sub.setForeground(Theme.PRIMARY_DARK);
        logoText.add(title);
        logoText.add(sub);
        logoRow.add(logoText);
        side.add(logoRow);
        side.add(Box.createVerticalStrut(18));

        // Navigation pill buttons
        addNavButton(side, "Dashboard", () -> new DashboardFrame(this));
        Role r = Session.role();
        if (r == Role.OWNER) {
            addNavButton(side, "My Pets (CRUD)", () -> new PetsFrame(this));
            addNavButton(side, "Pet Profile", PetProfileFrame::new);
            addNavButton(side, "Book Appointment", BookAppointmentFrame::new);
            addNavButton(side, "My Appointments", AppointmentsFrame::new);
            addNavButton(side, "Medical Notes", MedicalNotesFrame::new);
            addNavButton(side, "Chat / Messages", ChatFrame::new);
        } else if (r == Role.DOCTOR) {
            addNavButton(side, "Pending Requests", DoctorRequestsFrame::new);
            addNavButton(side, "Today's Schedule", DoctorScheduleFrame::new);
            addNavButton(side, "Patients", PatientsListFrame::new);
            addNavButton(side, "Medical Notes", MedicalNotesFrame::new);
            addNavButton(side, "Chat / Messages", ChatFrame::new);
        } else if (r == Role.ADMIN) {
            addNavButton(side, "Manage Doctors", AdminDoctorsFrame::new);
            addNavButton(side, "Manage Patients", () -> new PetsFrame(this));
            addNavButton(side, "Schedule Grid", AdminScheduleGridFrame::new);
            addNavButton(side, "Owners Directory", AdminOwnersFrame::new);
            addNavButton(side, "Reports & Charts", ReportsFrame::new);
            addNavButton(side, "Chat / Messages", ChatFrame::new);
        }

        side.add(Box.createVerticalStrut(6));
        addNavButton(side, "Settings", SettingsFrame::new);
        addNavButton(side, "Help & FAQ", HelpFrame::new);

        side.add(Box.createVerticalGlue());

        // Original blush profile card (.profile-card)
        JPanel profileCard = new JPanel(new BorderLayout(2, 2)) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(Theme.BG_SOFT);
                g2.fill(new RoundRectangle2D.Double(0, 0, getWidth(), getHeight(), 18, 18));
                g2.dispose();
            }
        };
        profileCard.setOpaque(false);
        profileCard.setBorder(new EmptyBorder(10, 12, 10, 12));
        profileCard.setMaximumSize(new Dimension(Integer.MAX_VALUE, 64));
        profileCard.setAlignmentX(Component.LEFT_ALIGNMENT);
        JLabel pName = new JLabel(Session.name());
        pName.setFont(new Font("Segoe UI", Font.BOLD, 13));
        pName.setForeground(Theme.TEXT_DARK);
        JLabel pRole = new JLabel(Session.role() + " • " + Session.subtitle());
        pRole.setFont(new Font("Segoe UI", Font.BOLD, 11));
        pRole.setForeground(Theme.PRIMARY_DARK);
        profileCard.add(pName, BorderLayout.NORTH);
        profileCard.add(pRole, BorderLayout.SOUTH);
        side.add(profileCard);
        side.add(Box.createVerticalStrut(10));

        JButton logoutBtn = Theme.secondaryButton("Log out");
        logoutBtn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        logoutBtn.setAlignmentX(Component.LEFT_ALIGNMENT);
        logoutBtn.addActionListener(e -> logout());
        side.add(logoutBtn);

        return side;
    }

    private void addNavButton(JPanel side, String label, Supplier<BaseInternalFrame> factory) {
        NavPillButton b = new NavPillButton(label);
        b.addActionListener(e -> openFrame(label, factory));
        navButtons.add(b);
        side.add(b);
        side.add(Box.createVerticalStrut(4));
    }

    private void updateActiveNav(String key) {
        activeNavKey = key;
        for (NavPillButton b : navButtons) {
            b.setActive(b.getText().equalsIgnoreCase(key));
        }
    }

    /** Matches the original `.nav-item` and `.nav-item.active` pink gradient pill. */
    private static class NavPillButton extends JButton {
        private boolean active;

        NavPillButton(String text) {
            super(text);
            setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
            setAlignmentX(Component.LEFT_ALIGNMENT);
            setHorizontalAlignment(SwingConstants.LEFT);
            setFont(new Font("Segoe UI", Font.BOLD, 13));
            setContentAreaFilled(false);
            setOpaque(false);
            setBorderPainted(false);
            setFocusPainted(false);
            setBorder(new EmptyBorder(8, 14, 8, 14));
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setForeground(Theme.TEXT_DARK);
        }

        void setActive(boolean active) {
            this.active = active;
            setForeground(active ? Color.WHITE : Theme.TEXT_DARK);
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            if (active) {
                g2.setPaint(new GradientPaint(0, 0, Theme.PRIMARY, getWidth(), 0, Theme.PRIMARY_LIGHT));
                g2.fill(new RoundRectangle2D.Double(0, 0, getWidth(), getHeight(), 18, 18));
            } else if (getModel().isRollover()) {
                g2.setColor(Theme.BG_SOFT);
                g2.fill(new RoundRectangle2D.Double(0, 0, getWidth(), getHeight(), 18, 18));
            }
            g2.dispose();
            super.paintComponent(g);
        }
    }

    // ==================== STATUS BAR ====================

    private JPanel buildStatusBar() {
        JPanel bar = new JPanel(new BorderLayout());
        bar.setBackground(Color.WHITE);
        bar.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, Theme.BORDER),
                new EmptyBorder(5, 14, 5, 14)
        ));
        statusDbLabel.setFont(Theme.FONT_SMALL);
        statusWindowsLabel.setFont(Theme.FONT_SMALL);
        statusWindowsLabel.setForeground(Theme.TEXT_MUTED);
        bar.add(statusDbLabel, BorderLayout.WEST);
        bar.add(statusWindowsLabel, BorderLayout.EAST);
        return bar;
    }

    private void updateStatusBar() {
        if (Database.isConnected()) {
            statusDbLabel.setText("● XAMPP MySQL Connected: " + Database.DB_NAME + "  |  " + Session.email());
            statusDbLabel.setForeground(Theme.SUCCESS);
        } else {
            statusDbLabel.setText("● MySQL Offline (start XAMPP MySQL)  |  " + Session.email());
            statusDbLabel.setForeground(Theme.WARNING);
        }
        statusWindowsLabel.setText("Open MDI Windows: " + desktop.getAllFrames().length);
        rebuildWindowMenu();
    }

    // ==================== MDI WINDOW MANAGEMENT ====================

    public void openFrame(String titleKey, Supplier<BaseInternalFrame> factory) {
        updateActiveNav(titleKey);
        for (JInternalFrame existing : desktop.getAllFrames()) {
            if (existing.getTitle().equalsIgnoreCase(titleKey) || existing.getTitle().startsWith(titleKey)) {
                if (existing instanceof BaseInternalFrame bf) bf.refreshData();
                bringToFront(existing);
                return;
            }
        }
        BaseInternalFrame frame = factory.get();
        int offset = (desktop.getAllFrames().length % 7) * 28;
        frame.setLocation(24 + offset, 20 + offset);
        frame.addInternalFrameListener(new javax.swing.event.InternalFrameAdapter() {
            @Override public void internalFrameClosed(javax.swing.event.InternalFrameEvent e) {
                SwingUtilities.invokeLater(MainMdiFrame.this::updateStatusBar);
            }
        });
        desktop.add(frame);
        frame.setVisible(true);
        bringToFront(frame);
        updateStatusBar();
    }

    private void bringToFront(JInternalFrame f) {
        try {
            if (f.isIcon()) f.setIcon(false);
            f.setSelected(true);
            f.toFront();
        } catch (PropertyVetoException ignored) {}
    }

    private void cascadeWindows() {
        JInternalFrame[] frames = desktop.getAllFrames();
        int x = 20, y = 20;
        for (int i = frames.length - 1; i >= 0; i--) {
            JInternalFrame f = frames[i];
            try {
                if (f.isIcon()) f.setIcon(false);
                if (f.isMaximum()) f.setMaximum(false);
            } catch (PropertyVetoException ignored) {}
            f.setLocation(x, y);
            f.setSize(Math.min(780, desktop.getWidth() - 60), Math.min(520, desktop.getHeight() - 60));
            f.toFront();
            x += 30;
            y += 30;
        }
    }

    private void tileWindows(boolean horizontal) {
        JInternalFrame[] frames = desktop.getAllFrames();
        int n = frames.length;
        if (n == 0) return;
        int w = desktop.getWidth();
        int h = desktop.getHeight();
        for (int i = 0; i < n; i++) {
            JInternalFrame f = frames[i];
            try {
                if (f.isIcon()) f.setIcon(false);
                if (f.isMaximum()) f.setMaximum(false);
            } catch (PropertyVetoException ignored) {}
            if (horizontal) f.setBounds(0, i * (h / n), w, h / n);
            else f.setBounds(i * (w / n), 0, w / n, h);
        }
    }

    private void minimizeAllWindows() {
        for (JInternalFrame f : desktop.getAllFrames()) {
            try { f.setIcon(true); } catch (PropertyVetoException ignored) {}
        }
    }

    private void closeAllWindows() {
        for (JInternalFrame f : desktop.getAllFrames()) f.dispose();
        updateStatusBar();
    }

    public void refreshAllFrames() {
        boolean ok = Database.testConnection();
        if (ok) SampleData.refreshFromDatabase();
        for (JInternalFrame f : desktop.getAllFrames()) {
            if (f instanceof BaseInternalFrame bf) bf.refreshData();
        }
        updateStatusBar();
        if (ok) Theme.showInfo(this, "Data refreshed from XAMPP MySQL ('pawpal').");
        else Theme.showError(this, "Could not connect to XAMPP MySQL.\n" + Database.getLastError());
    }

    private void showDatabaseStatus() {
        boolean ok = Database.testConnection();
        updateStatusBar();
        if (ok) {
            Theme.showInfo(this, "Connected to XAMPP MySQL!\n"
                    + "Database: " + Database.DB_NAME + "\n"
                    + "Tables: users, doctors, owners, patients, appointments, medical_notes, messages\n"
                    + "Doctors: " + SampleData.DOCTORS.size() + " | Patients: " + SampleData.PETS.size());
        } else {
            Theme.showError(this, "Not connected to MySQL.\nMake sure XAMPP MySQL is started.\nError: " + Database.getLastError());
        }
    }

    private void logout() {
        if (!Theme.confirm(this, "Are you sure you want to log out?")) return;
        Session.logout();
        dispose();
        new LoginFrame().setVisible(true);
    }
}
