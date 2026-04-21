package com.eevuze.telemedicine.controller;

import com.eevuze.telemedicine.dao.MedicalRecordDao;
import com.eevuze.telemedicine.model.MedicalRecord;
import com.eevuze.telemedicine.model.User;

import java.util.List;

public class MedicalRecordController {
    private final MedicalRecordDao medicalRecordDao = new MedicalRecordDao();

    public void addRecord(User doctor, int patientId, String diagnosis, String prescription) {
        MedicalRecord record = new MedicalRecord(0, patientId, doctor.getId(), diagnosis, prescription, null);
        medicalRecordDao.create(record, doctor);
    }

    public List<MedicalRecord> listRecords(User actor, int patientId) {
        return medicalRecordDao.listByPatient(patientId, actor);
    }

    public void deleteRecord(User doctor, int recordId) {
        medicalRecordDao.delete(recordId, doctor);
    }
}
