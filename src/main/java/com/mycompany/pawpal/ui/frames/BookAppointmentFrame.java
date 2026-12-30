package com.mycompany.pawpal.ui.frames;

import com.mycompany.pawpal.data.SampleData;
import com.mycompany.pawpal.data.SampleData.Doctor;
import com.mycompany.pawpal.data.SampleData.Pet;
import com.mycompany.pawpal.ui.Theme;
import com.mycompany.pawpal.util.Session;
import com.mycompany.pawpal.util.Validators;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

/**
 * Allows Pet Owners to book a new vet appointment with real conflict checking.
 */
public class BookAppointmentFrame extends BaseInternalFrame {

    private final JComboBox<Pet> petBox = new JComboBox<>();
    private final JComboBox<Doctor> doctorBox = new JComboBox<>();
    private final JComboBox<String> slotBox = new JComboBox<>(SampleData.SLOTS);
    private final JTextArea issueArea = new JTextArea(4, 24);
    private final JLabel availabilityLabel = new JLabel(" ");

    public BookAppointmentFrame() {
        super("Book Appointment", 600, 440);

        JPanel root = new JPanel(new BorderLayout(12, 12));
        root.setBackground(Theme.BG_PANEL);
        root.setBorder(new EmptyBorder(16, 18, 16, 18));
        setContentPane(root);

        root.add(Theme.titleLabel("Book a Vet Visit (" + SampleData.TODAY_LONG + ")"), BorderLayout.NORTH);

        JPanel card = Theme.cardPanel();
        card.setLayout(new GridBagLayout());
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(6, 6, 6, 6);
        g.fill = GridBagConstraints.HORIZONTAL;

        g.gridx = 0; g.gridy = 0;
        card.add(new JLabel("Select Pet:"), g);
        g.gridx = 1;
        card.add(petBox, g);

        g.gridx = 0; g.gridy++;
        card.add(new JLabel("Select Doctor:"), g);
        g.gridx = 1;
        doctorBox.addActionListener(e -> checkAvailability());
        card.add(doctorBox, g);

        g.gridx = 0; g.gridy++;
        card.add(new JLabel("Time Slot:"), g);
        g.gridx = 1;
        slotBox.addActionListener(e -> checkAvailability());
        card.add(slotBox, g);

        g.gridx = 1; g.gridy++;
        availabilityLabel.setFont(Theme.FONT_SMALL);
        card.add(availabilityLabel, g);

        g.gridx = 0; g.gridy++;
        card.add(new JLabel("Issue / Reason:"), g);
        g.gridx = 1;
        issueArea.setLineWrap(true);
        issueArea.setWrapStyleWord(true);
        card.add(new JScrollPane(issueArea), g);

        g.gridx = 0; g.gridy++; g.gridwidth = 2;
        JButton bookBtn = Theme.successButton("Submit Appointment Request");
        bookBtn.addActionListener(e -> bookAppointment());
        card.add(bookBtn, g);

        root.add(card, BorderLayout.CENTER);
        refreshData();
    }

    @Override
    public void refreshData() {
        petBox.removeAllItems();
        for (Pet p : SampleData.petsOf(Session.name())) petBox.addItem(p);

        doctorBox.removeAllItems();
        for (Doctor d : SampleData.DOCTORS) doctorBox.addItem(d);
        checkAvailability();
    }

    private void checkAvailability() {
        Doctor d = (Doctor) doctorBox.getSelectedItem();
        String slot = (String) slotBox.getSelectedItem();
        if (d == null || slot == null) { availabilityLabel.setText(" "); return; }
        if (!d.active) {
            availabilityLabel.setText("⚠ " + d.name + " is currently on leave.");
            availabilityLabel.setForeground(Theme.DANGER);
        } else if (SampleData.bookedAt(d, slot) != null) {
            availabilityLabel.setText("⚠ " + slot + " is already booked.");
            availabilityLabel.setForeground(Theme.DANGER);
        } else {
            availabilityLabel.setText("✓ " + slot + " is available!");
            availabilityLabel.setForeground(Theme.SUCCESS);
        }
    }

    private void bookAppointment() {
        Pet p = (Pet) petBox.getSelectedItem();
        Doctor d = (Doctor) doctorBox.getSelectedItem();
        String slot = (String) slotBox.getSelectedItem();
        String issue = issueArea.getText().trim();

        if (p == null) { Theme.showError(this, "You have no pets yet. Add one in 'My Pets (CRUD)'."); return; }
        if (d == null) { Theme.showError(this, "Please select a doctor."); return; }
        if (!Validators.notBlank(issue)) { Theme.showError(this, "Please describe your pet's issue."); return; }

        String err = SampleData.bookAppointment(p, d, slot, issue);
        if (err != null) { Theme.showError(this, err); return; }

        issueArea.setText("");
        checkAvailability();
        Theme.showInfo(this, "Appointment request sent for " + p.name + " with " + d.name + " at " + slot + "!");
    }
}
