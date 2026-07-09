package com.hospital.hospitalmanagement.admin;

import com.hospital.hospitalmanagement.appointment.AppointmentRepository;
import com.hospital.hospitalmanagement.appointment.AppointmentStatus;
import com.hospital.hospitalmanagement.common.ApiResponse;
import com.hospital.hospitalmanagement.doctor.DoctorRepository;
import com.hospital.hospitalmanagement.medicine.MedicineRepository;
import com.hospital.hospitalmanagement.order.OrderRepository;
import com.hospital.hospitalmanagement.order.OrderStatus;
import com.hospital.hospitalmanagement.patient.PatientRepository;
import com.hospital.hospitalmanagement.pharmacist.PharmacistRepository;
import com.hospital.hospitalmanagement.prescription.PrescriptionRepository;
import com.hospital.hospitalmanagement.prescription.PrescriptionStatus;
import com.hospital.hospitalmanagement.user.UserRepository;
import com.hospital.hospitalmanagement.user.UserStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin/dashboard")
public class AdminDashboardController {
    private final UserRepository userRepository;
    private final DoctorRepository doctorRepository;
    private final PatientRepository patientRepository;
    private final PharmacistRepository pharmacistRepository;
    private final AppointmentRepository appointmentRepository;
    private final OrderRepository orderRepository;
    private final PrescriptionRepository prescriptionRepository;
    private final MedicineRepository medicineRepository;

    public AdminDashboardController(UserRepository userRepository, DoctorRepository doctorRepository,
                                    PatientRepository patientRepository, PharmacistRepository pharmacistRepository,
                                    AppointmentRepository appointmentRepository,
                                    OrderRepository orderRepository, PrescriptionRepository prescriptionRepository,
                                    MedicineRepository medicineRepository) {
        this.userRepository = userRepository;
        this.doctorRepository = doctorRepository;
        this.patientRepository = patientRepository;
        this.pharmacistRepository = pharmacistRepository;
        this.appointmentRepository = appointmentRepository;
        this.orderRepository = orderRepository;
        this.prescriptionRepository = prescriptionRepository;
        this.medicineRepository = medicineRepository;
    }

    @GetMapping
    public ApiResponse<AdminDashboardSummary> dashboard() {
        return ApiResponse.ok(new AdminDashboardSummary(
                userRepository.count(),
                userRepository.findAll().stream().filter(user -> user.getStatus() == UserStatus.PENDING).count(),
                doctorRepository.count(),
                patientRepository.count(),
                pharmacistRepository.count(),
                appointmentRepository.count(),
                appointmentRepository.findAll().stream().filter(item -> item.getStatus() == AppointmentStatus.PAID).count(),
                appointmentRepository.findAll().stream().filter(item -> item.getStatus() == AppointmentStatus.COMPLETED).count(),
                orderRepository.findAll().stream().filter(item -> item.getStatus() == OrderStatus.UNPAID).count(),
                prescriptionRepository.findAll().stream().filter(item -> item.getStatus() == PrescriptionStatus.PAID).count(),
                prescriptionRepository.findAll().stream().filter(item -> item.getStatus() == PrescriptionStatus.DISPENSED).count(),
                medicineRepository.count(),
                medicineRepository.findAll().stream().filter(item -> item.getStock() != null && item.getStock() <= 20).count()
        ));
    }
}
