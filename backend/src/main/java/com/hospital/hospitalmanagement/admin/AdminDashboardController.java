package com.hospital.hospitalmanagement.admin;

import com.hospital.hospitalmanagement.appointment.AppointmentRepository;
import com.hospital.hospitalmanagement.common.ApiResponse;
import com.hospital.hospitalmanagement.medicine.MedicineRepository;
import com.hospital.hospitalmanagement.order.OrderRepository;
import com.hospital.hospitalmanagement.prescription.PrescriptionRepository;
import com.hospital.hospitalmanagement.user.Role;
import com.hospital.hospitalmanagement.user.UserRepository;
import java.util.Map;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin/dashboard")
public class AdminDashboardController {
    private final UserRepository userRepository;
    private final AppointmentRepository appointmentRepository;
    private final OrderRepository orderRepository;
    private final PrescriptionRepository prescriptionRepository;
    private final MedicineRepository medicineRepository;

    public AdminDashboardController(UserRepository userRepository, AppointmentRepository appointmentRepository,
                                    OrderRepository orderRepository, PrescriptionRepository prescriptionRepository,
                                    MedicineRepository medicineRepository) {
        this.userRepository = userRepository;
        this.appointmentRepository = appointmentRepository;
        this.orderRepository = orderRepository;
        this.prescriptionRepository = prescriptionRepository;
        this.medicineRepository = medicineRepository;
    }

    @GetMapping
    public ApiResponse<Map<String, Long>> dashboard() {
        return ApiResponse.ok(Map.of(
                "patients", userRepository.countByRole(Role.PATIENT),
                "doctors", userRepository.countByRole(Role.DOCTOR),
                "appointments", appointmentRepository.count(),
                "orders", orderRepository.count(),
                "prescriptions", prescriptionRepository.count(),
                "medicines", medicineRepository.count()
        ));
    }
}
