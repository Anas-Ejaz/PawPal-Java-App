package com.mycompany.pawpal.ui.frames;

import com.mycompany.pawpal.data.SampleData;
import com.mycompany.pawpal.data.SampleData.Pet;
import com.mycompany.pawpal.data.SampleData.Species;
import com.mycompany.pawpal.model.Role;
import com.mycompany.pawpal.ui.MainMdiFrame;
import com.mycompany.pawpal.ui.Theme;
import com.mycompany.pawpal.util.Session;
import com.mycompany.pawpal.util.Validators;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

/**
 * Full CRUD window for Patients/Pets (backed by separate MySQL `patients` table).
 * Demonstrates well-named methods: addPet(), updatePet(), deletePet(), transferPet().
 */
public class PetsFrame extends BaseInternalFrame {

    private final MainMdiFrame mdi;
    private final DefaultTableModel model;
    private final JTable table;
    private List<Pet> currentPets;

    private final JTextField nameField = new JTextField(16);
    private final JComboBox<Species> speciesBox = new JComboBox<>(Species.values());
    private final JTextField breedField = new JTextField(16);
    private final JTextField ageField = new JTextField(16);
    private final JTextField ownerField = new JTextField(16);
    private final JTextField transferEmailField = new JTextField(16);

    public PetsFrame(MainMdiFrame mdi) {
        super(Session.role() == Role.ADMIN ? "Manage Patients (CRUD)" : "My Pets (CRUD)", 900, 520);
        this.mdi = mdi;

        JPanel root = new JPanel(new BorderLayout(12, 12));
        root.setBackground(Theme.BG_PANEL);
        root.setBorder(new EmptyBorder(14, 16, 14, 16));
        setContentPane(root);

        root.add(Theme.titleLabel(Session.role() == Role.ADMIN ? "All Clinic Patients" : "My Pets"), BorderLayout.NORTH);

        model = new DefaultTableModel(new String[]{"ID", "Name", "Species", "Breed", "Age", "Owner", "Vaccines"}, 0) {
            @Override public boolean isCellEditable(int row, int col) { return false; }
        };
        table = new JTable(model);
        Theme.styleTable(table);
        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) fillFormFromSelected();
        });
        root.add(new JScrollPane(table), BorderLayout.CENTER);

        // Right-side form card
        JPanel form = Theme.cardPanel();
        form.setLayout(new GridBagLayout());
        form.setPreferredSize(new Dimension(290, 0));
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(4, 4, 4, 4);
        g.fill = GridBagConstraints.HORIZONTAL;
        g.gridx = 0; g.gridy = 0; g.gridwidth = 2;

        JLabel fh = new JLabel("Patient / Pet Details");
        fh.setFont(Theme.FONT_HEADER);
        form.add(fh, g);

        g.gridwidth = 1; g.gridy++;
        form.add(new JLabel("Name:"), g); g.gridx = 1; form.add(nameField, g);

        g.gridx = 0; g.gridy++;
        form.add(new JLabel("Species:"), g); g.gridx = 1; form.add(speciesBox, g);

        g.gridx = 0; g.gridy++;
        form.add(new JLabel("Breed:"), g); g.gridx = 1; form.add(breedField, g);

        g.gridx = 0; g.gridy++;
        form.add(new JLabel("Age:"), g); g.gridx = 1; form.add(ageField, g);

        if (Session.role() == Role.ADMIN) {
            g.gridx = 0; g.gridy++;
            form.add(new JLabel("Owner:"), g); g.gridx = 1; form.add(ownerField, g);
        }

        g.gridx = 0; g.gridy++; g.gridwidth = 2;
        JPanel btnRow = new JPanel(new GridLayout(2, 2, 6, 6));
        btnRow.setOpaque(false);
        JButton addBtn = Theme.successButton("Add Pet");
        JButton updBtn = Theme.primaryButton("Update Pet");
        JButton delBtn = Theme.dangerButton("Delete Pet");
        JButton clrBtn = Theme.secondaryButton("Clear Form");
        addBtn.addActionListener(e -> addPet());
        updBtn.addActionListener(e -> updatePet());
        delBtn.addActionListener(e -> deletePet());
        clrBtn.addActionListener(e -> clearForm());
        btnRow.add(addBtn); btnRow.add(updBtn);
        btnRow.add(delBtn); btnRow.add(clrBtn);
        form.add(btnRow, g);

        // Transfer ownership section
        g.gridy++;
        form.add(new JSeparator(), g);
        g.gridy++;
        form.add(new JLabel("Transfer to Owner Email:"), g);
        g.gridy++;
        form.add(transferEmailField, g);
        g.gridy++;
        JButton transferBtn = Theme.secondaryButton("Transfer Pet Ownership");
        transferBtn.addActionListener(e -> transferPet());
        form.add(transferBtn, g);

        root.add(form, BorderLayout.EAST);
        refreshData();
    }

    @Override
    public void refreshData() {
        model.setRowCount(0);
        currentPets = Session.role() == Role.ADMIN
                ? SampleData.PETS
                : SampleData.petsOf(Session.name());
        for (Pet p : currentPets) {
            model.addRow(new Object[]{p.id, p.name, p.species, p.breed, p.age, p.owner, p.vaccines});
        }
    }

    private Pet selectedPet() {
        int row = table.getSelectedRow();
        if (row < 0 || row >= currentPets.size()) return null;
        return currentPets.get(row);
    }

    private void fillFormFromSelected() {
        Pet p = selectedPet();
        if (p == null) return;
        nameField.setText(p.name);
        speciesBox.setSelectedItem(p.species);
        breedField.setText(p.breed);
        ageField.setText(p.age);
        ownerField.setText(p.owner);
    }

    private void clearForm() {
        nameField.setText("");
        breedField.setText("");
        ageField.setText("");
        ownerField.setText(Session.name());
        transferEmailField.setText("");
        table.clearSelection();
    }

    private void addPet() {
        String name = nameField.getText().trim();
        String breed = breedField.getText().trim();
        String age = ageField.getText().trim();
        String owner = Session.role() == Role.ADMIN && Validators.notBlank(ownerField.getText())
                ? ownerField.getText().trim()
                : Session.name();

        if (!Validators.notBlank(name)) { Theme.showError(this, "Please enter pet name."); return; }
        SampleData.addPet(owner, name, (Species) speciesBox.getSelectedItem(), breed, age);
        refreshData();
        clearForm();
        Theme.showInfo(this, "Pet added and saved to MySQL!");
    }

    private void updatePet() {
        Pet p = selectedPet();
        if (p == null) { Theme.showError(this, "Please select a pet from the table first."); return; }
        String name = nameField.getText().trim();
        if (!Validators.notBlank(name)) { Theme.showError(this, "Pet name cannot be empty."); return; }

        SampleData.updatePet(p, name, (Species) speciesBox.getSelectedItem(),
                breedField.getText().trim(), ageField.getText().trim());
        refreshData();
        Theme.showInfo(this, "Pet updated successfully!");
    }

    private void deletePet() {
        Pet p = selectedPet();
        if (p == null) { Theme.showError(this, "Please select a pet to delete."); return; }
        if (!Theme.confirm(this, "Delete " + p.name + " and all its appointments/notes?")) return;

        SampleData.deletePet(p);
        refreshData();
        clearForm();
        Theme.showInfo(this, "Pet deleted.");
    }

    private void transferPet() {
        Pet p = selectedPet();
        if (p == null) { Theme.showError(this, "Please select a pet to transfer."); return; }
        String email = transferEmailField.getText().trim();
        if (!Validators.email(email)) { Theme.showError(this, "Please enter a valid owner email."); return; }

        String err = SampleData.transferPet(p, email);
        if (err != null) { Theme.showError(this, err); return; }
        refreshData();
        transferEmailField.setText("");
        Theme.showInfo(this, p.name + " transferred successfully!");
    }
}
