package com.eevuze.telemedicine.dao;

import com.eevuze.telemedicine.model.Appointment;
import com.eevuze.telemedicine.model.Role;
import com.eevuze.telemedicine.model.User;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;

public class AppointmentDao {
    private static final DateTimeFormatter INPUT_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    public void create(Appointment appointment, User actor) {
        if (actor.getRole() != Role.PATIENT) {
            throw new SecurityException("Only patients can create appointments.");
        }
        String sql = """
            INSERT INTO appointments (doctor_id, patient_id, scheduled_at, status, notes)
            VALUES (?, ?, ?, ?, ?)
            """;
        try (Connection conn = DatabaseManager.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, appointment.getDoctorId());
            ps.setInt(2, actor.getId());
            ps.setTimestamp(3, parseTimestamp(appointment.getScheduledAt()));
            ps.setString(4, appointment.getStatus());
            ps.setString(5, appointment.getNotes());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new IllegalStateException("Failed to create appointment.", e);
        }
    }

    public List<Appointment> listForUser(User actor) {
        String sql = actor.getRole() == Role.DOCTOR
            ? "SELECT * FROM appointments WHERE doctor_id = ?"
            : "SELECT * FROM appointments WHERE patient_id = ?";

        List<Appointment> appointments = new ArrayList<>();
        try (Connection conn = DatabaseManager.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, actor.getId());
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                appointments.add(new Appointment(
                    rs.getInt("id"),
                    rs.getInt("doctor_id"),
                    rs.getInt("patient_id"),
                    rs.getString("scheduled_at"),
                    rs.getString("status"),
                    rs.getString("notes")
                ));
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Failed to list appointments.", e);
        }
        return appointments;
    }

    public void updateStatus(int appointmentId, String newStatus, User actor) {
        if (actor.getRole() != Role.DOCTOR) {
            throw new SecurityException("Only doctors can update appointment status.");
        }
        String sql = "UPDATE appointments SET status = ? WHERE id = ? AND doctor_id = ?";
        try (Connection conn = DatabaseManager.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, newStatus);
            ps.setInt(2, appointmentId);
            ps.setInt(3, actor.getId());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new IllegalStateException("Failed to update appointment status.", e);
        }
    }

    public void delete(int appointmentId, User actor) {
        if (actor.getRole() != Role.PATIENT) {
            throw new SecurityException("Only patients can cancel appointments.");
        }
        String sql = "DELETE FROM appointments WHERE id = ? AND patient_id = ?";
        try (Connection conn = DatabaseManager.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, appointmentId);
            ps.setInt(2, actor.getId());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new IllegalStateException("Failed to delete appointment.", e);
        }
    }

    private Timestamp parseTimestamp(String rawDateTime) {
        try {
            return Timestamp.valueOf(LocalDateTime.parse(rawDateTime.trim(), INPUT_FORMAT));
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException("Invalid schedule format. Use yyyy-MM-dd HH:mm", e);
        }
    }
}
