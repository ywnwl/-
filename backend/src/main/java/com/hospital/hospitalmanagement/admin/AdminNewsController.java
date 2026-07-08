package com.hospital.hospitalmanagement.admin;

import com.hospital.hospitalmanagement.common.ApiResponse;
import com.hospital.hospitalmanagement.news.News;
import com.hospital.hospitalmanagement.news.NewsRepository;
import java.util.List;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin/news")
public class AdminNewsController {
    private final NewsRepository repository;
    public AdminNewsController(NewsRepository repository) { this.repository = repository; }
    @GetMapping public ApiResponse<List<News>> list() { return ApiResponse.ok(repository.findAll()); }
    @PostMapping public ApiResponse<News> create(@RequestBody News value) { return ApiResponse.ok(repository.save(value)); }
    @PutMapping("/{id}") public ApiResponse<News> update(@PathVariable Long id, @RequestBody News value) { value.setId(id); return ApiResponse.ok(repository.save(value)); }
    @DeleteMapping("/{id}") public ApiResponse<Void> delete(@PathVariable Long id) { repository.deleteById(id); return ApiResponse.ok(null); }
}
