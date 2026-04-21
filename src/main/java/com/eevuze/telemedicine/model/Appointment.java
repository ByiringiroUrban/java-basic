package com.eevuze.telemedicine.model;

public class Appointment {
    private final int id;
    private final int doctorId;
    private final int patientId;
    private final String scheduledAt;
    private final String status;
    private final String notes;

    public Appointment(int id, int doctorId, int patientId, String scheduledAt, String status, String notes) {
        this.id = id;
        this.doctorId = doctorId;
        this.patientId = patientId;
        this.scheduledAt = scheduledAt;
        this.status = status;
        this.notes = notes;
    }

    public int getId() {
        return id;
    }

    public int getDoctorId() {
        return doctorId;
    }

    public int getPatientId() {
        return patientId;
    }

    public String getScheduledAt() {
        return scheduledAt;
    }

    public String getStatus() {
        return status;
    }

    public String getNotes() {
        return notes;
    }
}
