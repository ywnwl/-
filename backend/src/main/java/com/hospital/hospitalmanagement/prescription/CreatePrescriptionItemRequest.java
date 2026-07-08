package com.hospital.hospitalmanagement.prescription;

public record CreatePrescriptionItemRequest(Long medicineId, Integer quantity, String usageText, String dosage) {
}
