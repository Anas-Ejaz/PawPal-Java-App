package com.mycompany.pawpal.ui.frames;

import com.mycompany.pawpal.data.SampleData;
import com.mycompany.pawpal.data.SampleData.Pet;
import com.mycompany.pawpal.ui.Theme;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

/**
 * Doctor view of all patients with quick search filter.
 */
public class PatientsListFrame extends BaseInternalFrame {

    private final DefaultTableModel model;
    private final JTextField searchField = new JTextField(18);

    public PatientsListFrame() {
        super("Patients", 840, 460);

        JPanel root = new JPanel(new BorderLayout(12, 12));
        root.setBackground(Theme.BG_PANEL);
        root.setBorder(new EmptyBorder(14, 16, 14, 16));
        setContentPane(root);

        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);
        top.add(Theme.titleLabel("Clinic Patients"), BorderLayout.WEST);
        JPanel searchBar = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        searchBar.setOpaque(false);
        searchBar.add(new JLabel("Search:"));
        searchBar.add(searchField);
        JButton sBtn = Theme.primaryButton("Filter");
        sBtn.addActionListener(e -> refreshData());
        searchBar.add(sBtn);
        top.add(searchBar, BorderLayout.EAST);
        root.add(top, BorderLayout.NORTH);

        model = new DefaultTableModel(new String[]{"ID", "Name", "Species", "Breed", "Age", "Owner", "Mood", "Vaccines"}, 0) {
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
        String q = searchField.getText().trim().toLowerCase();
        for (Pet p : SampleData.PETS) {
            if (!q.isEmpty() && !p.name.toLowerCase().contains(q)
                    && !p.owner.toLowerCase().contains(q)
                    && !p.breed.toLowerCase().contains(q)) continue;
            model.addRow(new Object[]{p.id, p.name, p.species, p.breed, p.age, p.owner, p.mood, p.vaccines});
        }
    }
}
