package com.mycompany.pawpal.data;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

/** Connects to the XAMPP MySQL server and creates the tables the first time the app runs. */
public final class Database {
    private Database() {}

    public static boolean enabled = true;   // unit tests set this to false so they never touch the real database

    // createDatabaseIfNotExist=true -> the "pawpal" database is created for you
    private static final String URL = "jdbc:mysql://localhost:3306/pawpal"
            + "?createDatabaseIfNotExist=true&useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC";
    private static final String USER = "root";
    private static final String PASSWORD = "";   // XAMPP default is an empty password

    public static Connection connect() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }

    public static void createTables() throws SQLException {
        try (Connection c = connect(); Statement s = c.createStatement()) {
            s.executeUpdate("CREATE TABLE IF NOT EXISTS users ("
                    + "email VARCHAR(100) PRIMARY KEY, "
                    + "password VARCHAR(64) NOT NULL, "      // SHA-256 hash, never the real password
                    + "role VARCHAR(10) NOT NULL, "
                    + "name VARCHAR(100) NOT NULL, "
                    + "subtitle VARCHAR(100))");
            s.executeUpdate("CREATE TABLE IF NOT EXISTS pets ("
                    + "id VARCHAR(30) PRIMARY KEY, "
                    + "name VARCHAR(60) NOT NULL, "
                    + "species VARCHAR(10) NOT NULL, "
                    + "breed VARCHAR(60), age VARCHAR(40), mood VARCHAR(60), "
                    + "owner_name VARCHAR(100) NOT NULL, "
                    + "activity_min INT DEFAULT 0, goal_min INT DEFAULT 60, "
                    + "vaccines VARCHAR(60), deworm VARCHAR(60))");
        }
    }
}
