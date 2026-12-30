package com.mycompany.pawpal.ui.frames;

import com.mycompany.pawpal.data.SampleData;
import com.mycompany.pawpal.data.SampleData.Doctor;
import com.mycompany.pawpal.ui.Theme;
import com.mycompany.pawpal.util.Validators;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

/**
 * Admin CRUD screen for the separate MySQL `doctors` table.
 * Well-named methods: addDoctor(), updateDoctor(), deleteDoctor(), toggleDoctorActive().
 */
public class AdminDoctorsFrame extends BaseInternalFrame {

    private final DefaultTableModel model;
    private final JTable table;
    private final DefaultTableModel signupModel;
    private final JTable signupTable;

    private final JTextField nameField = new JTextField(16);
    private final JTextField specialtyField = new JTextField(16);
    private final JTextField phoneField = new JTextField(16);
    private final JCheckBox activeCheck = new JCheckBox("Active (Available Today)", true);

    public AdminDoctorsFrame() {
        super("Manage Doctors (CRUD)", 940, 560);

        JPanel root = new JPanel(new BorderLayout(12, 12));
        root.setBackground(Theme.BG_PANEL);
        root.setBorder(new EmptyBorder(14, 16, 14, 16));
        setContentPane(root);

        root.add(Theme.titleLabel("Doctors Management (MySQL `doctors` table)"), BorderLayout.NORTH);

        // Center split: Doctors table + Pending signups
        model = new DefaultTableModel(new String[]{"ID", "Name", "Specialty", "Phone", "Rating", "Status"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        table = new JTable(model);
        Theme.styleTable(table);
        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) fillForm();
        });

