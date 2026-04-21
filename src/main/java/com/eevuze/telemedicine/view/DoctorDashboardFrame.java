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

public class DoctorDashboardFrame extends JFrame {
    private final User doctor;
    private final AppointmentController appointmentController = new AppointmentController();
    private final MedicalRecordController medicalRecordController = new MedicalRecordController();
    private final JTextArea outputArea = new JTextArea();

    public DoctorDashboardFrame(User doctor) {
        this.doctor = doctor;
        setTitle("Doctor Dashboard - " + doctor.getFullName());
        setSize(760, 480);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        JPanel actionPanel = new JPanel(new GridLayout(1, 4, 8, 8));

        JButton viewAppointmentsBtn = new JButton("View Appointments");
        viewAppointmentsBtn.addActionListener(e -> viewAppointments());
        actionPanel.add(viewAppointmentsBtn);

        JButton updateStatusBtn = new JButton("Update Status");
        updateStatusBtn.addActionListener(e -> updateStatus());
        actionPanel.add(updateStatusBtn);

        JButton addRecordBtn = new JButton("Add Medical Record");
        addRecordBtn.addActionListener(e -> addRecord());
        actionPanel.add(addRecordBtn);

        JButton viewRecordsBtn = new JButton("View Patient Records");
        viewRecordsBtn.addActionListener(e -> viewPatientRecords());
        actionPanel.add(viewRecordsBtn);

        outputArea.setEditable(false);
        add(actionPanel, BorderLayout.NORTH);
        add(new JScrollPane(outputArea), BorderLayout.CENTER);
    }

    private void viewAppointments() {
        List<Appointment> appointments = appointmentController.viewAppointments(doctor);
        outputArea.setText("");
        for (Appointment a : appointments) {
            outputArea.append("ID: %d | Patient: %d | Time: %s | Status: %s | Notes: %s%n"
                .formatted(a.getId(), a.getPatientId(), a.getScheduledAt(), a.getStatus(), a.getNotes()));
        }
    }

    private void updateStatus() {
        String id = JOptionPane.showInputDialog(this, "Appointment ID:");
        String status = JOptionPane.showInputDialog(this, "New Status (APPROVED/COMPLETED/CANCELLED):");
        if (id == null || status == null) {
            return;
        }
        appointmentController.updateStatus(doctor, Integer.parseInt(id), status.toUpperCase());
        viewAppointments();
    }

    private void addRecord() {
        String patientId = JOptionPane.showInputDialog(this, "Patient ID:");
        String diagnosis = JOptionPane.showInputDialog(this, "Diagnosis:");
        String prescription = JOptionPane.showInputDialog(this, "Prescription:");
        if (patientId == null || diagnosis == null) {
            return;
        }
        medicalRecordController.addRecord(doctor, Integer.parseInt(patientId), diagnosis, prescription);
        JOptionPane.showMessageDialog(this, "Medical record added.");
    }

    private void viewPatientRecords() {
        String patientId = JOptionPane.showInputDialog(this, "Patient ID:");
        if (patientId == null) {
            return;
        }
        List<MedicalRecord> records = medicalRecordController.listRecords(doctor, Integer.parseInt(patientId));
        outputArea.setText("");
        for (MedicalRecord r : records) {
            outputArea.append("Record %d | Doctor: %d | Diagnosis: %s | Prescription: %s | Date: %s%n"
                .formatted(r.getId(), r.getDoctorId(), r.getDiagnosis(), r.getPrescription(), r.getCreatedAt()));
        }
    }
}
