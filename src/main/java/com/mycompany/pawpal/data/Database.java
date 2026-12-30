package com.mycompany.pawpal.data;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * Manages connection to the XAMPP MySQL database named "pawpal"
 * and creates all required tables automatically on first run.
 */
public final class Database {
    private Database() {}

    /** Unit tests set this to false so they never touch the real MySQL database. */
    public static boolean enabled = true;

    // XAMPP MySQL default settings
    public static final String DB_NAME = "pawpal";
    public static final String URL = "jdbc:mysql://localhost:3306/" + DB_NAME
            + "?createDatabaseIfNotExist=true&useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC";
    public static final String USER = "root";
    public static final String PASSWORD = ""; // XAMPP default password is empty

    private static boolean connected = false;
    private static String lastError = "";

    /** Opens a new JDBC connection to the pawpal MySQL database. */
    public static Connection connect() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }

    /** Returns true if the last database connection check succeeded. */
    public static boolean isConnected() {
        return connected;
    }

    /** Returns the last MySQL error message, or empty string if connected. */
    public static String getLastError() {
        return lastError;
    }

    /** Tests the MySQL connection and updates connection status flags. */
    public static boolean testConnection() {
        if (!enabled) {
            connected = false;
            lastError = "Database disabled (test mode).";
            return false;
        }
        try (Connection c = connect()) {
            connected = true;
            lastError = "";
            return true;
        } catch (SQLException e) {
            connected = false;
            lastError = e.getMessage();
            return false;
        }
    }

    /** Creates all separate tables (users, doctors, owners, patients, appointments, medical_notes, messages). */
    public static void createTables() throws SQLException {
        try (Connection c = connect(); Statement s = c.createStatement()) {

            // 1. Users table (login accounts for Admin, Doctor, Owner)
            s.executeUpdate("CREATE TABLE IF NOT EXISTS users ("
                    + "email VARCHAR(100) PRIMARY KEY, "
                    + "password_hash VARCHAR(64) NOT NULL, "
                    + "role VARCHAR(10) NOT NULL, "
                    + "full_name VARCHAR(100) NOT NULL, "
                    + "subtitle VARCHAR(120) DEFAULT '', "
                    + "created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP"
                    + ") ENGINE=InnoDB");

            // 2. Doctors table (separate table for veterinarians)
            s.executeUpdate("CREATE TABLE IF NOT EXISTS doctors ("
                    + "doctor_id INT AUTO_INCREMENT PRIMARY KEY, "
                    + "user_email VARCHAR(100) UNIQUE, "
                    + "full_name VARCHAR(100) NOT NULL, "
                    + "specialty VARCHAR(100) NOT NULL, "
                    + "distance_km DOUBLE DEFAULT 2.0, "
                    + "rating DOUBLE DEFAULT 4.5, "
                    + "color_index INT DEFAULT 0, "
                    + "active TINYINT(1) DEFAULT 1, "
                    + "approved TINYINT(1) DEFAULT 1, "
                    + "phone VARCHAR(30) DEFAULT '', "
                    + "created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP, "
                    + "CONSTRAINT fk_doctors_user FOREIGN KEY (user_email) REFERENCES users(email) "
                    + "ON DELETE SET NULL ON UPDATE CASCADE"
                    + ") ENGINE=InnoDB");

            // 3. Owners table (separate table for pet owners)
            s.executeUpdate("CREATE TABLE IF NOT EXISTS owners ("
                    + "owner_id INT AUTO_INCREMENT PRIMARY KEY, "
                    + "user_email VARCHAR(100) UNIQUE, "
                    + "full_name VARCHAR(100) NOT NULL, "
                    + "phone VARCHAR(30) DEFAULT '', "
                    + "address VARCHAR(200) DEFAULT '', "
                    + "created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP, "
                    + "CONSTRAINT fk_owners_user FOREIGN KEY (user_email) REFERENCES users(email) "
                    + "ON DELETE SET NULL ON UPDATE CASCADE"
                    + ") ENGINE=InnoDB");

            // 4. Patients table (separate table for pets / clinic patients)
            s.executeUpdate("CREATE TABLE IF NOT EXISTS patients ("
                    + "patient_id VARCHAR(30) PRIMARY KEY, "
                    + "owner_id INT NULL, "
                    + "owner_name VARCHAR(100) NOT NULL, "
                    + "name VARCHAR(60) NOT NULL, "
                    + "species VARCHAR(15) NOT NULL, "
                    + "breed VARCHAR(60) DEFAULT '', "
                    + "age VARCHAR(40) DEFAULT '', "
                    + "mood VARCHAR(60) DEFAULT 'Happy & playful', "
                    + "activity_min INT DEFAULT 0, "
                    + "goal_min INT DEFAULT 60, "
                    + "vaccines VARCHAR(60) DEFAULT 'Not set', "
                    + "deworm VARCHAR(60) DEFAULT 'Not set', "
                    + "created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP, "
                    + "INDEX idx_patients_owner_name (owner_name), "
                    + "CONSTRAINT fk_patients_owner FOREIGN KEY (owner_id) REFERENCES owners(owner_id) "
                    + "ON DELETE SET NULL ON UPDATE CASCADE"
                    + ") ENGINE=InnoDB");

            // 5. Appointments table (links patients and doctors)
            s.executeUpdate("CREATE TABLE IF NOT EXISTS appointments ("
                    + "appointment_id INT AUTO_INCREMENT PRIMARY KEY, "
                    + "patient_id VARCHAR(30) NOT NULL, "
                    + "doctor_id INT NULL, "
                    + "place VARCHAR(100) DEFAULT NULL, "
                    + "appt_date VARCHAR(30) NOT NULL, "
                    + "appt_time VARCHAR(20) NOT NULL, "
                    + "reason VARCHAR(80) NOT NULL, "
                    + "issue TEXT, "
                    + "status VARCHAR(15) NOT NULL DEFAULT 'PENDING', "
                    + "created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP, "
                    + "INDEX idx_appt_doctor_slot (doctor_id, appt_date, appt_time), "
                    + "INDEX idx_appt_patient (patient_id), "
                    + "CONSTRAINT fk_appt_patient FOREIGN KEY (patient_id) REFERENCES patients(patient_id) "
                    + "ON DELETE CASCADE ON UPDATE CASCADE, "
                    + "CONSTRAINT fk_appt_doctor FOREIGN KEY (doctor_id) REFERENCES doctors(doctor_id) "
                    + "ON DELETE SET NULL ON UPDATE CASCADE"
                    + ") ENGINE=InnoDB");

            // 6. Medical Notes table
            s.executeUpdate("CREATE TABLE IF NOT EXISTS medical_notes ("
                    + "note_id INT AUTO_INCREMENT PRIMARY KEY, "
                    + "patient_id VARCHAR(30) NOT NULL, "
                    + "doctor_id INT NULL, "
                    + "doctor_name VARCHAR(100) NOT NULL, "
                    + "note_date VARCHAR(30) NOT NULL, "
                    + "note_text TEXT NOT NULL, "
                    + "created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP, "
                    + "INDEX idx_notes_patient (patient_id), "
                    + "CONSTRAINT fk_notes_patient FOREIGN KEY (patient_id) REFERENCES patients(patient_id) "
                    + "ON DELETE CASCADE ON UPDATE CASCADE, "
                    + "CONSTRAINT fk_notes_doctor FOREIGN KEY (doctor_id) REFERENCES doctors(doctor_id) "
                    + "ON DELETE SET NULL ON UPDATE CASCADE"
                    + ") ENGINE=InnoDB");

            // 7. Messages table (chat system between owners and doctors)
            s.executeUpdate("CREATE TABLE IF NOT EXISTS messages ("
                    + "message_id INT AUTO_INCREMENT PRIMARY KEY, "
                    + "sender_email VARCHAR(100) NOT NULL, "
                    + "receiver_email VARCHAR(100) NOT NULL, "
                    + "sender_name VARCHAR(100) NOT NULL, "
                    + "receiver_name VARCHAR(100) NOT NULL, "
                    + "body TEXT NOT NULL, "
                    + "is_read TINYINT(1) DEFAULT 0, "
                    + "sent_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP, "
                    + "INDEX idx_msg_pair (sender_email, receiver_email), "
                    + "INDEX idx_msg_receiver_unread (receiver_email, is_read), "
                    + "CONSTRAINT fk_msg_sender FOREIGN KEY (sender_email) REFERENCES users(email) "
                    + "ON DELETE CASCADE ON UPDATE CASCADE, "
                    + "CONSTRAINT fk_msg_receiver FOREIGN KEY (receiver_email) REFERENCES users(email) "
                    + "ON DELETE CASCADE ON UPDATE CASCADE"
                    + ") ENGINE=InnoDB");

            connected = true;
            lastError = "";
        } catch (SQLException e) {
            connected = false;
            lastError = e.getMessage();
            throw e;
        }
    }
}
