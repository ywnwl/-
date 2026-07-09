package com.hospital.hospitalmanagement.home;

import com.hospital.hospitalmanagement.common.ApiResponse;
import com.hospital.hospitalmanagement.common.BusinessException;
import com.hospital.hospitalmanagement.common.CommonStatus;
import com.hospital.hospitalmanagement.department.Department;
import com.hospital.hospitalmanagement.department.DepartmentRepository;
import com.hospital.hospitalmanagement.doctor.Doctor;
import com.hospital.hospitalmanagement.doctor.DoctorRepository;
import com.hospital.hospitalmanagement.news.News;
import com.hospital.hospitalmanagement.news.NewsRepository;
import com.hospital.hospitalmanagement.news.NewsType;
import java.util.ArrayList;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/home")
public class HomeController {
    private final NewsRepository newsRepository;
    private final DepartmentRepository departmentRepository;
    private final DoctorRepository doctorRepository;

    public HomeController(NewsRepository newsRepository, DepartmentRepository departmentRepository, DoctorRepository doctorRepository) {
        this.newsRepository = newsRepository;
        this.departmentRepository = departmentRepository;
        this.doctorRepository = doctorRepository;
    }

    @GetMapping("/banners")
    public ApiResponse<List<News>> banners() { return ApiResponse.ok(newsRepository.findByTypeAndStatusOrderByPublishedAtDesc(NewsType.BANNER, CommonStatus.ACTIVE)); }
    @GetMapping("/news")
    public ApiResponse<List<News>> news() { return ApiResponse.ok(newsRepository.findByTypeAndStatusOrderByPublishedAtDesc(NewsType.NEWS, CommonStatus.ACTIVE)); }
    @GetMapping("/notices")
    public ApiResponse<List<News>> notices() { return ApiResponse.ok(newsRepository.findByTypeAndStatusOrderByPublishedAtDesc(NewsType.NOTICE, CommonStatus.ACTIVE)); }
    @GetMapping("/services")
    public ApiResponse<List<HomeService>> services() {
        List<HomeService> services = new ArrayList<>();
        services.add(new HomeService("预约挂号", "按科室、医生和日期选择号源，登录后完成挂号缴费。", "/login?role=PATIENT", "Calendar", true));
        services.add(new HomeService("科室查询", "查看重点科室位置、服务范围和可预约医生。", "/departments", "OfficeBuilding", true));
        services.add(new HomeService("报告记录", "患者登录后查看就诊记录、诊断信息和医生建议。", "/login?role=PATIENT", "Document", false));
        services.add(new HomeService("药房服务", "药师登录后审核处方、完成发药并同步扣减库存。", "/login?role=PHARMACIST", "FirstAidKit", false));
        services.add(new HomeService("缴费订单", "查询挂号费和处方费订单，完成支付后推进后续流程。", "/login?role=PATIENT", "Tickets", false));
        return ApiResponse.ok(services);
    }
    @GetMapping("/news/{id}")
    public ApiResponse<News> newsDetail(@PathVariable Long id) {
        News news = newsRepository.findById(id).orElseThrow(() -> new BusinessException("新闻不存在"));
        if (news.getStatus() != CommonStatus.ACTIVE) {
            throw new BusinessException("新闻已下线");
        }
        return ApiResponse.ok(news);
    }
    @GetMapping("/departments")
    public ApiResponse<List<Department>> departments() { return ApiResponse.ok(departmentRepository.findAll()); }
    @GetMapping("/doctors")
    public ApiResponse<List<Doctor>> doctors() { return ApiResponse.ok(doctorRepository.findAll()); }
}
