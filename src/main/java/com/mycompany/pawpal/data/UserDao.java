package com.mycompany.pawpal.data;

import com.mycompany.pawpal.data.SampleData.User;
import com.mycompany.pawpal.model.Role;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * All SQL queries for the `users` table (Admin, Doctor, Owner login accounts).
 */
public final class UserDao {
    private UserDao() {}

    public static int countUsers() throws SQLException {
        try (Connection c = Database.connect();
             Statement s = c.createStatement();
             ResultSet rs = s.executeQuery("SELECT COUNT(*) FROM users")) {
            rs.next();
            return rs.getInt(1);
        }
    }

    public static void addUser(User u) throws SQLException {
        String sql = "INSERT IGNORE INTO users (email, password_hash, role, full_name, subtitle) VALUES (?, ?, ?, ?, ?)";
        try (Connection c = Database.connect();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, u.email);
            ps.setString(2, u.password);
            ps.setString(3, u.role.name());
            ps.setString(4, u.name);
            ps.setString(5, u.subtitle);
            ps.executeUpdate();
        }
    }

    public static List<User> getAllUsers() throws SQLException {
        List<User> list = new ArrayList<>();
        String sql = "SELECT email, password_hash, role, full_name, subtitle FROM users ORDER BY role, full_name";
        try (Connection c = Database.connect();
             Statement s = c.createStatement();
             ResultSet rs = s.executeQuery(sql)) {
            while (rs.next()) {
                list.add(new User(
                        rs.getString("email"),
                        rs.getString("password_hash"),
                        Role.valueOf(rs.getString("role")),
                        rs.getString("full_name"),
                        rs.getString("subtitle")
                ));
            }
        }
        return list;
    }

    public static void updateUserProfile(String email, String fullName, String subtitle) throws SQLException {
        String sql = "UPDATE users SET full_name=?, subtitle=? WHERE email=?";
        try (Connection c = Database.connect();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, fullName);
            ps.setString(2, subtitle);
            ps.setString(3, email);
            ps.executeUpdate();
        }
    }

    public static void updatePassword(String email, String newPasswordHash) throws SQLException {
        String sql = "UPDATE users SET password_hash=? WHERE email=?";
        try (Connection c = Database.connect();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, newPasswordHash);
            ps.setString(2, email);
            ps.executeUpdate();
        }
    }
}
