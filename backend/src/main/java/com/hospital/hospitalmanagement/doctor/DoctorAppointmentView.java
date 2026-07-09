package com.hospital.hospitalmanagement.doctor;

import com.hospital.hospitalmanagement.appointment.AppointmentStatus;
import com.hospital.hospitalmanagement.medicalrecord.MedicalRecord;
import com.hospital.hospitalmanagement.patient.Patient;
import com.hospital.hospitalmanagement.schedule.DoctorSchedule;
import java.time.LocalDateTime;

public record DoctorAppointmentView(
        Long id,
        String appointmentNo,
        AppointmentStatus status,
        String symptomDesc,
        LocalDateTime createdAt,
        Patient patient,
        Doctor doctor,
        DoctorSchedule schedule,
        MedicalRecord medicalRecord,
        Long medicalRecordId,
        Long prescriptionId,
        boolean canPrescribe
) {
}
