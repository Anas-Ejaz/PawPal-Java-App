package com.mycompany.pawpal.data;

import com.mycompany.pawpal.data.SampleData.User;
import com.mycompany.pawpal.model.Role;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/** All SQL for the users table. */
public final class UserDao {
    private UserDao() {}

    public static int count() throws SQLException {
        try (Connection c = Database.connect(); Statement s = c.createStatement();
             ResultSet rs = s.executeQuery("SELECT COUNT(*) FROM users")) {
            rs.next();
            return rs.getInt(1);
        }
    }

    // CREATE
    public static void insert(User u) throws SQLException {
        String sql = "INSERT INTO users (email, password, role, name, subtitle) VALUES (?, ?, ?, ?, ?)";
        try (Connection c = Database.connect(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, u.email);
            ps.setString(2, u.password);
            ps.setString(3, u.role.name());
            ps.setString(4, u.name);
            ps.setString(5, u.subtitle);
            ps.executeUpdate();
        }
    }

    // READ
    public static List<User> findAll() throws SQLException {
        List<User> list = new ArrayList<>();
        try (Connection c = Database.connect(); Statement s = c.createStatement();
             ResultSet rs = s.executeQuery("SELECT email, password, role, name, subtitle FROM users")) {
            while (rs.next())
                list.add(new User(rs.getString("email"), rs.getString("password"), Role.valueOf(rs.getString("role")),
                        rs.getString("name"), rs.getString("subtitle")));
        }
        return list;
    }
}
