package com.eevuze.telemedicine.controller;

import com.eevuze.telemedicine.dao.AppointmentDao;
import com.eevuze.telemedicine.model.Appointment;
import com.eevuze.telemedicine.model.User;

import java.util.List;

public class AppointmentController {
    private final AppointmentDao appointmentDao = new AppointmentDao();

    public void bookAppointment(User patient, int doctorId, String scheduledAt, String notes) {
        Appointment appointment = new Appointment(0, doctorId, patient.getId(), scheduledAt, "PENDING", notes);
        appointmentDao.create(appointment, patient);
    }

    public List<Appointment> viewAppointments(User actor) {
        return appointmentDao.listForUser(actor);
    }

    public void updateStatus(User doctor, int appointmentId, String status) {
        appointmentDao.updateStatus(appointmentId, status, doctor);
    }

    public void cancel(User patient, int appointmentId) {
        appointmentDao.delete(appointmentId, patient);
    }
}
