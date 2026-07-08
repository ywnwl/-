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
