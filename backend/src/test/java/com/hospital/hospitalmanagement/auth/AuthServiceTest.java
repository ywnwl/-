package com.hospital.hospitalmanagement.auth;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.hospital.hospitalmanagement.common.BusinessException;
import com.hospital.hospitalmanagement.department.Department;
import com.hospital.hospitalmanagement.department.DepartmentRepository;
import com.hospital.hospitalmanagement.doctor.DoctorRepository;
import com.hospital.hospitalmanagement.patient.PatientRepository;
import com.hospital.hospitalmanagement.user.Role;
import com.hospital.hospitalmanagement.user.User;
import com.hospital.hospitalmanagement.user.UserRepository;
import com.hospital.hospitalmanagement.user.UserStatus;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class AuthServiceTest {

    @Autowired
    private AuthService authService;
    @Autowired
    private UserRepository userRepository;
    @Autowired
    private PatientRepository patientRepository;
    @Autowired
    private DoctorRepository doctorRepository;
    @Autowired
    private DepartmentRepository departmentRepository;

    @Test
    void patientRegistrationCreatesActivePatientUser() {
        Long userId = authService.registerPatient(new RegisterPatientRequest(
                "patient02", "123456", "李四", "13800000002",
                "男", 32, "110101199001010011", "北京市东城区"
        ));

        User user = userRepository.findById(userId).orElseThrow();

        assertThat(user.getRole()).isEqualTo(Role.PATIENT);
        assertThat(user.getStatus()).isEqualTo(UserStatus.ACTIVE);
        assertThat(patientRepository.findByUserId(userId)).isPresent();
    }

    @Test
    void doctorRegistrationCreatesPendingDoctorUser() {
        Department department = new Department();
        department.setName("心内科");
        department = departmentRepository.save(department);

        Long userId = authService.registerDoctor(new RegisterStaffRequest(
                "doctor02", "123456", "王医生", "13800000003",
                department.getId(), "主任医师", "心血管疾病", null
        ));

        User user = userRepository.findById(userId).orElseThrow();

        assertThat(user.getRole()).isEqualTo(Role.DOCTOR);
        assertThat(user.getStatus()).isEqualTo(UserStatus.PENDING);
        assertThat(doctorRepository.findByUserId(userId)).isPresent();
    }

    @Test
    void loginRejectsWrongRole() {
        authService.registerPatient(new RegisterPatientRequest(
                "patient03", "123456", "赵六", "13800000004",
                "女", 29, "110101199201010022", "北京市西城区"
        ));

        LoginRequest request = new LoginRequest("patient03", "123456", Role.DOCTOR);

        assertThatThrownBy(() -> authService.login(request))
                .isInstanceOf(BusinessException.class)
                .hasMessage("账号角色与登录身份不匹配");
    }
}
