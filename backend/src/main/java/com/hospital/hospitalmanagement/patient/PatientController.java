package com.hospital.hospitalmanagement.patient;

import com.hospital.hospitalmanagement.appointment.Appointment;
import com.hospital.hospitalmanagement.appointment.AppointmentRepository;
import com.hospital.hospitalmanagement.appointment.AppointmentStatus;
import com.hospital.hospitalmanagement.appointment.AppointmentService;
import com.hospital.hospitalmanagement.appointment.CreateAppointmentRequest;
import com.hospital.hospitalmanagement.common.ApiResponse;
import com.hospital.hospitalmanagement.common.CurrentUser;
import com.hospital.hospitalmanagement.department.Department;
import com.hospital.hospitalmanagement.department.DepartmentRepository;
import com.hospital.hospitalmanagement.doctor.Doctor;
import com.hospital.hospitalmanagement.doctor.DoctorRepository;
import com.hospital.hospitalmanagement.medicalrecord.MedicalRecord;
import com.hospital.hospitalmanagement.medicalrecord.MedicalRecordRepository;
import com.hospital.hospitalmanagement.order.Order;
import com.hospital.hospitalmanagement.order.OrderStatus;
import com.hospital.hospitalmanagement.order.OrderType;
import com.hospital.hospitalmanagement.order.OrderRepository;
import com.hospital.hospitalmanagement.order.OrderService;
import com.hospital.hospitalmanagement.prescription.Prescription;
import com.hospital.hospitalmanagement.prescription.PrescriptionStatus;
import com.hospital.hospitalmanagement.prescription.PrescriptionRepository;
import com.hospital.hospitalmanagement.schedule.DoctorSchedule;
import com.hospital.hospitalmanagement.schedule.DoctorScheduleRepository;
import java.time.LocalDate;
import java.util.List;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/patient")
public class PatientController {
    private final PatientRepository patientRepository;
    private final DepartmentRepository departmentRepository;
    private final DoctorRepository doctorRepository;
    private final DoctorScheduleRepository scheduleRepository;
    private final AppointmentRepository appointmentRepository;
    private final AppointmentService appointmentService;
    private final OrderRepository orderRepository;
    private final OrderService orderService;
    private final MedicalRecordRepository medicalRecordRepository;
    private final PrescriptionRepository prescriptionRepository;

    public PatientController(PatientRepository patientRepository, DepartmentRepository departmentRepository,
                             DoctorRepository doctorRepository, DoctorScheduleRepository scheduleRepository,
                             AppointmentRepository appointmentRepository, AppointmentService appointmentService,
                             OrderRepository orderRepository, OrderService orderService,
                             MedicalRecordRepository medicalRecordRepository, PrescriptionRepository prescriptionRepository) {
        this.patientRepository = patientRepository;
        this.departmentRepository = departmentRepository;
        this.doctorRepository = doctorRepository;
        this.scheduleRepository = scheduleRepository;
        this.appointmentRepository = appointmentRepository;
        this.appointmentService = appointmentService;
        this.orderRepository = orderRepository;
        this.orderService = orderService;
        this.medicalRecordRepository = medicalRecordRepository;
        this.prescriptionRepository = prescriptionRepository;
    }

    @GetMapping("/profile")
    public ApiResponse<Patient> profile(@RequestHeader("Authorization") String authorization) {
        return ApiResponse.ok(patientRepository.findByUserId(CurrentUser.userId(authorization)).orElseThrow());
    }

    @PutMapping("/profile")
    public ApiResponse<Patient> updateProfile(@RequestHeader("Authorization") String authorization, @RequestBody Patient value) {
        Patient patient = patientRepository.findByUserId(CurrentUser.userId(authorization)).orElseThrow();
        value.setId(patient.getId());
        value.setUser(patient.getUser());
        return ApiResponse.ok(patientRepository.save(value));
    }

    @GetMapping("/departments")
    public ApiResponse<List<Department>> departments() { return ApiResponse.ok(departmentRepository.findAll()); }

    @GetMapping("/doctors")
    public ApiResponse<List<Doctor>> doctors(@RequestParam(required = false) Long departmentId) {
        return ApiResponse.ok(departmentId == null ? doctorRepository.findAll() : doctorRepository.findByDepartmentId(departmentId));
    }

    @GetMapping("/schedules")
    public ApiResponse<List<DoctorSchedule>> schedules(@RequestParam Long doctorId, @RequestParam LocalDate date) {
        return ApiResponse.ok(scheduleRepository.findByDoctorIdAndWorkDate(doctorId, date));
    }

    @PostMapping("/appointments")
    public ApiResponse<Appointment> createAppointment(@RequestHeader("Authorization") String authorization, @RequestBody CreateAppointmentRequest request) {
        return ApiResponse.ok(appointmentService.createAppointment(CurrentUser.userId(authorization), request));
    }

