package com.mycompany.pawpal.ui.frames;

import com.mycompany.pawpal.data.SampleData;
import com.mycompany.pawpal.data.SampleData.Appt;
import com.mycompany.pawpal.data.SampleData.Doctor;
import com.mycompany.pawpal.ui.Theme;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

/**
 * Clinic-wide Schedule Grid showing every doctor vs every time slot.
 */
public class AdminScheduleGridFrame extends BaseInternalFrame {

    private final DefaultTableModel model;
    private final JTable table;

    public AdminScheduleGridFrame() {
        super("Schedule Grid", 900, 440);

        JPanel root = new JPanel(new BorderLayout(12, 12));
        root.setBackground(Theme.BG_PANEL);
        root.setBorder(new EmptyBorder(14, 16, 14, 16));
        setContentPane(root);

        root.add(Theme.titleLabel("Clinic Schedule Grid (" + SampleData.TODAY_LONG + ")"), BorderLayout.NORTH);

        model = new DefaultTableModel() {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        table = new JTable(model);
        Theme.styleTable(table);
        root.add(new JScrollPane(table), BorderLayout.CENTER);

        refreshData();
    }

    @Override
    public void refreshData() {
        String[] cols = new String[SampleData.DOCTORS.size() + 1];
        cols[0] = "Time Slot";
        for (int i = 0; i < SampleData.DOCTORS.size(); i++) {
            cols[i + 1] = SampleData.DOCTORS.get(i).name;
        }
        model.setColumnIdentifiers(cols);
        model.setRowCount(0);

        for (String slot : SampleData.SLOTS) {
            Object[] row = new Object[cols.length];
            row[0] = slot;
            for (int i = 0; i < SampleData.DOCTORS.size(); i++) {
                Doctor d = SampleData.DOCTORS.get(i);
                if (!d.active) row[i + 1] = "ON LEAVE";
                else {
                    Appt a = SampleData.bookedAt(d, slot);
                    row[i + 1] = a == null ? "Free" : a.pet.name + " (" + a.pet.owner + ")";
                }
            }
            model.addRow(row);
        }
    }
}
