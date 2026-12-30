package com.mycompany.pawpal.data;

import java.sql.*;

/**
 * All SQL queries for the separate `owners` table.
 */
public final class OwnerDao {
    private OwnerDao() {}

    public static int addOwnerIfMissing(String userEmail, String fullName, String phone, String address) throws SQLException {
        Integer existing = findOwnerIdByEmail(userEmail);
        if (existing != null) return existing;

        String sql = "INSERT INTO owners (user_email, full_name, phone, address) VALUES (?, ?, ?, ?)";
        try (Connection c = Database.connect();
             PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            if (userEmail == null || userEmail.isBlank()) ps.setNull(1, Types.VARCHAR);
            else ps.setString(1, userEmail);
            ps.setString(2, fullName);
            ps.setString(3, phone == null ? "" : phone);
            ps.setString(4, address == null ? "" : address);
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) return keys.getInt(1);
            }
        }
        return -1;
    }

    public static Integer findOwnerIdByEmail(String email) throws SQLException {
        if (email == null || email.isBlank()) return null;
        String sql = "SELECT owner_id FROM owners WHERE user_email=?";
        try (Connection c = Database.connect();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, email);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : null;
            }
        }
    }

    public static Integer findOwnerIdByName(String fullName) throws SQLException {
        if (fullName == null || fullName.isBlank()) return null;
        String sql = "SELECT owner_id FROM owners WHERE full_name=? LIMIT 1";
        try (Connection c = Database.connect();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, fullName);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : null;
            }
        }
    }
}
