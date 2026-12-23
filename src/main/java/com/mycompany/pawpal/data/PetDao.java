package com.mycompany.pawpal.data;

import com.mycompany.pawpal.data.SampleData.Pet;
import com.mycompany.pawpal.data.SampleData.Species;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/** All SQL for the pets table: Create, Read, Update, Delete. */
public final class PetDao {
    private PetDao() {}

    // CREATE
    public static void insert(Pet p) throws SQLException {
        String sql = "INSERT INTO pets (id, name, species, breed, age, mood, owner_name, activity_min, goal_min, vaccines, deworm) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection c = Database.connect(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, p.id);
            ps.setString(2, p.name);
            ps.setString(3, p.species.name());
            ps.setString(4, p.breed);
            ps.setString(5, p.age);
            ps.setString(6, p.mood);
            ps.setString(7, p.owner);
            ps.setInt(8, p.activityMin);
            ps.setInt(9, p.goalMin);
            ps.setString(10, p.vaccines);
            ps.setString(11, p.deworm);
            ps.executeUpdate();
        }
    }

    // READ
    public static List<Pet> findAll() throws SQLException {
        List<Pet> list = new ArrayList<>();
        try (Connection c = Database.connect(); Statement s = c.createStatement();
             ResultSet rs = s.executeQuery("SELECT * FROM pets")) {
            while (rs.next()) {
                Pet p = new Pet(rs.getString("name"), Species.valueOf(rs.getString("species")), rs.getString("breed"),
                        rs.getString("age"), rs.getString("mood"), rs.getString("owner_name"),
                        rs.getInt("activity_min"), rs.getInt("goal_min"), rs.getString("vaccines"), rs.getString("deworm"));
                p.id = rs.getString("id");
                list.add(p);
            }
        }
        return list;
    }

    // UPDATE (also used for "transfer ownership", which only changes owner_name)
    public static void update(Pet p) throws SQLException {
        String sql = "UPDATE pets SET name=?, species=?, breed=?, age=?, mood=?, owner_name=?, "
                + "activity_min=?, goal_min=?, vaccines=?, deworm=? WHERE id=?";
        try (Connection c = Database.connect(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, p.name);
            ps.setString(2, p.species.name());
            ps.setString(3, p.breed);
            ps.setString(4, p.age);
            ps.setString(5, p.mood);
            ps.setString(6, p.owner);
            ps.setInt(7, p.activityMin);
            ps.setInt(8, p.goalMin);
            ps.setString(9, p.vaccines);
            ps.setString(10, p.deworm);
            ps.setString(11, p.id);
            ps.executeUpdate();
        }
    }

    // DELETE
    public static void delete(String id) throws SQLException {
        try (Connection c = Database.connect(); PreparedStatement ps = c.prepareStatement("DELETE FROM pets WHERE id=?")) {
            ps.setString(1, id);
            ps.executeUpdate();
        }
    }
}
