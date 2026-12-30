package com.mycompany.pawpal.ui.frames;

import com.mycompany.pawpal.data.SampleData;
import com.mycompany.pawpal.data.SampleData.Appt;
import com.mycompany.pawpal.ui.Theme;
import com.mycompany.pawpal.util.Session;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

/**
 * Displays the logged-in owner's appointments and allows cancelling them.
 */
public class AppointmentsFrame extends BaseInternalFrame {

    private final DefaultTableModel model;
    private final JTable table;
    private List<Appt> list;

    public AppointmentsFrame() {
        super("My Appointments", 820, 440);

        JPanel root = new JPanel(new BorderLayout(12, 12));
        root.setBackground(Theme.BG_PANEL);
        root.setBorder(new EmptyBorder(14, 16, 14, 16));
        setContentPane(root);

        root.add(Theme.titleLabel("My Appointments"), BorderLayout.NORTH);

        model = new DefaultTableModel(new String[]{"Pet", "Doctor / Place", "Date", "Time", "Reason", "Issue", "Status"}, 0) {
            @Override public boolean isCellEditable(int row, int col) { return false; }
        };
        table = new JTable(model);
        Theme.styleTable(table);
        root.add(new JScrollPane(table), BorderLayout.CENTER);

        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        bottom.setOpaque(false);
        JButton refreshBtn = Theme.secondaryButton("Refresh");
        refreshBtn.addActionListener(e -> refreshData());
        JButton cancelBtn = Theme.dangerButton("Cancel Selected Appointment");
        cancelBtn.addActionListener(e -> cancelSelected());
        bottom.add(refreshBtn);
        bottom.add(cancelBtn);
        root.add(bottom, BorderLayout.SOUTH);

        refreshData();
    }

    @Override
    public void refreshData() {
        model.setRowCount(0);
        list = SampleData.upcomingOf(Session.name());
        for (Appt a : list) {
            model.addRow(new Object[]{a.pet.name, a.provider(), a.date, a.time, a.reason, a.issue, a.status});
        }
    }

    private void cancelSelected() {
        int row = table.getSelectedRow();
        if (row < 0 || row >= list.size()) { Theme.showError(this, "Please select an appointment."); return; }
        Appt a = list.get(row);
        if (!Theme.confirm(this, "Cancel appointment for " + a.pet.name + " at " + a.time + "?")) return;
        SampleData.cancelAppointment(a);
        refreshData();
        Theme.showInfo(this, "Appointment cancelled.");
    }
}
