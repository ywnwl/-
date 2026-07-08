package com.hospital.hospitalmanagement.workflow;

import static org.assertj.core.api.Assertions.assertThat;

import com.hospital.hospitalmanagement.appointment.Appointment;
import com.hospital.hospitalmanagement.appointment.AppointmentService;
import com.hospital.hospitalmanagement.appointment.AppointmentStatus;
import com.hospital.hospitalmanagement.appointment.CreateAppointmentRequest;
import com.hospital.hospitalmanagement.department.Department;
import com.hospital.hospitalmanagement.department.DepartmentRepository;
import com.hospital.hospitalmanagement.doctor.Doctor;
import com.hospital.hospitalmanagement.doctor.DoctorRepository;
import com.hospital.hospitalmanagement.medicalrecord.DiagnosisService;
import com.hospital.hospitalmanagement.medicalrecord.DiagnoseRequest;
import com.hospital.hospitalmanagement.medicalrecord.MedicalRecord;
import com.hospital.hospitalmanagement.medicine.InventoryLogRepository;
import com.hospital.hospitalmanagement.medicine.Medicine;
import com.hospital.hospitalmanagement.medicine.MedicineRepository;
import com.hospital.hospitalmanagement.order.Order;
import com.hospital.hospitalmanagement.order.OrderRepository;
import com.hospital.hospitalmanagement.order.OrderService;
import com.hospital.hospitalmanagement.order.OrderStatus;
import com.hospital.hospitalmanagement.order.OrderType;
import com.hospital.hospitalmanagement.patient.Patient;
import com.hospital.hospitalmanagement.patient.PatientRepository;
import com.hospital.hospitalmanagement.pharmacist.Pharmacist;
import com.hospital.hospitalmanagement.pharmacist.PharmacistRepository;
import com.hospital.hospitalmanagement.prescription.CreatePrescriptionItemRequest;
import com.hospital.hospitalmanagement.prescription.CreatePrescriptionRequest;
import com.hospital.hospitalmanagement.prescription.PharmacistPrescriptionService;
import com.hospital.hospitalmanagement.prescription.Prescription;
import com.hospital.hospitalmanagement.prescription.PrescriptionItemRepository;
import com.hospital.hospitalmanagement.prescription.PrescriptionService;
import com.hospital.hospitalmanagement.prescription.PrescriptionStatus;
import com.hospital.hospitalmanagement.schedule.DoctorSchedule;
import com.hospital.hospitalmanagement.schedule.DoctorScheduleRepository;
import com.hospital.hospitalmanagement.schedule.ScheduleStatus;
import com.hospital.hospitalmanagement.user.Role;
import com.hospital.hospitalmanagement.user.User;
import com.hospital.hospitalmanagement.user.UserRepository;
import com.hospital.hospitalmanagement.user.UserStatus;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class HospitalWorkflowServiceTest {

    @Autowired private AppointmentService appointmentService;
    @Autowired private OrderService orderService;
    @Autowired private DiagnosisService diagnosisService;
    @Autowired private PrescriptionService prescriptionService;
    @Autowired private PharmacistPrescriptionService pharmacistPrescriptionService;
    @Autowired private UserRepository userRepository;
    @Autowired private DepartmentRepository departmentRepository;
    @Autowired private DoctorRepository doctorRepository;
    @Autowired private PatientRepository patientRepository;
    @Autowired private PharmacistRepository pharmacistRepository;
    @Autowired private DoctorScheduleRepository scheduleRepository;
    @Autowired private MedicineRepository medicineRepository;
    @Autowired private OrderRepository orderRepository;
    @Autowired private PrescriptionItemRepository prescriptionItemRepository;
    @Autowired private InventoryLogRepository inventoryLogRepository;

    @Test
    void completesAppointmentPrescriptionAndDispensingWorkflow() {
        Department department = departmentRepository.save(department("心内科"));
        User patientUser = userRepository.save(user("flow-patient", Role.PATIENT));
        User doctorUser = userRepository.save(user("flow-doctor", Role.DOCTOR));
        User pharmacistUser = userRepository.save(user("flow-pharmacist", Role.PHARMACIST));

        Patient patient = new Patient();
        patient.setUser(patientUser);
        patient = patientRepository.save(patient);

        Doctor doctor = new Doctor();
        doctor.setUser(doctorUser);
        doctor.setDepartment(department);
        doctor.setConsultationFee(BigDecimal.valueOf(30));
        doctor = doctorRepository.save(doctor);

        Pharmacist pharmacist = new Pharmacist();
        pharmacist.setUser(pharmacistUser);
        pharmacist = pharmacistRepository.save(pharmacist);

        DoctorSchedule schedule = new DoctorSchedule();
        schedule.setDoctor(doctor);
        schedule.setWorkDate(LocalDate.now().plusDays(1));
        schedule.setTimeSlot("上午");
        schedule.setTotalQuota(5);
        schedule.setAvailableQuota(5);
        schedule.setStatus(ScheduleStatus.AVAILABLE);
        schedule = scheduleRepository.save(schedule);

        Medicine medicine = new Medicine();
        medicine.setName("布洛芬片");
        medicine.setPrice(BigDecimal.valueOf(10));
        medicine.setStock(20);
        medicine = medicineRepository.save(medicine);

        Appointment appointment = appointmentService.createAppointment(
                patientUser.getId(),
                new CreateAppointmentRequest(schedule.getId(), "头痛发热")
        );

        assertThat(scheduleRepository.findById(schedule.getId()).orElseThrow().getAvailableQuota()).isEqualTo(4);

        Order registrationOrder = orderRepository.findByOrderTypeAndRelatedId(OrderType.REGISTRATION, appointment.getId()).orElseThrow();
        assertThat(registrationOrder.getStatus()).isEqualTo(OrderStatus.UNPAID);

        orderService.payOrder(patientUser.getId(), registrationOrder.getId());
        assertThat(appointmentService.getAppointment(appointment.getId()).getStatus()).isEqualTo(AppointmentStatus.PAID);

        MedicalRecord record = diagnosisService.diagnose(
                doctorUser.getId(),
                appointment.getId(),
                new DiagnoseRequest("头痛发热一天", "上呼吸道感染", "注意休息")
        );
        assertThat(appointmentService.getAppointment(appointment.getId()).getStatus()).isEqualTo(AppointmentStatus.COMPLETED);

        Prescription prescription = prescriptionService.createPrescription(
                doctorUser.getId(),
                new CreatePrescriptionRequest(record.getId(), List.of(
                        new CreatePrescriptionItemRequest(medicine.getId(), 2, "口服", "每日两次")
                ))
        );
        assertThat(prescription.getStatus()).isEqualTo(PrescriptionStatus.PENDING_PAYMENT);
        assertThat(prescriptionItemRepository.findByPrescriptionId(prescription.getId())).hasSize(1);

        Order prescriptionOrder = orderRepository.findByOrderTypeAndRelatedId(OrderType.PRESCRIPTION, prescription.getId()).orElseThrow();
        orderService.payOrder(patientUser.getId(), prescriptionOrder.getId());

        pharmacistPrescriptionService.approve(pharmacistUser.getId(), prescription.getId());
        Prescription dispensed = pharmacistPrescriptionService.dispense(pharmacistUser.getId(), prescription.getId());

        assertThat(dispensed.getStatus()).isEqualTo(PrescriptionStatus.DISPENSED);
        assertThat(medicineRepository.findById(medicine.getId()).orElseThrow().getStock()).isEqualTo(18);
        assertThat(inventoryLogRepository.findByMedicineId(medicine.getId())).hasSize(1);
        assertThat(pharmacist.getId()).isNotNull();
        assertThat(patient.getId()).isNotNull();
    }

    private Department department(String name) {
        Department department = new Department();
        department.setName(name);
        return department;
    }

    private User user(String username, Role role) {
        User user = new User();
        user.setUsername(username);
        user.setPassword("123456");
        user.setRealName(username);
        user.setRole(role);
        user.setStatus(UserStatus.ACTIVE);
        return user;
    }
}
