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
 * Doctor's approved schedule for today.
 */
public class DoctorScheduleFrame extends BaseInternalFrame {

    private final DefaultTableModel model;

    public DoctorScheduleFrame() {
        super("Today's Schedule", 780, 440);

        JPanel root = new JPanel(new BorderLayout(12, 12));
        root.setBackground(Theme.BG_PANEL);
        root.setBorder(new EmptyBorder(14, 16, 14, 16));
        setContentPane(root);

        root.add(Theme.titleLabel("Today's Approved Schedule (" + SampleData.TODAY_LONG + ")"), BorderLayout.NORTH);

        model = new DefaultTableModel(new String[]{"Time", "Pet", "Species", "Owner", "Reason", "Issue"}, 0) {
            @Override public boolean isCellEditable(int row, int col) { return false; }
        };
        JTable table = new JTable(model);
        Theme.styleTable(table);
        root.add(new JScrollPane(table), BorderLayout.CENTER);

        refreshData();
    }

    @Override
    public void refreshData() {
        model.setRowCount(0);
        Doctor d = SampleData.currentDoctor();
        if (d == null) return;
        for (Appt a : SampleData.approvedFor(d)) {
            model.addRow(new Object[]{a.time, a.pet.name, a.pet.species, a.pet.owner, a.reason, a.issue});
        }
    }
}
