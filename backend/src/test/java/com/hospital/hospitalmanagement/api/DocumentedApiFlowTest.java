package com.hospital.hospitalmanagement.api;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.hospital.hospitalmanagement.appointment.AppointmentRepository;
import com.hospital.hospitalmanagement.appointment.AppointmentStatus;
import com.hospital.hospitalmanagement.department.Department;
import com.hospital.hospitalmanagement.department.DepartmentRepository;
import com.hospital.hospitalmanagement.doctor.Doctor;
import com.hospital.hospitalmanagement.doctor.DoctorRepository;
import com.hospital.hospitalmanagement.medicine.InventoryLogRepository;
import com.hospital.hospitalmanagement.medicine.Medicine;
import com.hospital.hospitalmanagement.medicine.MedicineRepository;
import com.hospital.hospitalmanagement.order.OrderStatus;
import com.hospital.hospitalmanagement.order.OrderRepository;
import com.hospital.hospitalmanagement.order.OrderType;
import com.hospital.hospitalmanagement.patient.Patient;
import com.hospital.hospitalmanagement.patient.PatientRepository;
import com.hospital.hospitalmanagement.pharmacist.Pharmacist;
import com.hospital.hospitalmanagement.pharmacist.PharmacistRepository;
import com.hospital.hospitalmanagement.prescription.PrescriptionRepository;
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
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class DocumentedApiFlowTest {

    @Autowired private MockMvc mockMvc;
    private final ObjectMapper objectMapper = new ObjectMapper();
    @Autowired private UserRepository userRepository;
    @Autowired private DepartmentRepository departmentRepository;
    @Autowired private DoctorRepository doctorRepository;
    @Autowired private PatientRepository patientRepository;
    @Autowired private PharmacistRepository pharmacistRepository;
    @Autowired private DoctorScheduleRepository scheduleRepository;
    @Autowired private AppointmentRepository appointmentRepository;
    @Autowired private MedicineRepository medicineRepository;
    @Autowired private OrderRepository orderRepository;
    @Autowired private PrescriptionRepository prescriptionRepository;
    @Autowired private InventoryLogRepository inventoryLogRepository;

    @Test
    void authAndHomepageEndpointsServeDocumentedFeatures() throws Exception {
        String suffix = String.valueOf(System.nanoTime());

        mockMvc.perform(post("/api/auth/register/patient")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(Map.of(
                                "username", "api-patient-" + suffix,
                                "password", "123456",
                                "realName", "接口患者",
                                "phone", "13800000001",
                                "gender", "男",
                                "age", 30,
                                "idCard", "110101199001010011",
                                "address", "北京市东城区"
                        ))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true));

        mockMvc.perform(post("/api/auth/register/doctor")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(Map.of(
                                "username", "api-doctor-" + suffix,
                                "password", "123456",
                                "realName", "接口医生",
                                "phone", "13800000002",
                                "title", "主治医师",
                                "specialty", "心血管疾病"
                        ))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true));

        mockMvc.perform(post("/api/auth/register/pharmacist")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(Map.of(
                                "username", "api-pharmacist-" + suffix,
                                "password", "123456",
                                "realName", "接口药师",
                                "phone", "13800000003",
                                "employeeNo", "PH" + suffix,
                                "title", "主管药师"
                        ))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true));

        String loginBody = perform(post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(json(Map.of(
                        "username", "api-patient-" + suffix,
                        "password", "123456",
                        "role", "PATIENT"
                ))));
        assertThat(jsonNode(loginBody).at("/data/token").asText()).contains(":PATIENT:");

        for (String endpoint : new String[] {
                "/api/home/banners",
                "/api/home/news",
                "/api/home/notices",
                "/api/home/services",
                "/api/home/departments",
                "/api/home/doctors"
        }) {
            mockMvc.perform(get(endpoint))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.success").value(true));
        }

        mockMvc.perform(get("/api/home/services"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data[0].title").value("预约挂号"))
                .andExpect(jsonPath("$.data[0].path").value("/login?role=PATIENT"))
                .andExpect(jsonPath("$.data[0].icon").value("Calendar"));

        String newsBody = perform(get("/api/home/news"));
        assertThat(jsonNode(newsBody).at("/data/0/content").asText()).hasSizeGreaterThan(80);
    }

    @Test
    void documentedPatientDoctorPharmacistWorkflowWorksThroughHttpEndpoints() throws Exception {
        WorkflowData data = workflowData();
        String patientToken = token(data.patientUser);
        String doctorToken = token(data.doctorUser);
        String pharmacistToken = token(data.pharmacistUser);

        mockMvc.perform(get("/api/patient/profile").header("Authorization", bearer(patientToken)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true));
        mockMvc.perform(get("/api/patient/departments"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true));
        mockMvc.perform(get("/api/patient/doctors").param("departmentId", data.department.getId().toString()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true));
        mockMvc.perform(get("/api/patient/schedules")
                        .param("doctorId", data.doctor.getId().toString())
                        .param("date", data.schedule.getWorkDate().toString()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true));

        String appointmentBody = perform(post("/api/patient/appointments")
                .header("Authorization", bearer(patientToken))
                .contentType(MediaType.APPLICATION_JSON)
                .content(json(Map.of("scheduleId", data.schedule.getId(), "symptomDesc", "发热头痛"))));
        Long appointmentId = jsonNode(appointmentBody).at("/data/id").asLong();
        assertThat(scheduleRepository.findById(data.schedule.getId()).orElseThrow().getAvailableQuota()).isEqualTo(4);

        mockMvc.perform(get("/api/patient/dashboard").header("Authorization", bearer(patientToken)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.pendingRegistrationPayments").value(1))
                .andExpect(jsonPath("$.data.pendingAppointments").value(0));
        mockMvc.perform(get("/api/patient/appointments").header("Authorization", bearer(patientToken)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data[0].appointmentId").value(appointmentId))
                .andExpect(jsonPath("$.data[0].patientId").value(data.patient.getId()))
                .andExpect(jsonPath("$.data[0].medicalCardNo").value(data.patient.getMedicalCardNo()))
                .andExpect(jsonPath("$.data[0].nextAction").value("PAY_REGISTRATION"));

        Long registrationOrderId = orderRepository
                .findByOrderTypeAndRelatedId(OrderType.REGISTRATION, appointmentId)
                .orElseThrow()
                .getId();
        mockMvc.perform(get("/api/patient/orders").header("Authorization", bearer(patientToken)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data[0].orderType").value("REGISTRATION"))
                .andExpect(jsonPath("$.data[0].payable").value(true));
        mockMvc.perform(post("/api/patient/orders/{id}/pay", registrationOrderId).header("Authorization", bearer(patientToken)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.status").value("PAID"));

        mockMvc.perform(get("/api/doctor/dashboard").header("Authorization", bearer(doctorToken)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.paidAppointments").value(1))
                .andExpect(jsonPath("$.data.completedAppointments").value(0))
                .andExpect(jsonPath("$.data.prescribableAppointments").value(0));
        mockMvc.perform(get("/api/doctor/appointments").header("Authorization", bearer(doctorToken)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true));
        mockMvc.perform(get("/api/doctor/appointments/{id}", appointmentId).header("Authorization", bearer(doctorToken)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.id").value(appointmentId));

        perform(post("/api/doctor/appointments/{id}/diagnose", appointmentId)
                .header("Authorization", bearer(doctorToken))
                .contentType(MediaType.APPLICATION_JSON)
                .content(json(Map.of(
                        "chiefComplaint", "发热头痛一天",
                        "diagnosis", "上呼吸道感染",
                        "advice", "注意休息"
                ))));

        mockMvc.perform(get("/api/doctor/medical-records").header("Authorization", bearer(doctorToken)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true));
        mockMvc.perform(get("/api/doctor/medicines").header("Authorization", bearer(doctorToken)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true));
        mockMvc.perform(get("/api/doctor/appointments").header("Authorization", bearer(doctorToken)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data[0].patient.id").value(data.patient.getId()))
                .andExpect(jsonPath("$.data[0].medicalRecordId").isNumber())
                .andExpect(jsonPath("$.data[0].canPrescribe").value(true));
        mockMvc.perform(get("/api/doctor/dashboard").header("Authorization", bearer(doctorToken)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.completedAppointments").value(1))
                .andExpect(jsonPath("$.data.prescribableAppointments").value(1));

        String prescriptionBody = perform(post("/api/doctor/appointments/{id}/prescriptions", appointmentId)
                .header("Authorization", bearer(doctorToken))
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {
                          "items": [
                            {
                              "medicineId": %d,
                              "quantity": 2,
                              "usageText": "口服",
                              "dosage": "每日两次"
                            }
                          ]
                        }
                        """.formatted(data.medicine.getId())));
        Long prescriptionId = jsonNode(prescriptionBody).at("/data/id").asLong();

        mockMvc.perform(get("/api/doctor/appointments").header("Authorization", bearer(doctorToken)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data[0].prescriptionId").value(prescriptionId))
                .andExpect(jsonPath("$.data[0].canPrescribe").value(false));
        mockMvc.perform(get("/api/doctor/dashboard").header("Authorization", bearer(doctorToken)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.prescribableAppointments").value(0))
                .andExpect(jsonPath("$.data.prescribedAppointments").value(1));
        mockMvc.perform(post("/api/doctor/appointments/{id}/prescriptions", appointmentId)
                        .header("Authorization", bearer(doctorToken))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "items": [
                                    {
                                      "medicineId": %d,
                                      "quantity": 1,
                                      "usageText": "oral",
                                      "dosage": "daily"
                                    }
                                  ]
                                }
                                """.formatted(data.medicine.getId())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(false));
        mockMvc.perform(post("/api/doctor/appointments/{id}/diagnose", appointmentId)
                        .header("Authorization", bearer(doctorToken))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(Map.of(
                                "chiefComplaint", "follow-up",
                                "diagnosis", "upper respiratory infection",
                                "advice", "updated advice after prescription"
                        ))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.advice").value("updated advice after prescription"));

        Long prescriptionOrderId = orderRepository
                .findByOrderTypeAndRelatedId(OrderType.PRESCRIPTION, prescriptionId)
                .orElseThrow()
                .getId();
        mockMvc.perform(post("/api/patient/orders/{id}/pay", prescriptionOrderId).header("Authorization", bearer(patientToken)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.status").value("PAID"));

        mockMvc.perform(get("/api/patient/dashboard").header("Authorization", bearer(patientToken)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.pendingPrescriptionPayments").value(0));
        mockMvc.perform(get("/api/patient/medical-records").header("Authorization", bearer(patientToken)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true));
        mockMvc.perform(get("/api/patient/prescriptions").header("Authorization", bearer(patientToken)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data[0].prescriptionId").value(prescriptionId))
                .andExpect(jsonPath("$.data[0].appointmentId").value(appointmentId))
                .andExpect(jsonPath("$.data[0].doctorName").isString())
                .andExpect(jsonPath("$.data[0].diagnosis").isString());

        mockMvc.perform(get("/api/pharmacist/dashboard").header("Authorization", bearer(pharmacistToken)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.pendingReview").value(1))
                .andExpect(jsonPath("$.data.paid").value(1))
                .andExpect(jsonPath("$.data.dispensed").value(0))
                .andExpect(jsonPath("$.data.lowStockMedicines").value(0));
        mockMvc.perform(get("/api/pharmacist/prescriptions").param("status", "PAID").header("Authorization", bearer(pharmacistToken)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data[0].prescriptionId").value(prescriptionId))
                .andExpect(jsonPath("$.data[0].patientId").value(data.patient.getId()))
                .andExpect(jsonPath("$.data[0].patientName").value(data.patientUser.getRealName()))
                .andExpect(jsonPath("$.data[0].medicalCardNo").value(data.patient.getMedicalCardNo()))
                .andExpect(jsonPath("$.data[0].doctorName").value(data.doctorUser.getRealName()))
                .andExpect(jsonPath("$.data[0].diagnosis").isString())
                .andExpect(jsonPath("$.data[0].status").value("PAID"))
                .andExpect(jsonPath("$.data[0].totalAmount").value(24))
                .andExpect(jsonPath("$.data[0].itemCount").value(1))
                .andExpect(jsonPath("$.data[0].dispensable").value(false));
        mockMvc.perform(get("/api/pharmacist/prescriptions/{id}", prescriptionId).header("Authorization", bearer(pharmacistToken)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.id").value(prescriptionId));
        mockMvc.perform(post("/api/pharmacist/prescriptions/{id}/dispense", prescriptionId).header("Authorization", bearer(pharmacistToken)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(false));
        mockMvc.perform(post("/api/pharmacist/prescriptions/{id}/approve", prescriptionId).header("Authorization", bearer(pharmacistToken)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.status").value("APPROVED"));
        mockMvc.perform(get("/api/patient/dashboard").header("Authorization", bearer(patientToken)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.pendingPickupPrescriptions").value(1));
        mockMvc.perform(post("/api/pharmacist/prescriptions/{id}/dispense", prescriptionId).header("Authorization", bearer(pharmacistToken)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.status").value("DISPENSED"));
        mockMvc.perform(post("/api/pharmacist/prescriptions/{id}/approve", prescriptionId).header("Authorization", bearer(pharmacistToken)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(false));
        mockMvc.perform(post("/api/pharmacist/prescriptions/{id}/dispense", prescriptionId).header("Authorization", bearer(pharmacistToken)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(false));
        mockMvc.perform(get("/api/pharmacist/medicines").header("Authorization", bearer(pharmacistToken)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true));

        assertThat(medicineRepository.findById(data.medicine.getId()).orElseThrow().getStock()).isEqualTo(18);
        assertThat(inventoryLogRepository.findByMedicineId(data.medicine.getId())).hasSize(1);
    }

    @Test
    void cancelledAppointmentRegistrationOrderCannotBePaid() throws Exception {
        WorkflowData data = workflowData();
        String patientToken = token(data.patientUser);

        String appointmentBody = perform(post("/api/patient/appointments")
                .header("Authorization", bearer(patientToken))
                .contentType(MediaType.APPLICATION_JSON)
                .content(json(Map.of("scheduleId", data.schedule.getId(), "symptomDesc", "cancel then pay"))));
        Long appointmentId = jsonNode(appointmentBody).at("/data/id").asLong();
        Long registrationOrderId = orderRepository
                .findByOrderTypeAndRelatedId(OrderType.REGISTRATION, appointmentId)
                .orElseThrow()
                .getId();

        mockMvc.perform(post("/api/patient/appointments/{id}/cancel", appointmentId).header("Authorization", bearer(patientToken)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true));

        mockMvc.perform(post("/api/patient/orders/{id}/pay", registrationOrderId).header("Authorization", bearer(patientToken)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(false));

        assertThat(orderRepository.findById(registrationOrderId).orElseThrow().getStatus()).isEqualTo(OrderStatus.CANCELLED);
        assertThat(appointmentRepository.findById(appointmentId).orElseThrow().getStatus()).isEqualTo(AppointmentStatus.CANCELLED);
    }

    @Test
    void pharmacistCannotRejectApprovedOrDispensedPrescription() throws Exception {
        WorkflowData data = workflowData();
        String patientToken = token(data.patientUser);
        String doctorToken = token(data.doctorUser);
        String pharmacistToken = token(data.pharmacistUser);

        String appointmentBody = perform(post("/api/patient/appointments")
                .header("Authorization", bearer(patientToken))
                .contentType(MediaType.APPLICATION_JSON)
                .content(json(Map.of("scheduleId", data.schedule.getId(), "symptomDesc", "prescription reject guard"))));
        Long appointmentId = jsonNode(appointmentBody).at("/data/id").asLong();
        Long registrationOrderId = orderRepository
                .findByOrderTypeAndRelatedId(OrderType.REGISTRATION, appointmentId)
                .orElseThrow()
                .getId();
        perform(post("/api/patient/orders/{id}/pay", registrationOrderId).header("Authorization", bearer(patientToken)));

        perform(post("/api/doctor/appointments/{id}/diagnose", appointmentId)
                .header("Authorization", bearer(doctorToken))
                .contentType(MediaType.APPLICATION_JSON)
                .content(json(Map.of(
                        "chiefComplaint", "fever",
                        "diagnosis", "infection",
                        "advice", "rest"
                ))));

        String prescriptionBody = perform(post("/api/doctor/appointments/{id}/prescriptions", appointmentId)
                .header("Authorization", bearer(doctorToken))
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {
                          "items": [
                            {
                              "medicineId": %d,
                              "quantity": 1,
                              "usageText": "oral",
                              "dosage": "daily"
                            }
                          ]
                        }
                        """.formatted(data.medicine.getId())));
        Long prescriptionId = jsonNode(prescriptionBody).at("/data/id").asLong();
        Long prescriptionOrderId = orderRepository
                .findByOrderTypeAndRelatedId(OrderType.PRESCRIPTION, prescriptionId)
                .orElseThrow()
                .getId();
        perform(post("/api/patient/orders/{id}/pay", prescriptionOrderId).header("Authorization", bearer(patientToken)));

        perform(post("/api/pharmacist/prescriptions/{id}/approve", prescriptionId).header("Authorization", bearer(pharmacistToken)));
        mockMvc.perform(post("/api/pharmacist/prescriptions/{id}/reject", prescriptionId).header("Authorization", bearer(pharmacistToken)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(false));
        assertThat(prescriptionRepository.findById(prescriptionId).orElseThrow().getStatus()).isEqualTo(PrescriptionStatus.APPROVED);

        perform(post("/api/pharmacist/prescriptions/{id}/dispense", prescriptionId).header("Authorization", bearer(pharmacistToken)));
        mockMvc.perform(post("/api/pharmacist/prescriptions/{id}/reject", prescriptionId).header("Authorization", bearer(pharmacistToken)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(false));
        assertThat(prescriptionRepository.findById(prescriptionId).orElseThrow().getStatus()).isEqualTo(PrescriptionStatus.DISPENSED);
    }

    @Test
    void documentedAdminManagementEndpointsPersistRealRecords() throws Exception {
        String suffix = String.valueOf(System.nanoTime());

        mockMvc.perform(get("/api/admin/dashboard"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.users").isNumber())
                .andExpect(jsonPath("$.data.pendingUsers").isNumber())
                .andExpect(jsonPath("$.data.doctors").isNumber())
                .andExpect(jsonPath("$.data.patients").isNumber())
                .andExpect(jsonPath("$.data.pharmacists").isNumber())
                .andExpect(jsonPath("$.data.appointments").isNumber())
                .andExpect(jsonPath("$.data.paidAppointments").isNumber())
                .andExpect(jsonPath("$.data.completedAppointments").isNumber())
                .andExpect(jsonPath("$.data.unpaidOrders").isNumber())
                .andExpect(jsonPath("$.data.paidPrescriptions").isNumber())
                .andExpect(jsonPath("$.data.dispensedPrescriptions").isNumber())
                .andExpect(jsonPath("$.data.medicines").isNumber())
                .andExpect(jsonPath("$.data.lowStockMedicines").isNumber());
        mockMvc.perform(get("/api/admin/orders/statistics"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true));

        Long pendingDoctorUserId = createAdminResource("users", Map.of(
                "username", "admin-pending-doctor-" + suffix,
                "password", "123456",
                "realName", "待审核医生",
                "role", "DOCTOR",
                "status", "PENDING"
        ));
        mockMvc.perform(post("/api/admin/users/{id}/approve", pendingDoctorUserId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true));
        mockMvc.perform(delete("/api/admin/users/{id}", pendingDoctorUserId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true));

        Long departmentId = createAdminResource("departments", Map.of(
                "name", "后台测试科室",
                "location", "门诊楼一层",
                "status", "ACTIVE",
                "description", "后台维护科室"
        ));
        updateAdminResource("departments", departmentId, Map.of(
                "name", "后台测试科室更新",
                "location", "门诊楼二层",
                "status", "ACTIVE",
                "description", "后台维护科室"
        ));

        Long doctorUserId = userRepository.save(user("admin-doctor-user", Role.DOCTOR)).getId();
        Long doctorId = createAdminResource("doctors", Map.of(
                "user", Map.of("id", doctorUserId),
                "department", Map.of("id", departmentId),
                "title", "主治医师",
                "specialty", "心内科",
                "consultationFee", 35
        ));

        Long pharmacistUserId = userRepository.save(user("admin-pharmacist-user", Role.PHARMACIST)).getId();
        Long pharmacistId = createAdminResource("pharmacists", Map.of(
                "user", Map.of("id", pharmacistUserId),
                "employeeNo", "PHA" + suffix,
                "title", "主管药师"
        ));

        Long patientUserId = userRepository.save(user("admin-patient-user", Role.PATIENT)).getId();
        Long patientId = createAdminResource("patients", Map.of(
                "user", Map.of("id", patientUserId),
                "gender", "女",
                "age", 28,
                "medicalCardNo", "MC" + suffix,
                "address", "北京市西城区"
        ));

        Long scheduleId = createAdminResource("schedules", Map.of(
                "doctor", Map.of("id", doctorId),
                "workDate", LocalDate.now().plusDays(2).toString(),
                "timeSlot", "下午",
                "totalQuota", 10,
                "availableQuota", 10,
                "status", "AVAILABLE"
        ));

        Long medicineId = createAdminResource("medicines", Map.of(
                "name", "后台测试药品",
                "specification", "10mg*24片",
                "manufacturer", "测试药厂",
                "unit", "盒",
                "price", 18,
                "stock", 120,
                "status", "ACTIVE"
        ));
        updateAdminResource("medicines", medicineId, Map.of(
                "name", "后台测试药品更新",
                "specification", "10mg*24片",
                "manufacturer", "测试药厂",
                "unit", "盒",
                "price", 20,
                "stock", 100,
                "status", "ACTIVE"
        ));

        Long newsId = createAdminResource("news", Map.of(
                "title", "后台测试新闻",
                "content", "后台维护新闻内容",
                "type", "NEWS",
                "status", "ACTIVE"
        ));
        updateAdminResource("news", newsId, Map.of(
                "title", "后台测试新闻更新",
                "content", "后台维护新闻内容",
                "type", "NOTICE",
                "status", "ACTIVE"
        ));

        for (String resource : new String[] {
                "users", "departments", "doctors", "pharmacists", "patients", "schedules", "medicines", "news"
        }) {
            mockMvc.perform(get("/api/admin/{resource}", resource))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.success").value(true));
        }

        deleteAdminResource("news", newsId);
        deleteAdminResource("medicines", medicineId);
        deleteAdminResource("schedules", scheduleId);
        deleteAdminResource("patients", patientId);
        deleteAdminResource("pharmacists", pharmacistId);
        deleteAdminResource("doctors", doctorId);
        deleteAdminResource("departments", departmentId);
    }

    private WorkflowData workflowData() {
        Department department = new Department();
        department.setName("接口测试科室");
        department = departmentRepository.save(department);

        User patientUser = userRepository.save(user("api-flow-patient", Role.PATIENT));
        User doctorUser = userRepository.save(user("api-flow-doctor", Role.DOCTOR));
        User pharmacistUser = userRepository.save(user("api-flow-pharmacist", Role.PHARMACIST));

        Patient patient = new Patient();
        patient.setUser(patientUser);
        patient.setMedicalCardNo("MCFLOW" + System.nanoTime());
        patientRepository.save(patient);

        Doctor doctor = new Doctor();
        doctor.setUser(doctorUser);
        doctor.setDepartment(department);
        doctor.setConsultationFee(BigDecimal.valueOf(30));
        doctor = doctorRepository.save(doctor);

        Pharmacist pharmacist = new Pharmacist();
        pharmacist.setUser(pharmacistUser);
        pharmacistRepository.save(pharmacist);

        DoctorSchedule schedule = new DoctorSchedule();
        schedule.setDoctor(doctor);
        schedule.setWorkDate(LocalDate.now().plusDays(1));
        schedule.setTimeSlot("上午");
        schedule.setTotalQuota(5);
        schedule.setAvailableQuota(5);
        schedule.setStatus(ScheduleStatus.AVAILABLE);
        schedule = scheduleRepository.save(schedule);

        Medicine medicine = new Medicine();
        medicine.setName("接口测试药品");
        medicine.setPrice(BigDecimal.valueOf(12));
        medicine.setStock(20);
        medicine = medicineRepository.save(medicine);

        return new WorkflowData(department, patientUser, doctorUser, pharmacistUser, patient, doctor, schedule, medicine);
    }

    private User user(String username, Role role) {
        User user = new User();
        user.setUsername(username + "-" + System.nanoTime());
        user.setPassword("123456");
        user.setRealName(username);
        user.setRole(role);
        user.setStatus(UserStatus.ACTIVE);
        return user;
    }

    private String perform(org.springframework.test.web.servlet.RequestBuilder requestBuilder) throws Exception {
        return mockMvc.perform(requestBuilder)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andReturn()
                .getResponse()
                .getContentAsString();
    }

    private String json(Object value) throws Exception {
        return objectMapper.writeValueAsString(value);
    }

    private Long createAdminResource(String resource, Object payload) throws Exception {
        String body = perform(post("/api/admin/" + resource)
                .contentType(MediaType.APPLICATION_JSON)
                .content(json(payload)));
        return jsonNode(body).at("/data/id").asLong();
    }

    private void updateAdminResource(String resource, Long id, Object payload) throws Exception {
        perform(put("/api/admin/" + resource + "/" + id)
                .contentType(MediaType.APPLICATION_JSON)
                .content(json(payload)));
    }

    private void deleteAdminResource(String resource, Long id) throws Exception {
        mockMvc.perform(delete("/api/admin/{resource}/{id}", resource, id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true));
    }

    private JsonNode jsonNode(String body) throws Exception {
        return objectMapper.readTree(body);
    }

    private String token(User user) {
        return user.getId() + ":" + user.getRole() + ":" + user.getUsername();
    }

    private String bearer(String token) {
        return "Bearer " + token;
    }

    private record WorkflowData(
            Department department,
            User patientUser,
            User doctorUser,
            User pharmacistUser,
            Patient patient,
            Doctor doctor,
            DoctorSchedule schedule,
            Medicine medicine
    ) {
    }
}
