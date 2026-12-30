package com.mycompany.pawpal.data;

import com.mycompany.pawpal.data.SampleData.Pet;
import com.mycompany.pawpal.data.SampleData.Species;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * All SQL queries for the separate `patients` table (pets treated at the clinic).
 */
public final class PatientDao {
    private PatientDao() {}

    public static int countPatients() throws SQLException {
        try (Connection c = Database.connect();
             Statement s = c.createStatement();
             ResultSet rs = s.executeQuery("SELECT COUNT(*) FROM patients")) {
            rs.next();
            return rs.getInt(1);
        }
    }

    public static void addPatient(Pet p) throws SQLException {
        Integer ownerId = OwnerDao.findOwnerIdByName(p.owner);
        String sql = "INSERT INTO patients (patient_id, owner_id, owner_name, name, species, breed, age, mood, "
                + "activity_min, goal_min, vaccines, deworm) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection c = Database.connect();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, p.id);
            if (ownerId == null) ps.setNull(2, Types.INTEGER);
            else ps.setInt(2, ownerId);
            ps.setString(3, p.owner);
            ps.setString(4, p.name);
            ps.setString(5, p.species.name());
            ps.setString(6, p.breed);
            ps.setString(7, p.age);
            ps.setString(8, p.mood);
            ps.setInt(9, p.activityMin);
            ps.setInt(10, p.goalMin);
            ps.setString(11, p.vaccines);
            ps.setString(12, p.deworm);
            ps.executeUpdate();
        }
    }

    public static List<Pet> getAllPatients() throws SQLException {
        List<Pet> list = new ArrayList<>();
        String sql = "SELECT * FROM patients ORDER BY name";
        try (Connection c = Database.connect();
             Statement s = c.createStatement();
             ResultSet rs = s.executeQuery(sql)) {
            while (rs.next()) {
                Pet p = new Pet(
                        rs.getString("name"),
                        Species.valueOf(rs.getString("species")),
                        rs.getString("breed"),
                        rs.getString("age"),
                        rs.getString("mood"),
                        rs.getString("owner_name"),
                        rs.getInt("activity_min"),
                        rs.getInt("goal_min"),
                        rs.getString("vaccines"),
                        rs.getString("deworm")
                );
                p.id = rs.getString("patient_id");
                list.add(p);
            }
        }
        return list;
    }

    public static void updatePatient(Pet p) throws SQLException {
        Integer ownerId = OwnerDao.findOwnerIdByName(p.owner);
        String sql = "UPDATE patients SET owner_id=?, owner_name=?, name=?, species=?, breed=?, age=?, mood=?, "
                + "activity_min=?, goal_min=?, vaccines=?, deworm=? WHERE patient_id=?";
        try (Connection c = Database.connect();
             PreparedStatement ps = c.prepareStatement(sql)) {
            if (ownerId == null) ps.setNull(1, Types.INTEGER);
            else ps.setInt(1, ownerId);
            ps.setString(2, p.owner);
            ps.setString(3, p.name);
            ps.setString(4, p.species.name());
            ps.setString(5, p.breed);
            ps.setString(6, p.age);
            ps.setString(7, p.mood);
            ps.setInt(8, p.activityMin);
            ps.setInt(9, p.goalMin);
            ps.setString(10, p.vaccines);
            ps.setString(11, p.deworm);
            ps.setString(12, p.id);
            ps.executeUpdate();
        }
    }

    public static void deletePatient(String patientId) throws SQLException {
        try (Connection c = Database.connect();
             PreparedStatement ps = c.prepareStatement("DELETE FROM patients WHERE patient_id=?")) {
            ps.setString(1, patientId);
            ps.executeUpdate();
        }
    }
}
