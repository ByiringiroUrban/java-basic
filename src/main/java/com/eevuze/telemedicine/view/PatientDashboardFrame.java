package com.eevuze.telemedicine.view;

import com.eevuze.telemedicine.controller.AppointmentController;
import com.eevuze.telemedicine.controller.MedicalRecordController;
import com.eevuze.telemedicine.model.Appointment;
import com.eevuze.telemedicine.model.MedicalRecord;
import com.eevuze.telemedicine.model.User;

import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.util.List;

public class PatientDashboardFrame extends JFrame {
    private final User patient;
    private final AppointmentController appointmentController = new AppointmentController();
    private final MedicalRecordController medicalRecordController = new MedicalRecordController();
    private final JTextArea outputArea = new JTextArea();

    public PatientDashboardFrame(User patient) {
        this.patient = patient;
        setTitle("Patient Dashboard - " + patient.getFullName());
        setSize(760, 480);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        JPanel actionPanel = new JPanel(new GridLayout(1, 4, 8, 8));

        JButton bookBtn = new JButton("Book Appointment");
        bookBtn.addActionListener(e -> bookAppointment());
        actionPanel.add(bookBtn);

        JButton viewBtn = new JButton("View Appointments");
        viewBtn.addActionListener(e -> viewAppointments());
        actionPanel.add(viewBtn);

        JButton cancelBtn = new JButton("Cancel Appointment");
        cancelBtn.addActionListener(e -> cancelAppointment());
        actionPanel.add(cancelBtn);

        JButton recordsBtn = new JButton("View Medical Records");
        recordsBtn.addActionListener(e -> viewOwnRecords());
        actionPanel.add(recordsBtn);

        outputArea.setEditable(false);
        add(actionPanel, BorderLayout.NORTH);
        add(new JScrollPane(outputArea), BorderLayout.CENTER);
    }

    private void bookAppointment() {
        String doctorId = JOptionPane.showInputDialog(this, "Doctor ID (sample: 1):");
        String dateTime = JOptionPane.showInputDialog(this, "Schedule format: yyyy-MM-dd HH:mm (e.g. 2026-04-22 10:00):");
        String notes = JOptionPane.showInputDialog(this, "Notes:");
        if (doctorId == null || dateTime == null) {
            return;
        }
        try {
            appointmentController.bookAppointment(patient, Integer.parseInt(doctorId), dateTime, notes);
            JOptionPane.showMessageDialog(this, "Appointment booked.");
            viewAppointments();
        } catch (RuntimeException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Booking Failed", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void viewAppointments() {
        List<Appointment> appointments = appointmentController.viewAppointments(patient);
        outputArea.setText("");
        for (Appointment a : appointments) {
            outputArea.append("ID: %d | Doctor: %d | Time: %s | Status: %s | Notes: %s%n"
                .formatted(a.getId(), a.getDoctorId(), a.getScheduledAt(), a.getStatus(), a.getNotes()));
        }
    }

    private void cancelAppointment() {
        String id = JOptionPane.showInputDialog(this, "Appointment ID:");
        if (id == null) {
            return;
        }
        appointmentController.cancel(patient, Integer.parseInt(id));
        viewAppointments();
    }

    private void viewOwnRecords() {
        List<MedicalRecord> records = medicalRecordController.listRecords(patient, patient.getId());
        outputArea.setText("");
        for (MedicalRecord r : records) {
            outputArea.append("Record %d | Diagnosis: %s | Prescription: %s | Date: %s%n"
                .formatted(r.getId(), r.getDiagnosis(), r.getPrescription(), r.getCreatedAt()));
        }
    }
}
