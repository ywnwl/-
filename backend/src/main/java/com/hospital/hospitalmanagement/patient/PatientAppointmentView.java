package com.hospital.hospitalmanagement.patient;

import com.hospital.hospitalmanagement.appointment.AppointmentStatus;
import java.time.LocalDate;
import java.time.LocalDateTime;

public record PatientAppointmentView(
        Long appointmentId,
        String appointmentNo,
        AppointmentStatus status,
        String nextAction,
        Long patientId,
        String medicalCardNo,
        Long doctorId,
        String doctorName,
        String departmentName,
        LocalDate workDate,
        String timeSlot,
        String symptomDesc,
        LocalDateTime createdAt
) {
}
