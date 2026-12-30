package com.mycompany.pawpal.data;

import com.mycompany.pawpal.data.SampleData.Appt;
import com.mycompany.pawpal.data.SampleData.Doctor;
import com.mycompany.pawpal.data.SampleData.Pet;
import com.mycompany.pawpal.data.SampleData.Status;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * All SQL queries for the `appointments` table (links patients and doctors).
 */
public final class AppointmentDao {
    private AppointmentDao() {}

    public static int countAppointments() throws SQLException {
        try (Connection c = Database.connect();
             Statement s = c.createStatement();
             ResultSet rs = s.executeQuery("SELECT COUNT(*) FROM appointments")) {
            rs.next();
            return rs.getInt(1);
        }
    }

    public static int addAppointment(Appt a) throws SQLException {
        String sql = "INSERT INTO appointments (patient_id, doctor_id, place, appt_date, appt_time, reason, issue, status) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection c = Database.connect();
             PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, a.pet.id);
            if (a.doctor == null || a.doctor.id <= 0) ps.setNull(2, Types.INTEGER);
            else ps.setInt(2, a.doctor.id);
            ps.setString(3, a.place);
            ps.setString(4, a.date);
            ps.setString(5, a.time);
            ps.setString(6, a.reason);
            ps.setString(7, a.issue);
            ps.setString(8, a.status.name());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    a.id = keys.getInt(1);
                    return a.id;
                }
            }
        }
        return -1;
    }

    public static List<Appt> getAllAppointments(Map<String, Pet> petsById, Map<Integer, Doctor> doctorsById) throws SQLException {
        List<Appt> list = new ArrayList<>();
        String sql = "SELECT * FROM appointments ORDER BY appointment_id";
        try (Connection c = Database.connect();
             Statement s = c.createStatement();
             ResultSet rs = s.executeQuery(sql)) {
            while (rs.next()) {
                Pet pet = petsById.get(rs.getString("patient_id"));
                if (pet == null) continue;
                int docId = rs.getInt("doctor_id");
                Doctor doc = rs.wasNull() ? null : doctorsById.get(docId);
                Appt a = new Appt(
                        pet,
                        doc,
                        rs.getString("place"),
                        rs.getString("appt_date"),
                        rs.getString("appt_time"),
                        rs.getString("reason"),
                        rs.getString("issue"),
                        Status.valueOf(rs.getString("status"))
                );
                a.id = rs.getInt("appointment_id");
                list.add(a);
            }
        }
        return list;
    }

    public static void updateAppointment(Appt a) throws SQLException {
        if (a.id <= 0) return;
        String sql = "UPDATE appointments SET doctor_id=?, appt_time=?, status=? WHERE appointment_id=?";
        try (Connection c = Database.connect();
             PreparedStatement ps = c.prepareStatement(sql)) {
            if (a.doctor == null || a.doctor.id <= 0) ps.setNull(1, Types.INTEGER);
            else ps.setInt(1, a.doctor.id);
            ps.setString(2, a.time);
            ps.setString(3, a.status.name());
            ps.setInt(4, a.id);
            ps.executeUpdate();
        }
    }

    public static void deleteAppointment(int appointmentId) throws SQLException {
        try (Connection c = Database.connect();
             PreparedStatement ps = c.prepareStatement("DELETE FROM appointments WHERE appointment_id=?")) {
            ps.setInt(1, appointmentId);
            ps.executeUpdate();
        }
    }
}
