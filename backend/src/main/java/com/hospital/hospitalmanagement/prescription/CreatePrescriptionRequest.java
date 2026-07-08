package com.hospital.hospitalmanagement.prescription;

import java.util.List;

public record CreatePrescriptionRequest(Long recordId, List<CreatePrescriptionItemRequest> items) {
}
