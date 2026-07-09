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
            ensurePortalContent();
            return;
        }

        Department cardiology = departmentRepository.save(department("心内科", "门诊楼三层"));
        Department respiratory = departmentRepository.save(department("呼吸科", "门诊楼二层"));
        Department pediatrics = departmentRepository.save(department("儿科", "门诊楼一层"));
        Department gastroenterology = departmentRepository.save(department("消化内科", "门诊楼三层A区"));
        Department neurology = departmentRepository.save(department("神经内科", "门诊楼四层B区"));
        Department orthopedics = departmentRepository.save(department("骨科", "门诊楼二层C区"));
        departmentRepository.save(department("皮肤科", "门诊楼一层D区"));
        departmentRepository.save(department("妇产科", "门诊楼五层A区"));
        departmentRepository.save(department("中医科", "门诊楼四层C区"));

        User admin = userRepository.save(user("admin", "admin123", "系统管理员", "13800000000", Role.ADMIN, UserStatus.ACTIVE));
        User patientUser = userRepository.save(user("patient", "patient123", "初始病人", "13800000001", Role.PATIENT, UserStatus.ACTIVE));
        User doctorUser = userRepository.save(user("doctor", "doctor123", "张医生", "13800000002", Role.DOCTOR, UserStatus.ACTIVE));
        User pharmacistUser = userRepository.save(user("pharmacist", "pharmacist123", "李药师", "13800000003", Role.PHARMACIST, UserStatus.ACTIVE));
        User doctorWangUser = userRepository.save(user("doctor_wang", "doctor123", "王医生", "13800001001", Role.DOCTOR, UserStatus.ACTIVE));
        User doctorChenUser = userRepository.save(user("doctor_chen", "doctor123", "陈医生", "13800001002", Role.DOCTOR, UserStatus.ACTIVE));
        User doctorZhaoUser = userRepository.save(user("doctor_zhao", "doctor123", "赵医生", "13800001003", Role.DOCTOR, UserStatus.ACTIVE));
        User doctorLiuUser = userRepository.save(user("doctor_liu", "doctor123", "刘医生", "13800001004", Role.DOCTOR, UserStatus.ACTIVE));
        User doctorSunUser = userRepository.save(user("doctor_sun", "doctor123", "孙医生", "13800001005", Role.DOCTOR, UserStatus.ACTIVE));
        User pharmacistWuUser = userRepository.save(user("pharmacist_wu", "pharmacist123", "吴药师", "13800002001", Role.PHARMACIST, UserStatus.ACTIVE));
        User pharmacistSunUser = userRepository.save(user("pharmacist_sun", "pharmacist123", "孙药师", "13800002002", Role.PHARMACIST, UserStatus.ACTIVE));
        User patientLiuUser = userRepository.save(user("patient_liu", "patient123", "刘女士", "13800003001", Role.PATIENT, UserStatus.ACTIVE));
        User patientWangUser = userRepository.save(user("patient_wang", "patient123", "王先生", "13800003002", Role.PATIENT, UserStatus.ACTIVE));
        User patientChenUser = userRepository.save(user("patient_chen", "patient123", "陈同学", "13800003003", Role.PATIENT, UserStatus.ACTIVE));

        Patient patient = new Patient();
        patient.setUser(patientUser);
        patient.setGender("男");
        patient.setAge(30);
        patient.setMedicalCardNo("MC100001");
        patientRepository.save(patient);
        patientRepository.save(patient(patientLiuUser, "女", 34, "110101199201010021", "北京市朝阳区", "MC100101"));
        patientRepository.save(patient(patientWangUser, "男", 45, "110101198102020033", "北京市海淀区", "MC100102"));
        patientRepository.save(patient(patientChenUser, "男", 12, "110101201402020044", "北京市西城区", "MC100103"));

        Doctor doctor = new Doctor();
        doctor.setUser(doctorUser);
        doctor.setDepartment(cardiology);
        doctor.setTitle("主任医师");
        doctor.setSpecialty("心血管疾病");
        doctor.setConsultationFee(BigDecimal.valueOf(20));
        doctor.setIntroduction("擅长心血管常见病诊疗。");
        doctor = doctorRepository.save(doctor);
        Doctor doctorWang = doctorRepository.save(doctor(doctorWangUser, respiratory, "副主任医师", "呼吸系统感染、慢阻肺、哮喘", 25, "长期从事呼吸系统疾病门诊诊疗。"));
        Doctor doctorChen = doctorRepository.save(doctor(doctorChenUser, pediatrics, "主治医师", "儿童发热、咳嗽、消化不良", 18, "擅长儿童常见病和儿童保健咨询。"));
        Doctor doctorZhao = doctorRepository.save(doctor(doctorZhaoUser, gastroenterology, "主任医师", "胃炎、胃溃疡、肝胆疾病", 28, "擅长消化内镜评估及消化系统慢病管理。"));
        Doctor doctorLiu = doctorRepository.save(doctor(doctorLiuUser, neurology, "副主任医师", "脑血管病、头痛、眩晕", 30, "专注神经系统常见疾病诊断与随访。"));
        Doctor doctorSun = doctorRepository.save(doctor(doctorSunUser, orthopedics, "主治医师", "关节疼痛、腰椎疾病、运动损伤", 22, "擅长骨科门诊常见病处理及康复建议。"));

        Pharmacist pharmacist = new Pharmacist();
        pharmacist.setUser(pharmacistUser);
        pharmacist.setEmployeeNo("PH1001");
        pharmacist.setTitle("主管药师");
        pharmacistRepository.save(pharmacist);
        pharmacistRepository.save(pharmacist(pharmacistWuUser, "PH1002", "主管药师"));
        pharmacistRepository.save(pharmacist(pharmacistSunUser, "PH1003", "药师"));

        scheduleRepository.save(schedule(doctor, LocalDate.now().plusDays(1), "上午", 30));
        scheduleRepository.save(schedule(doctor, LocalDate.now().plusDays(1), "下午", 25));
        scheduleRepository.save(schedule(doctor, LocalDate.now().plusDays(2), "上午", 30));
        for (Doctor item : new Doctor[] { doctorWang, doctorChen, doctorZhao, doctorLiu, doctorSun }) {
            scheduleRepository.save(schedule(item, LocalDate.now().plusDays(1), "上午", 28));
            scheduleRepository.save(schedule(item, LocalDate.now().plusDays(1), "下午", 24));
            scheduleRepository.save(schedule(item, LocalDate.now().plusDays(2), "上午", 30));
            scheduleRepository.save(schedule(item, LocalDate.now().plusDays(2), "下午", 25));
            scheduleRepository.save(schedule(item, LocalDate.now().plusDays(3), "上午", 26));
        }

        medicineRepository.save(medicine("阿莫西林胶囊", "0.25g*24粒", "盒", BigDecimal.valueOf(18.50), 200));
        medicineRepository.save(medicine("布洛芬片", "0.2g*24片", "盒", BigDecimal.valueOf(12.80), 180));
        medicineRepository.save(medicine("感冒灵颗粒", "10g*9袋", "盒", BigDecimal.valueOf(16.00), 160));
        medicineRepository.save(medicine("硝酸甘油片", "0.5mg*100片", "瓶", BigDecimal.valueOf(28.00), 90));
        medicineRepository.save(medicine("氯雷他定片", "10mg*6片", "盒", BigDecimal.valueOf(22.00), 120));
        medicineRepository.save(medicine("维生素C片", "100mg*100片", "瓶", BigDecimal.valueOf(9.90), 260));
        medicineRepository.save(medicine("奥美拉唑肠溶胶囊", "20mg*14粒", "盒", BigDecimal.valueOf(19.80), 150));
        medicineRepository.save(medicine("蒙脱石散", "3g*10袋", "盒", BigDecimal.valueOf(15.20), 130));
        medicineRepository.save(medicine("阿司匹林肠溶片", "100mg*30片", "盒", BigDecimal.valueOf(21.60), 170));
        medicineRepository.save(medicine("缬沙坦胶囊", "80mg*28粒", "盒", BigDecimal.valueOf(36.50), 110));
        medicineRepository.save(medicine("炉甘石洗剂", "100ml", "瓶", BigDecimal.valueOf(13.50), 95));
        medicineRepository.save(medicine("云南白药气雾剂", "85g+30g", "盒", BigDecimal.valueOf(45.00), 80));

        ensurePortalContent();

    }

    private void ensurePortalContent() {
        upsertNews(
                "智慧门诊服务流程升级",
                """
                医院门诊服务已完成线上流程升级，患者可在门户选择科室、医生和排班提交预约，并在订单页面完成挂号缴费。
                医生端会同步接收已缴费预约，接诊后可填写主诉、诊断和医嘱，并按病历开具处方。
                药师端审核已支付处方后完成发药，系统同步扣减库存并保留发药记录，方便后续追溯。
                """,
                NewsType.NEWS,
                LocalDateTime.now().minusDays(1)
        );
        upsertNews(
                "门诊预约缴费提醒",
                """
                患者预约成功后，请及时进入“缴费订单”完成挂号费支付；未完成支付的预约不会进入医生接诊列表。
                若需要取消预约，请在就诊前通过“我的预约”页面操作，系统会释放对应号源。
                就诊当天请携带有效证件或就诊卡号，按照预约时段提前到院报到。
                """,
                NewsType.NOTICE,
                LocalDateTime.now().minusHours(8)
        );
        upsertNews(
                "智慧医院门户上线",
                """
                智慧医院门户现已上线，提供首页轮播、新闻公告、科室导航、专家介绍、在线挂号和多角色工作台入口。
                患者可完成注册、登录、预约、缴费和查看病历处方；医生可管理接诊、诊断和开方；药师可审核处方并发药。
                管理员可维护用户审批、科室、医生、药师、排班、药品、新闻公告和订单统计，保证业务数据统一流转。
                """,
                NewsType.BANNER,
                LocalDateTime.now().minusHours(3)
        );
        upsertNews(
                "多科室门诊号源开放",
                """
                心内科、呼吸科、儿科、消化内科、神经内科、骨科等科室已开放未来三日预约号源。
                号源会随医生排班实时展示，患者可按科室筛选医生，并结合日期、时段和剩余名额选择合适预约。
                若某时段显示余号不足，请选择其他医生或其他日期，避免集中到院等待。
                """,
                NewsType.NEWS,
                LocalDateTime.now().minusDays(2)
        );
        upsertNews(
                "药房发药窗口服务时间",
                """
                门诊药房服务时间为每日 08:00-17:30，急诊用药请按院内急诊药房指引办理。
                患者需先完成处方订单缴费，药师审核通过并发药后，系统会更新处方状态和药品库存。
                取药时请核对姓名、药品名称、规格、数量和用法用量，如有疑问可现场咨询药师。
                """,
                NewsType.NOTICE,
                LocalDateTime.now().minusDays(1).minusHours(2)
        );
        upsertNews(
                "专科门诊服务升级",
                """
                专科门诊服务已接入统一预约与工作台流程，支持患者在线预约、医生诊断开方、药师审方发药和后台统计。
                各科室排班、医生信息、药品库存与新闻公告均由后台统一维护，前台页面会自动读取最新数据。
                后续将继续完善复诊提醒、慢病随访和线上咨询等服务能力。
                """,
                NewsType.BANNER,
                LocalDateTime.now().minusHours(5)
        );
    }

    private void upsertNews(String title, String content, NewsType type, LocalDateTime publishedAt) {
        News news = newsRepository.findByTitle(title).orElseGet(News::new);
        boolean isNew = news.getId() == null;
        boolean shouldFillContent = news.getContent() == null || news.getContent().length() < 80;
        news.setTitle(title);
        if (shouldFillContent) {
            news.setContent(content.strip());
        }
        if (isNew || news.getType() == null) {
            news.setType(type);
        }
        if (isNew || news.getStatus() == null) {
            news.setStatus(CommonStatus.ACTIVE);
        }
        news.setPublishedAt(news.getPublishedAt() == null ? publishedAt : news.getPublishedAt());
        newsRepository.save(news);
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

    private Patient patient(User user, String gender, int age, String idCard, String address, String medicalCardNo) {
        Patient patient = new Patient();
        patient.setUser(user);
        patient.setGender(gender);
        patient.setAge(age);
        patient.setIdCard(idCard);
        patient.setAddress(address);
        patient.setMedicalCardNo(medicalCardNo);
        return patient;
    }

    private Doctor doctor(User user, Department department, String title, String specialty, int fee, String introduction) {
        Doctor doctor = new Doctor();
        doctor.setUser(user);
        doctor.setDepartment(department);
        doctor.setTitle(title);
        doctor.setSpecialty(specialty);
        doctor.setConsultationFee(BigDecimal.valueOf(fee));
        doctor.setIntroduction(introduction);
        return doctor;
    }

    private Pharmacist pharmacist(User user, String employeeNo, String title) {
        Pharmacist pharmacist = new Pharmacist();
        pharmacist.setUser(user);
        pharmacist.setEmployeeNo(employeeNo);
        pharmacist.setTitle(title);
        return pharmacist;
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
