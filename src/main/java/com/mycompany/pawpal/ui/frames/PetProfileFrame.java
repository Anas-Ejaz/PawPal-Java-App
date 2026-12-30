package com.mycompany.pawpal.ui.frames;

import com.mycompany.pawpal.data.SampleData;
import com.mycompany.pawpal.data.SampleData.Pet;
import com.mycompany.pawpal.ui.Theme;
import com.mycompany.pawpal.util.Session;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.util.List;

/**
 * Detailed Pet Profile & Health tracker internal frame.
 */
public class PetProfileFrame extends BaseInternalFrame {

    private final JComboBox<Pet> petSelector = new JComboBox<>();
    private final JTextField moodField = new JTextField(18);
    private final JSpinner activitySpinner = new JSpinner(new SpinnerNumberModel(0, 0, 300, 5));
    private final JSpinner goalSpinner = new JSpinner(new SpinnerNumberModel(60, 10, 300, 5));
    private final JTextField vaccinesField = new JTextField(18);
    private final JTextField dewormField = new JTextField(18);
    private final JProgressBar activityBar = new JProgressBar(0, 100);
    private final JLabel infoLabel = new JLabel();

    public PetProfileFrame() {
        super("Pet Profile & Health", 680, 440);

        JPanel root = new JPanel(new BorderLayout(12, 12));
        root.setBackground(Theme.BG_PANEL);
        root.setBorder(new EmptyBorder(16, 18, 16, 18));
        setContentPane(root);

        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        top.setOpaque(false);
        top.add(Theme.titleLabel("Pet Profile"));
        top.add(petSelector);
        petSelector.addActionListener(e -> showSelectedPet());
        root.add(top, BorderLayout.NORTH);

        JPanel card = Theme.cardPanel();
        card.setLayout(new GridBagLayout());
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(6, 6, 6, 6);
        g.fill = GridBagConstraints.HORIZONTAL;
        g.gridx = 0; g.gridy = 0; g.gridwidth = 2;

        infoLabel.setFont(Theme.FONT_HEADER);
        card.add(infoLabel, g);

        g.gridy++;
        activityBar.setStringPainted(true);
        activityBar.setForeground(Theme.SUCCESS);
        card.add(activityBar, g);

        g.gridwidth = 1; g.gridy++;
        card.add(new JLabel("Current Mood:"), g); g.gridx = 1; card.add(moodField, g);

        g.gridx = 0; g.gridy++;
        card.add(new JLabel("Today's Activity (min):"), g); g.gridx = 1; card.add(activitySpinner, g);

        g.gridx = 0; g.gridy++;
        card.add(new JLabel("Daily Goal (min):"), g); g.gridx = 1; card.add(goalSpinner, g);

        g.gridx = 0; g.gridy++;
        card.add(new JLabel("Vaccines Status:"), g); g.gridx = 1; card.add(vaccinesField, g);

        g.gridx = 0; g.gridy++;
        card.add(new JLabel("Deworming Status:"), g); g.gridx = 1; card.add(dewormField, g);

        g.gridx = 0; g.gridy++; g.gridwidth = 2;
        JButton saveBtn = Theme.successButton("Save Health Update");
        saveBtn.addActionListener(e -> saveHealth());
        card.add(saveBtn, g);

        root.add(card, BorderLayout.CENTER);
        refreshData();
    }

    @Override
    public void refreshData() {
        petSelector.removeAllItems();
        List<Pet> pets = SampleData.petsOf(Session.name());
        for (Pet p : pets) petSelector.addItem(p);
        showSelectedPet();
    }

    private void showSelectedPet() {
        Pet p = (Pet) petSelector.getSelectedItem();
        if (p == null) {
            infoLabel.setText("No pets found. Add a pet in 'My Pets (CRUD)'.");
            return;
        }
        infoLabel.setText(p.name + "  •  " + p.species + "  •  " + p.breed + "  •  " + p.age);
        moodField.setText(p.mood);
        activitySpinner.setValue(p.activityMin);
        goalSpinner.setValue(Math.max(10, p.goalMin));
        vaccinesField.setText(p.vaccines);
        dewormField.setText(p.deworm);
        int pct = p.goalMin > 0 ? Math.min(100, (p.activityMin * 100) / p.goalMin) : 0;
        activityBar.setValue(pct);
        activityBar.setString("Daily Activity: " + p.activityMin + " / " + p.goalMin + " min (" + pct + "%)");
    }

    private void saveHealth() {
        Pet p = (Pet) petSelector.getSelectedItem();
        if (p == null) return;
        int act = (Integer) activitySpinner.getValue();
        int goal = (Integer) goalSpinner.getValue();
        SampleData.updatePetHealth(p, moodField.getText().trim(), act, goal,
                vaccinesField.getText().trim(), dewormField.getText().trim());
        showSelectedPet();
        Theme.showInfo(this, "Health record updated for " + p.name + "!");
    }
}
