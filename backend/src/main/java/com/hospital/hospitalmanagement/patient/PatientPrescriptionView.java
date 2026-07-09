package com.hospital.hospitalmanagement.patient;

import com.hospital.hospitalmanagement.prescription.PrescriptionStatus;
import java.math.BigDecimal;
import java.time.LocalDateTime;

public record PatientPrescriptionView(
        Long prescriptionId,
        Long appointmentId,
        Long medicalRecordId,
        String doctorName,
        String diagnosis,
        String advice,
        PrescriptionStatus status,
        BigDecimal totalAmount,
        LocalDateTime createdAt
) {
}
