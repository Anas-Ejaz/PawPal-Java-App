package com.mycompany.pawpal.ui.frames;

import com.mycompany.pawpal.data.SampleData;
import com.mycompany.pawpal.data.SampleData.Doctor;
import com.mycompany.pawpal.model.Role;
import com.mycompany.pawpal.ui.MainMdiFrame;
import com.mycompany.pawpal.ui.Theme;
import com.mycompany.pawpal.ui.Theme.GradientPanel;
import com.mycompany.pawpal.util.Session;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.geom.RoundRectangle2D;

/**
 * Restores the exact original PawPal Dashboard hero banner
 * (pink-peach-lavender gradient, #4A0D3A plum headings, translucent stat tiles).
 */
public class DashboardFrame extends BaseInternalFrame {

    private final MainMdiFrame mdi;
    private final JPanel body = new JPanel(new BorderLayout(16, 16));

    public DashboardFrame(MainMdiFrame mdi) {
        super("Dashboard - " + Session.name(), 880, 540);
        this.mdi = mdi;
        body.setBackground(Theme.BG_PANEL);
        body.setBorder(new EmptyBorder(18, 20, 18, 20));
        setContentPane(body);
        refreshData();
    }

    @Override
    public void refreshData() {
        body.removeAll();

        // Original pastel gradient Hero Banner (.hero)
        GradientPanel hero = new GradientPanel(Theme.HERO_PINK, Theme.HERO_LAVENDER, 24);
        hero.setLayout(new BorderLayout(14, 14));
        hero.setBorder(new EmptyBorder(22, 24, 22, 24));

        JPanel heroText = new JPanel();
        heroText.setOpaque(false);
        heroText.setLayout(new BoxLayout(heroText, BoxLayout.Y_AXIS));
        JLabel title = new JLabel("Hi, " + Session.firstName() + "!");
        title.setFont(new Font("Segoe UI", Font.BOLD, 28));
        title.setForeground(Theme.PLUM);
        JLabel sub = new JLabel(SampleData.TODAY_LONG + "  •  " + Session.subtitle() + "  •  Everything cozy & organized.");
        sub.setFont(Theme.FONT_BODY);
        sub.setForeground(Theme.PLUM);
        heroText.add(title);
        heroText.add(Box.createVerticalStrut(4));
        heroText.add(sub);
        hero.add(heroText, BorderLayout.NORTH);

        // Translucent white stat tiles inside hero (.stat-tile)
        JPanel stats = new JPanel(new GridLayout(1, 4, 12, 0));
        stats.setOpaque(false);
        Role r = Session.role();
        if (r == Role.OWNER) {
            stats.add(heroStatTile("MY PETS", String.valueOf(SampleData.petsOf(Session.name()).size())));
            stats.add(heroStatTile("APPOINTMENTS", String.valueOf(SampleData.upcomingOf(Session.name()).size())));
            stats.add(heroStatTile("DOCTOR NOTES", String.valueOf(SampleData.notesFor(Session.name()).size())));
            stats.add(heroStatTile("ACTIVE VETS", String.valueOf(SampleData.activeDoctors())));
        } else if (r == Role.DOCTOR) {
            Doctor d = SampleData.currentDoctor();
            stats.add(heroStatTile("TODAY'S VISITS", String.valueOf(d == null ? 0 : SampleData.approvedFor(d).size())));
            stats.add(heroStatTile("PENDING", String.valueOf(d == null ? 0 : SampleData.pendingFor(d).size())));
            stats.add(heroStatTile("PATIENTS", String.valueOf(SampleData.PETS.size())));
            stats.add(heroStatTile("NOTES SENT", String.valueOf(d == null ? 0 : SampleData.notesSent(d))));
        } else {
            stats.add(heroStatTile("DOCTORS", String.valueOf(SampleData.DOCTORS.size())));
            stats.add(heroStatTile("PATIENTS", String.valueOf(SampleData.PETS.size())));
            stats.add(heroStatTile("BOOKED SLOTS", SampleData.bookedSlots() + "/" + SampleData.totalSlots()));
            stats.add(heroStatTile("OVERLAPS", String.valueOf(SampleData.overlapCount())));
        }
        hero.add(stats, BorderLayout.CENTER);
        body.add(hero, BorderLayout.NORTH);

        // Quick Actions white rounded card
        JPanel actionsCard = Theme.cardPanel();
        actionsCard.setLayout(new BorderLayout(10, 10));
        JLabel actTitle = new JLabel("Quick Actions (Opens as MDI Internal Window)");
        actTitle.setFont(Theme.FONT_HEADER);
        actTitle.setForeground(Theme.TEXT_DARK);
        actionsCard.add(actTitle, BorderLayout.NORTH);

        JPanel btnGrid = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        btnGrid.setOpaque(false);
        if (r == Role.OWNER) {
            btnGrid.add(quickBtn("My Pets (CRUD)", () -> mdi.openFrame("My Pets (CRUD)", () -> new PetsFrame(mdi))));
            btnGrid.add(quickBtn("Book Appointment", () -> mdi.openFrame("Book Appointment", BookAppointmentFrame::new)));
            btnGrid.add(quickBtn("My Appointments", () -> mdi.openFrame("My Appointments", AppointmentsFrame::new)));
            btnGrid.add(quickOutlineBtn("Chat / Messages", () -> mdi.openFrame("Chat / Messages", ChatFrame::new)));
        } else if (r == Role.DOCTOR) {
            btnGrid.add(quickBtn("Pending Requests", () -> mdi.openFrame("Pending Requests", DoctorRequestsFrame::new)));
            btnGrid.add(quickBtn("Today's Schedule", () -> mdi.openFrame("Today's Schedule", DoctorScheduleFrame::new)));
            btnGrid.add(quickBtn("Medical Notes", () -> mdi.openFrame("Medical Notes", MedicalNotesFrame::new)));
            btnGrid.add(quickOutlineBtn("Chat / Messages", () -> mdi.openFrame("Chat / Messages", ChatFrame::new)));
        } else {
            btnGrid.add(quickBtn("Manage Doctors", () -> mdi.openFrame("Manage Doctors", AdminDoctorsFrame::new)));
            btnGrid.add(quickBtn("Manage Patients", () -> mdi.openFrame("Manage Patients", () -> new PetsFrame(mdi))));
            btnGrid.add(quickBtn("Schedule Grid", () -> mdi.openFrame("Schedule Grid", AdminScheduleGridFrame::new)));
            btnGrid.add(quickOutlineBtn("Reports & Charts", () -> mdi.openFrame("Reports & Charts", ReportsFrame::new)));
        }
        actionsCard.add(btnGrid, BorderLayout.CENTER);

        body.add(actionsCard, BorderLayout.CENTER);
        body.revalidate();
        body.repaint();
    }

