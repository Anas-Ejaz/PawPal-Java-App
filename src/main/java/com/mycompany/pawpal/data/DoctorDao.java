package com.mycompany.pawpal.data;

import com.mycompany.pawpal.data.SampleData.Doctor;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * All SQL queries for the separate `doctors` table.
 */
public final class DoctorDao {
    private DoctorDao() {}

    public static int countDoctors() throws SQLException {
        try (Connection c = Database.connect();
             Statement s = c.createStatement();
             ResultSet rs = s.executeQuery("SELECT COUNT(*) FROM doctors")) {
            rs.next();
            return rs.getInt(1);
        }
    }

    /** Inserts a doctor and stores the generated doctor_id back onto the object. */
    public static int addDoctor(Doctor d) throws SQLException {
        String sql = "INSERT INTO doctors (user_email, full_name, specialty, distance_km, rating, color_index, active, approved, phone) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection c = Database.connect();
             PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            if (d.email == null || d.email.isBlank()) ps.setNull(1, Types.VARCHAR);
            else ps.setString(1, d.email);
            ps.setString(2, d.name);
            ps.setString(3, d.specialty);
            ps.setDouble(4, d.km);
            ps.setDouble(5, d.rating);
            ps.setInt(6, d.color);
            ps.setBoolean(7, d.active);
            ps.setBoolean(8, d.approved);
            ps.setString(9, d.phone == null ? "" : d.phone);
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    d.id = keys.getInt(1);
                    return d.id;
                }
            }
        }
        return -1;
    }

    public static List<Doctor> getAllDoctors() throws SQLException {
        List<Doctor> list = new ArrayList<>();
        String sql = "SELECT * FROM doctors ORDER BY doctor_id";
        try (Connection c = Database.connect();
             Statement s = c.createStatement();
             ResultSet rs = s.executeQuery(sql)) {
            while (rs.next()) {
                Doctor d = new Doctor(
                        rs.getString("full_name"),
                        rs.getString("specialty"),
                        rs.getDouble("distance_km"),
                        rs.getDouble("rating"),
                        rs.getInt("color_index")
                );
                d.id = rs.getInt("doctor_id");
                d.email = rs.getString("user_email");
                d.active = rs.getBoolean("active");
                d.approved = rs.getBoolean("approved");
                d.phone = rs.getString("phone");
                list.add(d);
            }
        }
        return list;
    }

    public static void updateDoctor(Doctor d) throws SQLException {
        String sql = "UPDATE doctors SET full_name=?, specialty=?, distance_km=?, rating=?, active=?, approved=?, phone=? WHERE doctor_id=?";
        try (Connection c = Database.connect();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, d.name);
            ps.setString(2, d.specialty);
            ps.setDouble(3, d.km);
            ps.setDouble(4, d.rating);
            ps.setBoolean(5, d.active);
            ps.setBoolean(6, d.approved);
            ps.setString(7, d.phone == null ? "" : d.phone);
            ps.setInt(8, d.id);
            ps.executeUpdate();
        }
    }

    public static void setDoctorActive(int doctorId, boolean active) throws SQLException {
        String sql = "UPDATE doctors SET active=? WHERE doctor_id=?";
        try (Connection c = Database.connect();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setBoolean(1, active);
            ps.setInt(2, doctorId);
            ps.executeUpdate();
        }
    }

    public static void approveDoctor(int doctorId) throws SQLException {
        String sql = "UPDATE doctors SET approved=1, active=1 WHERE doctor_id=?";
        try (Connection c = Database.connect();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, doctorId);
            ps.executeUpdate();
        }
    }

    public static void deleteDoctor(int doctorId) throws SQLException {
        String sql = "DELETE FROM doctors WHERE doctor_id=?";
        try (Connection c = Database.connect();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, doctorId);
            ps.executeUpdate();
        }
    }
}
