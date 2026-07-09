package com.hospital.hospitalmanagement.doctor;

public record DoctorDashboardSummary(
        long appointments,
        long paidAppointments,
        long completedAppointments,
        long records,
        long prescribableAppointments,
        long prescribedAppointments
) {
}
