package com.hospital.hospitalmanagement.bootstrap;

import com.hospital.hospitalmanagement.common.CommonStatus;
import com.hospital.hospitalmanagement.department.Department;
import com.hospital.hospitalmanagement.department.DepartmentRepository;
import com.hospital.hospitalmanagement.doctor.Doctor;
import com.hospital.hospitalmanagement.doctor.DoctorRepository;
import com.hospital.hospitalmanagement.medicine.Medicine;
import com.hospital.hospitalmanagement.medicine.MedicineRepository;
import com.hospital.hospitalmanagement.news.News;
import com.hospital.hospitalmanagement.news.NewsRepository;
import com.hospital.hospitalmanagement.news.NewsType;
import com.hospital.hospitalmanagement.patient.Patient;
import com.hospital.hospitalmanagement.patient.PatientRepository;
import com.hospital.hospitalmanagement.pharmacist.Pharmacist;
import com.hospital.hospitalmanagement.pharmacist.PharmacistRepository;
import com.hospital.hospitalmanagement.schedule.DoctorSchedule;
import com.hospital.hospitalmanagement.schedule.DoctorScheduleRepository;
import com.hospital.hospitalmanagement.schedule.ScheduleStatus;
import com.hospital.hospitalmanagement.user.Role;
import com.hospital.hospitalmanagement.user.User;
import com.hospital.hospitalmanagement.user.UserRepository;
import com.hospital.hospitalmanagement.user.UserStatus;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class DataSeeder implements CommandLineRunner {
    private final UserRepository userRepository;
    private final DepartmentRepository departmentRepository;
    private final DoctorRepository doctorRepository;
    private final PatientRepository patientRepository;
    private final PharmacistRepository pharmacistRepository;
    private final MedicineRepository medicineRepository;
    private final DoctorScheduleRepository scheduleRepository;
    private final NewsRepository newsRepository;

    public DataSeeder(UserRepository userRepository, DepartmentRepository departmentRepository,
                      DoctorRepository doctorRepository, PatientRepository patientRepository,
                      PharmacistRepository pharmacistRepository, MedicineRepository medicineRepository,
                      DoctorScheduleRepository scheduleRepository, NewsRepository newsRepository) {
        this.userRepository = userRepository;
        this.departmentRepository = departmentRepository;
        this.doctorRepository = doctorRepository;
        this.patientRepository = patientRepository;
        this.pharmacistRepository = pharmacistRepository;
        this.medicineRepository = medicineRepository;
        this.scheduleRepository = scheduleRepository;
        this.newsRepository = newsRepository;
    }

    @Override
    public void run(String... args) {
        if (userRepository.count() > 0) {
            return;
        }

        Department cardiology = departmentRepository.save(department("心内科", "门诊楼三层"));
        departmentRepository.save(department("呼吸科", "门诊楼二层"));
        departmentRepository.save(department("儿科", "门诊楼一层"));

        User admin = userRepository.save(user("admin", "admin123", "系统管理员", "13800000000", Role.ADMIN, UserStatus.ACTIVE));
        User patientUser = userRepository.save(user("patient", "patient123", "演示病人", "13800000001", Role.PATIENT, UserStatus.ACTIVE));
        User doctorUser = userRepository.save(user("doctor", "doctor123", "张医生", "13800000002", Role.DOCTOR, UserStatus.ACTIVE));
        User pharmacistUser = userRepository.save(user("pharmacist", "pharmacist123", "李药师", "13800000003", Role.PHARMACIST, UserStatus.ACTIVE));

        Patient patient = new Patient();
        patient.setUser(patientUser);
        patient.setGender("男");
        patient.setAge(30);
        patient.setMedicalCardNo("MC100001");
        patientRepository.save(patient);

        Doctor doctor = new Doctor();
        doctor.setUser(doctorUser);
        doctor.setDepartment(cardiology);
        doctor.setTitle("主任医师");
        doctor.setSpecialty("心血管疾病");
        doctor.setConsultationFee(BigDecimal.valueOf(20));
        doctor.setIntroduction("擅长心血管常见病诊疗。");
        doctor = doctorRepository.save(doctor);

        Pharmacist pharmacist = new Pharmacist();
        pharmacist.setUser(pharmacistUser);
        pharmacist.setEmployeeNo("PH1001");
        pharmacist.setTitle("主管药师");
        pharmacistRepository.save(pharmacist);

        scheduleRepository.save(schedule(doctor, LocalDate.now().plusDays(1), "上午", 30));
        scheduleRepository.save(schedule(doctor, LocalDate.now().plusDays(1), "下午", 25));
        scheduleRepository.save(schedule(doctor, LocalDate.now().plusDays(2), "上午", 30));

        medicineRepository.save(medicine("阿莫西林胶囊", "0.25g*24粒", "盒", BigDecimal.valueOf(18.50), 200));
        medicineRepository.save(medicine("布洛芬片", "0.2g*24片", "盒", BigDecimal.valueOf(12.80), 180));
        medicineRepository.save(medicine("感冒灵颗粒", "10g*9袋", "盒", BigDecimal.valueOf(16.00), 160));
        medicineRepository.save(medicine("硝酸甘油片", "0.5mg*100片", "瓶", BigDecimal.valueOf(28.00), 90));
        medicineRepository.save(medicine("氯雷他定片", "10mg*6片", "盒", BigDecimal.valueOf(22.00), 120));
        medicineRepository.save(medicine("维生素C片", "100mg*100片", "瓶", BigDecimal.valueOf(9.90), 260));

        newsRepository.save(news("智慧门诊服务流程升级", "预约、诊断、处方、发药全流程联动，提升门诊服务效率。", NewsType.NEWS));
        newsRepository.save(news("门诊预约缴费提醒", "预约成功后请在订单页面完成模拟缴费，缴费后号源正式生效。", NewsType.NOTICE));
        newsRepository.save(news("智慧医院门户上线", "医院门户支持新闻公告、在线挂号、医生工作台、药师审方和后台管理。", NewsType.BANNER));

    }

    private Department department(String name, String location) {
        Department department = new Department();
        department.setName(name);
        department.setLocation(location);
        department.setDescription(name + "提供专业门诊诊疗服务。");
        department.setStatus(CommonStatus.ACTIVE);
        return department;
    }

    private User user(String username, String password, String realName, String phone, Role role, UserStatus status) {
        User user = new User();
        user.setUsername(username);
        user.setPassword(password);
        user.setRealName(realName);
        user.setPhone(phone);
        user.setRole(role);
        user.setStatus(status);
        user.setCreatedAt(LocalDateTime.now());
        return user;
    }

    private DoctorSchedule schedule(Doctor doctor, LocalDate date, String slot, int quota) {
        DoctorSchedule schedule = new DoctorSchedule();
        schedule.setDoctor(doctor);
        schedule.setWorkDate(date);
        schedule.setTimeSlot(slot);
        schedule.setTotalQuota(quota);
        schedule.setAvailableQuota(quota);
        schedule.setStatus(ScheduleStatus.AVAILABLE);
        return schedule;
    }

    private Medicine medicine(String name, String specification, String unit, BigDecimal price, int stock) {
        Medicine medicine = new Medicine();
        medicine.setName(name);
        medicine.setSpecification(specification);
        medicine.setManufacturer("京华制药");
        medicine.setUnit(unit);
        medicine.setPrice(price);
        medicine.setStock(stock);
        medicine.setStatus(CommonStatus.ACTIVE);
        return medicine;
    }

    private News news(String title, String content, NewsType type) {
        News news = new News();
        news.setTitle(title);
        news.setContent(content);
        news.setType(type);
        news.setStatus(CommonStatus.ACTIVE);
        news.setPublishedAt(LocalDateTime.now());
        return news;
    }
}
