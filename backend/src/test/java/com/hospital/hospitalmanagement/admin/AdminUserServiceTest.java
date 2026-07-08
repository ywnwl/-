package com.hospital.hospitalmanagement.admin;

import static org.assertj.core.api.Assertions.assertThat;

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
class AdminUserServiceTest {

    @Autowired
    private AdminUserService adminUserService;
    @Autowired
    private UserRepository userRepository;

    @Test
    void approveUserActivatesPendingDoctor() {
        User doctor = new User();
        doctor.setUsername("pending-doctor");
        doctor.setPassword("123456");
        doctor.setRealName("待审医生");
        doctor.setRole(Role.DOCTOR);
        doctor.setStatus(UserStatus.PENDING);
        doctor = userRepository.save(doctor);

        adminUserService.approveUser(doctor.getId());

        User approved = userRepository.findById(doctor.getId()).orElseThrow();
        assertThat(approved.getStatus()).isEqualTo(UserStatus.ACTIVE);
    }
}