    @GetMapping("/dashboard")
    public ApiResponse<PatientDashboardSummary> dashboard(@RequestHeader("Authorization") String authorization) {
        Patient patient = patientRepository.findByUserId(CurrentUser.userId(authorization)).orElseThrow();
        List<Appointment> appointments = appointmentRepository.findByPatientId(patient.getId());
        List<Order> orders = orderRepository.findByPatientId(patient.getId());
        List<Prescription> prescriptions = prescriptionRepository.findByPatientId(patient.getId());
        long pendingRegistrationPayments = orders.stream()
                .filter(order -> order.getOrderType() == OrderType.REGISTRATION && order.getStatus() == OrderStatus.UNPAID)
                .count();
        long pendingPrescriptionPayments = orders.stream()
                .filter(order -> order.getOrderType() == OrderType.PRESCRIPTION && order.getStatus() == OrderStatus.UNPAID)
                .count();
        long pendingPickupPrescriptions = prescriptions.stream()
                .filter(prescription -> prescription.getStatus() == PrescriptionStatus.APPROVED)
                .count();
        return ApiResponse.ok(new PatientDashboardSummary(
                appointments.size(),
                pendingRegistrationPayments,
                appointments.stream().filter(appointment -> appointment.getStatus() == AppointmentStatus.PAID).count(),
                appointments.stream().filter(appointment -> appointment.getStatus() == AppointmentStatus.COMPLETED).count(),
                pendingPrescriptionPayments,
                pendingPickupPrescriptions
        ));
    }

    @GetMapping("/appointments")
    public ApiResponse<List<PatientAppointmentView>> appointments(@RequestHeader("Authorization") String authorization) {
        Patient patient = patientRepository.findByUserId(CurrentUser.userId(authorization)).orElseThrow();
        return ApiResponse.ok(appointmentRepository.findByPatientId(patient.getId()).stream()
                .map(this::patientAppointmentView)
                .toList());
    }

    @PostMapping("/appointments/{id}/cancel")
    public ApiResponse<Void> cancel(@RequestHeader("Authorization") String authorization, @PathVariable Long id) {
        appointmentService.cancelAppointment(CurrentUser.userId(authorization), id);
        return ApiResponse.ok(null);
    }

    private PatientAppointmentView patientAppointmentView(Appointment appointment) {
        String nextAction = switch (appointment.getStatus()) {
            case PENDING_PAYMENT -> "PAY_REGISTRATION";
            case PAID -> "WAIT_FOR_DOCTOR";
            case COMPLETED -> "VIEW_RECORDS";
            case CANCELLED -> "NONE";
        };
        return new PatientAppointmentView(
                appointment.getId(),
                appointment.getAppointmentNo(),
                appointment.getStatus(),
                nextAction,
                appointment.getPatient().getId(),
                appointment.getPatient().getMedicalCardNo(),
                appointment.getDoctor().getId(),
                appointment.getDoctor().getUser().getRealName(),
                appointment.getDoctor().getDepartment() == null ? null : appointment.getDoctor().getDepartment().getName(),
                appointment.getSchedule().getWorkDate(),
                appointment.getSchedule().getTimeSlot(),
                appointment.getSymptomDesc(),
                appointment.getCreatedAt()
        );
    }

    @GetMapping("/orders")
    public ApiResponse<List<PatientOrderView>> orders(@RequestHeader("Authorization") String authorization) {
        Patient patient = patientRepository.findByUserId(CurrentUser.userId(authorization)).orElseThrow();
        return ApiResponse.ok(orderRepository.findByPatientId(patient.getId()).stream()
                .map(order -> new PatientOrderView(
                        order.getId(),
                        order.getOrderNo(),
                        order.getOrderType(),
                        order.getStatus(),
                        order.getAmount(),
                        order.getRelatedId(),
                        order.getStatus() == OrderStatus.UNPAID,
                        order.getCreatedAt()
                ))
                .toList());
    }

    @PostMapping("/orders/{id}/pay")
    public ApiResponse<Order> pay(@RequestHeader("Authorization") String authorization, @PathVariable Long id) {
        return ApiResponse.ok(orderService.payOrder(CurrentUser.userId(authorization), id));
    }

    @GetMapping("/medical-records")
    public ApiResponse<List<MedicalRecord>> records(@RequestHeader("Authorization") String authorization) {
        Patient patient = patientRepository.findByUserId(CurrentUser.userId(authorization)).orElseThrow();
        return ApiResponse.ok(medicalRecordRepository.findByPatientId(patient.getId()));
    }

    @GetMapping("/prescriptions")
    public ApiResponse<List<PatientPrescriptionView>> prescriptions(@RequestHeader("Authorization") String authorization) {
        Patient patient = patientRepository.findByUserId(CurrentUser.userId(authorization)).orElseThrow();
        return ApiResponse.ok(prescriptionRepository.findByPatientId(patient.getId()).stream()
                .map(prescription -> new PatientPrescriptionView(
                        prescription.getId(),
                        prescription.getRecord().getAppointment().getId(),
                        prescription.getRecord().getId(),
                        prescription.getDoctor().getUser().getRealName(),
                        prescription.getRecord().getDiagnosis(),
                        prescription.getRecord().getAdvice(),
                        prescription.getStatus(),
                        prescription.getTotalAmount(),
                        prescription.getCreatedAt()
                ))
                .toList());
    }
}
