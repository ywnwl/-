package com.hospital.hospitalmanagement.pharmacist;

import com.hospital.hospitalmanagement.prescription.PrescriptionStatus;
import java.math.BigDecimal;
import java.time.LocalDateTime;

public record PharmacistPrescriptionView(
        Long prescriptionId,
        Long patientId,
        String patientName,
        String medicalCardNo,
        String doctorName,
        String diagnosis,
        PrescriptionStatus status,
        BigDecimal totalAmount,
        long itemCount,
        boolean dispensable,
        LocalDateTime createdAt
) {
}
