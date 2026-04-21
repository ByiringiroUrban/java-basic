package com.eevuze.telemedicine.dao;

import com.eevuze.telemedicine.model.MedicalRecord;
import com.eevuze.telemedicine.model.Role;
import com.eevuze.telemedicine.model.User;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class MedicalRecordDao {
    public void create(MedicalRecord record, User actor) {
        if (actor.getRole() != Role.DOCTOR) {
            throw new SecurityException("Only doctors can create medical records.");
        }
        String sql = """
            INSERT INTO medical_records (patient_id, doctor_id, diagnosis, prescription, created_at)
            VALUES (?, ?, ?, ?, CURRENT_TIMESTAMP)
            """;
        try (Connection conn = DatabaseManager.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, record.getPatientId());
            ps.setInt(2, actor.getId());
            ps.setString(3, record.getDiagnosis());
            ps.setString(4, record.getPrescription());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new IllegalStateException("Failed to create medical record.", e);
        }
    }

    public List<MedicalRecord> listByPatient(int patientId, User actor) {
        if (actor.getRole() == Role.PATIENT && actor.getId() != patientId) {
            throw new SecurityException("Patients can only view their own records.");
        }
        String sql = "SELECT * FROM medical_records WHERE patient_id = ?";
        List<MedicalRecord> records = new ArrayList<>();
        try (Connection conn = DatabaseManager.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, patientId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                records.add(new MedicalRecord(
                    rs.getInt("id"),
                    rs.getInt("patient_id"),
                    rs.getInt("doctor_id"),
                    rs.getString("diagnosis"),
                    rs.getString("prescription"),
                    rs.getString("created_at")
                ));
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Failed to list medical records.", e);
        }
        return records;
    }

    public void delete(int recordId, User actor) {
        if (actor.getRole() != Role.DOCTOR) {
            throw new SecurityException("Only doctors can delete records.");
        }
        String sql = "DELETE FROM medical_records WHERE id = ? AND doctor_id = ?";
        try (Connection conn = DatabaseManager.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, recordId);
            ps.setInt(2, actor.getId());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new IllegalStateException("Failed to delete medical record.", e);
        }
    }
}
