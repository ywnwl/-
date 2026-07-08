package com.hospital.hospitalmanagement.user;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.test.context.ActiveProfiles;

@DataJpaTest
@ActiveProfiles("test")
class UserRepositoryTest {

    @Autowired
    private UserRepository userRepository;

    @Test
    void savesAndFindsUserByUsername() {
        User user = new User();
        user.setUsername("patient01");
        user.setPassword("123456");
        user.setRealName("张三");
        user.setPhone("13800000001");
        user.setRole(Role.PATIENT);
        user.setStatus(UserStatus.ACTIVE);

        userRepository.save(user);

        assertThat(userRepository.findByUsername("patient01")).isPresent();
    }
}