        signupModel = new DefaultTableModel(new String[]{"Pending Doctor", "Specialty"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        signupTable = new JTable(signupModel);
        Theme.styleTable(signupTable);

        JPanel signupPanel = new JPanel(new BorderLayout(6, 6));
        signupPanel.setOpaque(false);
        JLabel sLbl = new JLabel("Pending Doctor Signups");
        sLbl.setFont(Theme.FONT_HEADER);
        signupPanel.add(sLbl, BorderLayout.NORTH);
        signupPanel.add(new JScrollPane(signupTable), BorderLayout.CENTER);
        JPanel sBtns = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        sBtns.setOpaque(false);
        JButton appBtn = Theme.successButton("Approve Signup");
        JButton decBtn = Theme.dangerButton("Decline Signup");
        appBtn.addActionListener(e -> approveSignup());
        decBtn.addActionListener(e -> declineSignup());
        sBtns.add(appBtn); sBtns.add(decBtn);
        signupPanel.add(sBtns, BorderLayout.SOUTH);

        JSplitPane split = new JSplitPane(JSplitPane.VERTICAL_SPLIT, new JScrollPane(table), signupPanel);
        split.setDividerLocation(260);
        root.add(split, BorderLayout.CENTER);

        // Right CRUD form
        JPanel form = Theme.cardPanel();
        form.setLayout(new GridBagLayout());
        form.setPreferredSize(new Dimension(280, 0));
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(5, 5, 5, 5);
        g.fill = GridBagConstraints.HORIZONTAL;
        g.gridx = 0; g.gridy = 0; g.gridwidth = 2;

        JLabel fh = new JLabel("Doctor Details");
        fh.setFont(Theme.FONT_HEADER);
        form.add(fh, g);

        g.gridwidth = 1; g.gridy++;
        form.add(new JLabel("Name:"), g); g.gridx = 1; form.add(nameField, g);

        g.gridx = 0; g.gridy++;
        form.add(new JLabel("Specialty:"), g); g.gridx = 1; form.add(specialtyField, g);

        g.gridx = 0; g.gridy++;
        form.add(new JLabel("Phone:"), g); g.gridx = 1; form.add(phoneField, g);

        g.gridx = 0; g.gridy++; g.gridwidth = 2;
        activeCheck.setOpaque(false);
        form.add(activeCheck, g);

        g.gridy++;
        JPanel btns = new JPanel(new GridLayout(2, 2, 6, 6));
        btns.setOpaque(false);
        JButton addBtn = Theme.successButton("Add Doctor");
        JButton updBtn = Theme.primaryButton("Update Doctor");
        JButton togBtn = Theme.secondaryButton("Toggle Leave");
        JButton delBtn = Theme.dangerButton("Delete Doctor");
        addBtn.addActionListener(e -> addDoctor());
        updBtn.addActionListener(e -> updateDoctor());
        togBtn.addActionListener(e -> toggleDoctorActive());
        delBtn.addActionListener(e -> deleteDoctor());
        btns.add(addBtn); btns.add(updBtn);
        btns.add(togBtn); btns.add(delBtn);
        form.add(btns, g);

        root.add(form, BorderLayout.EAST);
        refreshData();
    }

    @Override
    public void refreshData() {
        model.setRowCount(0);
        for (Doctor d : SampleData.DOCTORS) {
            model.addRow(new Object[]{d.id, d.name, d.specialty, d.phone, d.rating, d.active ? "Active" : "On Leave"});
        }
        signupModel.setRowCount(0);
        for (Doctor s : SampleData.SIGNUPS) {
            signupModel.addRow(new Object[]{s.name, s.specialty});
        }
    }

    private Doctor selectedDoctor() {
        int row = table.getSelectedRow();
        return (row < 0 || row >= SampleData.DOCTORS.size()) ? null : SampleData.DOCTORS.get(row);
    }

    private void fillForm() {
        Doctor d = selectedDoctor();
        if (d == null) return;
        nameField.setText(d.name);
        specialtyField.setText(d.specialty);
        phoneField.setText(d.phone);
        activeCheck.setSelected(d.active);
    }

    private void addDoctor() {
        String name = nameField.getText().trim();
        String spec = specialtyField.getText().trim();
        if (!Validators.notBlank(name) || !Validators.notBlank(spec)) {
            Theme.showError(this, "Enter both doctor name and specialty.");
            return;
        }
        SampleData.addDoctor(name, spec, phoneField.getText().trim(), 2.0, 4.8);
        refreshData();
        nameField.setText(""); specialtyField.setText(""); phoneField.setText("");
        Theme.showInfo(this, "Doctor added to MySQL!");
    }

    private void updateDoctor() {
        Doctor d = selectedDoctor();
        if (d == null) { Theme.showError(this, "Select a doctor first."); return; }
        SampleData.updateDoctor(d, nameField.getText().trim(), specialtyField.getText().trim(),
                phoneField.getText().trim(), d.km, d.rating, activeCheck.isSelected());
        refreshData();
        Theme.showInfo(this, "Doctor updated!");
    }

    private void toggleDoctorActive() {
        Doctor d = selectedDoctor();
        if (d == null) { Theme.showError(this, "Select a doctor first."); return; }
        SampleData.toggleDoctorActive(d);
        refreshData();
    }

    private void deleteDoctor() {
        Doctor d = selectedDoctor();
        if (d == null) { Theme.showError(this, "Select a doctor first."); return; }
        if (!Theme.confirm(this, "Delete " + d.name + " from the doctors table?")) return;
        SampleData.deleteDoctor(d);
        refreshData();
        Theme.showInfo(this, "Doctor deleted.");
    }

    private void approveSignup() {
        int row = signupTable.getSelectedRow();
        if (row < 0 || row >= SampleData.SIGNUPS.size()) return;
        SampleData.approveSignup(SampleData.SIGNUPS.get(row));
        refreshData();
        Theme.showInfo(this, "Doctor signup approved!");
    }

    private void declineSignup() {
        int row = signupTable.getSelectedRow();
        if (row < 0 || row >= SampleData.SIGNUPS.size()) return;
        SampleData.declineSignup(SampleData.SIGNUPS.get(row));
        refreshData();
    }
}
