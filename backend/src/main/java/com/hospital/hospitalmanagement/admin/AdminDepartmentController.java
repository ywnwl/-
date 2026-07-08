package com.hospital.hospitalmanagement.admin;

import com.hospital.hospitalmanagement.common.ApiResponse;
import com.hospital.hospitalmanagement.department.Department;
import com.hospital.hospitalmanagement.department.DepartmentRepository;
import java.util.List;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin/departments")
public class AdminDepartmentController {
    private final DepartmentRepository repository;
    public AdminDepartmentController(DepartmentRepository repository) { this.repository = repository; }
    @GetMapping public ApiResponse<List<Department>> list() { return ApiResponse.ok(repository.findAll()); }
    @PostMapping public ApiResponse<Department> create(@RequestBody Department value) { return ApiResponse.ok(repository.save(value)); }
    @PutMapping("/{id}") public ApiResponse<Department> update(@PathVariable Long id, @RequestBody Department value) { value.setId(id); return ApiResponse.ok(repository.save(value)); }
    @DeleteMapping("/{id}") public ApiResponse<Void> delete(@PathVariable Long id) { repository.deleteById(id); return ApiResponse.ok(null); }
}
