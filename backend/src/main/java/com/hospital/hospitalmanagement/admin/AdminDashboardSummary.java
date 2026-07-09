package com.hospital.hospitalmanagement.admin;

public record AdminDashboardSummary(
        long users,
        long pendingUsers,
        long doctors,
        long patients,
        long pharmacists,
        long appointments,
        long paidAppointments,
        long completedAppointments,
        long unpaidOrders,
        long paidPrescriptions,
        long dispensedPrescriptions,
        long medicines,
        long lowStockMedicines
) {
}
