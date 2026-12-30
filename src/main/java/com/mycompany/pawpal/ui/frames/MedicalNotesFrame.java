package com.mycompany.pawpal.ui.frames;

import com.mycompany.pawpal.data.SampleData;
import com.mycompany.pawpal.data.SampleData.Doctor;
import com.mycompany.pawpal.data.SampleData.Note;
import com.mycompany.pawpal.data.SampleData.Pet;
import com.mycompany.pawpal.model.Role;
import com.mycompany.pawpal.ui.Theme;
import com.mycompany.pawpal.util.Session;
import com.mycompany.pawpal.util.Validators;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

/**
 * View Medical Notes (Owner & Doctor) and add new notes (Doctor).
 */
public class MedicalNotesFrame extends BaseInternalFrame {

    private final DefaultTableModel model;
    private final JComboBox<Pet> petBox = new JComboBox<>();
    private final JTextArea noteArea = new JTextArea(3, 28);

    public MedicalNotesFrame() {
        super("Medical Notes", 820, 480);

        JPanel root = new JPanel(new BorderLayout(12, 12));
        root.setBackground(Theme.BG_PANEL);
        root.setBorder(new EmptyBorder(14, 16, 14, 16));
        setContentPane(root);

        root.add(Theme.titleLabel("Medical Notes"), BorderLayout.NORTH);

        model = new DefaultTableModel(new String[]{"Pet", "Owner", "Doctor", "Date", "Note"}, 0) {
            @Override public boolean isCellEditable(int row, int col) { return false; }
        };
        JTable table = new JTable(model);
        Theme.styleTable(table);
        table.getColumnModel().getColumn(4).setPreferredWidth(360);
        root.add(new JScrollPane(table), BorderLayout.CENTER);

        if (Session.role() == Role.DOCTOR || Session.role() == Role.ADMIN) {
            JPanel addCard = Theme.cardPanel();
            addCard.setLayout(new BorderLayout(8, 8));
            JPanel topRow = new JPanel(new FlowLayout(FlowLayout.LEFT));
            topRow.setOpaque(false);
            topRow.add(new JLabel("Add Note for Patient:"));
            topRow.add(petBox);
            addCard.add(topRow, BorderLayout.NORTH);

            noteArea.setLineWrap(true);
            noteArea.setWrapStyleWord(true);
            addCard.add(new JScrollPane(noteArea), BorderLayout.CENTER);

            JButton addBtn = Theme.successButton("Save Medical Note");
            addBtn.addActionListener(e -> addNote());
            addCard.add(addBtn, BorderLayout.EAST);
            root.add(addCard, BorderLayout.SOUTH);
        }

        refreshData();
    }

    @Override
    public void refreshData() {
        model.setRowCount(0);
        List<Note> notes = Session.role() == Role.OWNER
                ? SampleData.notesFor(Session.name())
                : SampleData.NOTES;
        for (Note n : notes) {
            model.addRow(new Object[]{n.pet.name, n.pet.owner, n.doctor, n.date, n.text});
        }

        petBox.removeAllItems();
        for (Pet p : SampleData.PETS) petBox.addItem(p);
    }

    private void addNote() {
        Pet p = (Pet) petBox.getSelectedItem();
        String text = noteArea.getText().trim();
        if (p == null) return;
        if (!Validators.notBlank(text)) { Theme.showError(this, "Please write a medical note."); return; }

        Doctor d = SampleData.currentDoctor();
        if (d == null) { Theme.showError(this, "No doctor profile available."); return; }
        SampleData.addNote(d, p, text);
        noteArea.setText("");
        refreshData();
        Theme.showInfo(this, "Medical note saved for " + p.name + "!");
    }
}
