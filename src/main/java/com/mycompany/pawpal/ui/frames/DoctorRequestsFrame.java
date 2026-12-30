package com.mycompany.pawpal.ui.frames;

import com.mycompany.pawpal.data.SampleData;
import com.mycompany.pawpal.data.SampleData.Appt;
import com.mycompany.pawpal.data.SampleData.Doctor;
import com.mycompany.pawpal.ui.Theme;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

/**
 * Doctor window to approve, decline, move to next free slot, or reassign pending requests.
 */
public class DoctorRequestsFrame extends BaseInternalFrame {

    private final DefaultTableModel model;
    private final JTable table;
    private List<Appt> pending;

    public DoctorRequestsFrame() {
        super("Pending Requests", 880, 460);

        JPanel root = new JPanel(new BorderLayout(12, 12));
        root.setBackground(Theme.BG_PANEL);
        root.setBorder(new EmptyBorder(14, 16, 14, 16));
        setContentPane(root);

        root.add(Theme.titleLabel("Pending Appointment Requests"), BorderLayout.NORTH);

        model = new DefaultTableModel(new String[]{"Pet", "Owner", "Time", "Issue", "Conflict Check"}, 0) {
            @Override public boolean isCellEditable(int row, int col) { return false; }
        };
        table = new JTable(model);
        Theme.styleTable(table);
        root.add(new JScrollPane(table), BorderLayout.CENTER);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 4));
        actions.setOpaque(false);
        JButton approveBtn = Theme.successButton("Approve");
        JButton moveBtn = Theme.primaryButton("Move to Next Free Slot");
        JButton reassignBtn = Theme.secondaryButton("Reassign Doctor");
        JButton declineBtn = Theme.dangerButton("Decline");

        approveBtn.addActionListener(e -> approveSelected());
        moveBtn.addActionListener(e -> moveSelected());
        reassignBtn.addActionListener(e -> reassignSelected());
        declineBtn.addActionListener(e -> declineSelected());

        actions.add(approveBtn);
        actions.add(moveBtn);
        actions.add(reassignBtn);
        actions.add(declineBtn);
        root.add(actions, BorderLayout.SOUTH);

        refreshData();
    }

    @Override
    public void refreshData() {
        model.setRowCount(0);
        Doctor d = SampleData.currentDoctor();
        pending = d == null ? List.of() : SampleData.pendingFor(d);
        for (Appt a : pending) {
            String conflict = SampleData.conflictMessage(a);
            model.addRow(new Object[]{a.pet.name, a.pet.owner, a.time, a.issue,
                    conflict == null ? "OK - No conflict" : "⚠ " + conflict});
        }
    }

    private Appt selected() {
        int row = table.getSelectedRow();
        return (row < 0 || row >= pending.size()) ? null : pending.get(row);
    }

    private void approveSelected() {
        Appt a = selected();
        if (a == null) { Theme.showError(this, "Select a request first."); return; }
        String err = SampleData.approve(a);
        if (err != null) { Theme.showError(this, err); return; }
        refreshData();
        Theme.showInfo(this, "Appointment approved for " + a.pet.name + " at " + a.time + "!");
    }

    private void moveSelected() {
        Appt a = selected();
        if (a == null) { Theme.showError(this, "Select a request first."); return; }
        String moved = SampleData.moveToNextFree(a);
        if (moved == null) Theme.showError(this, "No free slots remaining today.");
        else { refreshData(); Theme.showInfo(this, "Moved " + a.pet.name + " to " + moved + "."); }
    }

    private void reassignSelected() {
        Appt a = selected();
        if (a == null) { Theme.showError(this, "Select a request first."); return; }
        Doctor other = SampleData.reassign(a);
        if (other == null) Theme.showError(this, "No other active doctor is free at " + a.time + ".");
        else { refreshData(); Theme.showInfo(this, "Reassigned " + a.pet.name + " to " + other.name + "."); }
    }

    private void declineSelected() {
        Appt a = selected();
        if (a == null) { Theme.showError(this, "Select a request first."); return; }
        if (!Theme.confirm(this, "Decline appointment request for " + a.pet.name + "?")) return;
        SampleData.decline(a);
        refreshData();
        Theme.showInfo(this, "Request declined.");
    }
}