    private JPanel heroStatTile(String label, String value) {
        JPanel tile = new JPanel(new BorderLayout(2, 2)) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(255, 255, 255, 165));
                g2.fill(new RoundRectangle2D.Double(0, 0, getWidth(), getHeight(), 16, 16));
                g2.setColor(new Color(255, 255, 255, 220));
                g2.draw(new RoundRectangle2D.Double(0, 0, getWidth() - 1, getHeight() - 1, 16, 16));
                g2.dispose();
            }
        };
        tile.setOpaque(false);
        tile.setBorder(new EmptyBorder(12, 16, 12, 16));
        JLabel l = new JLabel(label);
        l.setFont(new Font("Segoe UI", Font.BOLD, 11));
        l.setForeground(Theme.PLUM);
        JLabel v = new JLabel(value);
        v.setFont(new Font("Segoe UI", Font.BOLD, 24));
        v.setForeground(Theme.PLUM);
        tile.add(l, BorderLayout.NORTH);
        tile.add(v, BorderLayout.CENTER);
        return tile;
    }

    private JButton quickBtn(String text, Runnable action) {
        JButton b = Theme.primaryButton(text);
        b.addActionListener(e -> action.run());
        return b;
    }

    private JButton quickOutlineBtn(String text, Runnable action) {
        JButton b = Theme.secondaryButton(text);
        b.addActionListener(e -> action.run());
        return b;
    }
}
