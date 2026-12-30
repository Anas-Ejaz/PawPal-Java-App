package com.mycompany.pawpal.ui.frames;

import com.mycompany.pawpal.data.SampleData;
import com.mycompany.pawpal.data.SampleData.User;
import com.mycompany.pawpal.model.Role;
import com.mycompany.pawpal.ui.Theme;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

/**
 * Directory of all Pet Owners with pet counts and appointment counts.
 */
public class AdminOwnersFrame extends BaseInternalFrame {

    private final DefaultTableModel model;

    public AdminOwnersFrame() {
        super("Owners Directory", 780, 420);

        JPanel root = new JPanel(new BorderLayout(12, 12));
        root.setBackground(Theme.BG_PANEL);
        root.setBorder(new EmptyBorder(14, 16, 14, 16));
        setContentPane(root);

        root.add(Theme.titleLabel("Pet Owners Directory"), BorderLayout.NORTH);

        model = new DefaultTableModel(new String[]{"Owner Name", "Email", "Pets Count", "Active Appointments"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable table = new JTable(model);
        Theme.styleTable(table);
        root.add(new JScrollPane(table), BorderLayout.CENTER);

        refreshData();
    }

    @Override
    public void refreshData() {
        model.setRowCount(0);
        for (User u : SampleData.USERS.values()) {
            if (u.role != Role.OWNER) continue;
            model.addRow(new Object[]{
                    u.name,
                    u.email,
                    SampleData.petsOf(u.name).size(),
                    SampleData.upcomingOf(u.name).size()
            });
        }
    }
}
