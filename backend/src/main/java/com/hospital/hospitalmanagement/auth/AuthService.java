package com.hospital.hospitalmanagement.auth;

import com.hospital.hospitalmanagement.common.BusinessException;
import com.hospital.hospitalmanagement.department.Department;
import com.hospital.hospitalmanagement.department.DepartmentRepository;
import com.hospital.hospitalmanagement.doctor.Doctor;
import com.hospital.hospitalmanagement.doctor.DoctorRepository;
import com.hospital.hospitalmanagement.patient.Patient;
import com.hospital.hospitalmanagement.patient.PatientRepository;
import com.hospital.hospitalmanagement.pharmacist.Pharmacist;
import com.hospital.hospitalmanagement.pharmacist.PharmacistRepository;
import com.hospital.hospitalmanagement.user.Role;
import com.hospital.hospitalmanagement.user.User;
import com.hospital.hospitalmanagement.user.UserRepository;
import com.hospital.hospitalmanagement.user.UserStatus;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {
    private final UserRepository userRepository;
    private final PatientRepository patientRepository;
    private final DoctorRepository doctorRepository;
    private final PharmacistRepository pharmacistRepository;
    private final DepartmentRepository departmentRepository;

    public AuthService(
            UserRepository userRepository,
            PatientRepository patientRepository,
            DoctorRepository doctorRepository,
            PharmacistRepository pharmacistRepository,
            DepartmentRepository departmentRepository
    ) {
        this.userRepository = userRepository;
        this.patientRepository = patientRepository;
        this.doctorRepository = doctorRepository;
        this.pharmacistRepository = pharmacistRepository;
        this.departmentRepository = departmentRepository;
    }

    @Transactional
    public AuthResponse login(LoginRequest request) {
        User user = userRepository.findByUsername(request.username())
                .orElseThrow(() -> new BusinessException("账号或密码错误"));
        if (!user.getPassword().equals(request.password())) {
            throw new BusinessException("账号或密码错误");
        }
        if (user.getRole() != request.role()) {
            throw new BusinessException("账号角色与登录身份不匹配");
        }
        if (user.getStatus() != UserStatus.ACTIVE) {
            throw new BusinessException("账号未启用或正在审核中");
        }
        return toResponse(user);
    }

    @Transactional
    public Long registerPatient(RegisterPatientRequest request) {
        ensureUsernameAvailable(request.username());
        User user = createUser(request.username(), request.password(), request.realName(), request.phone(), Role.PATIENT, UserStatus.ACTIVE);

        Patient patient = new Patient();
        patient.setUser(user);
        patient.setGender(request.gender());
        patient.setAge(request.age());
        patient.setIdCard(request.idCard());
        patient.setAddress(request.address());
        patient.setMedicalCardNo("MC" + System.currentTimeMillis());
        patientRepository.save(patient);
        return user.getId();
    }

    @Transactional
    public Long registerDoctor(RegisterStaffRequest request) {
        ensureUsernameAvailable(request.username());
        User user = createUser(request.username(), request.password(), request.realName(), request.phone(), Role.DOCTOR, UserStatus.PENDING);

        Doctor doctor = new Doctor();
        doctor.setUser(user);
        if (request.departmentId() != null) {
            Department department = departmentRepository.findById(request.departmentId())
                    .orElseThrow(() -> new BusinessException("科室不存在"));
            doctor.setDepartment(department);
        }
        doctor.setTitle(request.title());
        doctor.setSpecialty(request.specialty());
        doctor.setConsultationFee(BigDecimal.valueOf(20));
        doctorRepository.save(doctor);
        return user.getId();
    }

    @Transactional
    public Long registerPharmacist(RegisterStaffRequest request) {
        ensureUsernameAvailable(request.username());
        User user = createUser(request.username(), request.password(), request.realName(), request.phone(), Role.PHARMACIST, UserStatus.PENDING);

        Pharmacist pharmacist = new Pharmacist();
        pharmacist.setUser(user);
        pharmacist.setEmployeeNo(request.employeeNo());
        pharmacist.setTitle(request.title());
        pharmacistRepository.save(pharmacist);
        return user.getId();
    }

    @Transactional(readOnly = true)
    public AuthResponse me(String authorization) {
        Long userId = parseUserId(authorization);
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new BusinessException("登录状态无效"));
        return toResponse(user);
    }

    private User createUser(String username, String password, String realName, String phone, Role role, UserStatus status) {
        User user = new User();
        user.setUsername(username);
        user.setPassword(password);
        user.setRealName(realName);
        user.setPhone(phone);
        user.setRole(role);
        user.setStatus(status);
        user.setCreatedAt(LocalDateTime.now());
        return userRepository.save(user);
    }

    private void ensureUsernameAvailable(String username) {
        if (userRepository.existsByUsername(username)) {
            throw new BusinessException("用户名已存在");
        }
    }

    private AuthResponse toResponse(User user) {
        return new AuthResponse(
                user.getId() + ":" + user.getRole() + ":" + user.getUsername(),
                user.getId(),
                user.getUsername(),
                user.getRealName(),
                user.getRole()
        );
    }

    private Long parseUserId(String authorization) {
        if (authorization == null || !authorization.startsWith("Bearer ")) {
            throw new BusinessException("未登录");
        }
        String token = authorization.substring("Bearer ".length());
        String[] parts = token.split(":");
        if (parts.length < 3) {
            throw new BusinessException("登录状态无效");
        }
        try {
            return Long.parseLong(parts[0]);
        } catch (NumberFormatException exception) {
            throw new BusinessException("登录状态无效");
        }
    }
}
