package com.hospital.hospitalmanagement.prescription;

import java.util.List;

public record CreateAppointmentPrescriptionRequest(List<CreatePrescriptionItemRequest> items) {
}
