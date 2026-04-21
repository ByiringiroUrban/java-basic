package com.eevuze.telemedicine.model;

public class MedicalRecord {
    private final int id;
    private final int patientId;
    private final int doctorId;
    private final String diagnosis;
    private final String prescription;
    private final String createdAt;

    public MedicalRecord(int id, int patientId, int doctorId, String diagnosis, String prescription, String createdAt) {
        this.id = id;
        this.patientId = patientId;
        this.doctorId = doctorId;
        this.diagnosis = diagnosis;
        this.prescription = prescription;
        this.createdAt = createdAt;
    }

    public int getId() {
        return id;
    }

    public int getPatientId() {
        return patientId;
    }

    public int getDoctorId() {
        return doctorId;
    }

    public String getDiagnosis() {
        return diagnosis;
    }

    public String getPrescription() {
        return prescription;
    }

    public String getCreatedAt() {
        return createdAt;
    }
}
