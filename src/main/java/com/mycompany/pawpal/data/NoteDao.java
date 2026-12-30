package com.mycompany.pawpal.data;

import com.mycompany.pawpal.data.SampleData.Doctor;
import com.mycompany.pawpal.data.SampleData.Note;
import com.mycompany.pawpal.data.SampleData.Pet;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * All SQL queries for the `medical_notes` table.
 */
public final class NoteDao {
    private NoteDao() {}

    public static int countNotes() throws SQLException {
        try (Connection c = Database.connect();
             Statement s = c.createStatement();
             ResultSet rs = s.executeQuery("SELECT COUNT(*) FROM medical_notes")) {
            rs.next();
            return rs.getInt(1);
        }
    }

    public static int addNote(Note n, Doctor d) throws SQLException {
        String sql = "INSERT INTO medical_notes (patient_id, doctor_id, doctor_name, note_date, note_text) VALUES (?, ?, ?, ?, ?)";
        try (Connection c = Database.connect();
             PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, n.pet.id);
            if (d == null || d.id <= 0) ps.setNull(2, Types.INTEGER);
            else ps.setInt(2, d.id);
            ps.setString(3, n.doctor);
            ps.setString(4, n.date);
            ps.setString(5, n.text);
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    n.id = keys.getInt(1);
                    return n.id;
                }
            }
        }
        return -1;
    }

    public static List<Note> getAllNotes(Map<String, Pet> petsById) throws SQLException {
        List<Note> list = new ArrayList<>();
        String sql = "SELECT * FROM medical_notes ORDER BY note_id DESC";
        try (Connection c = Database.connect();
             Statement s = c.createStatement();
             ResultSet rs = s.executeQuery(sql)) {
            while (rs.next()) {
                Pet pet = petsById.get(rs.getString("patient_id"));
                if (pet == null) continue;
                Note n = new Note(
                        rs.getString("doctor_name"),
                        pet,
                        rs.getString("note_date"),
                        rs.getString("note_text")
                );
                n.id = rs.getInt("note_id");
                list.add(n);
            }
        }
        return list;
    }
}
