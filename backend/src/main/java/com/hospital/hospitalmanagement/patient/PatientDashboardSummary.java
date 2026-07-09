package com.hospital.hospitalmanagement.patient;

public record PatientDashboardSummary(
        long appointments,
        long pendingRegistrationPayments,
        long pendingAppointments,
        long completedAppointments,
        long pendingPrescriptionPayments,
        long pendingPickupPrescriptions
) {
}
