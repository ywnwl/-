package com.hospital.hospitalmanagement.admin;

import com.hospital.hospitalmanagement.common.ApiResponse;
import com.hospital.hospitalmanagement.doctor.Doctor;
import com.hospital.hospitalmanagement.doctor.DoctorRepository;
import java.util.List;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin/doctors")
public class AdminDoctorController {
    private final DoctorRepository repository;
    public AdminDoctorController(DoctorRepository repository) { this.repository = repository; }
    @GetMapping public ApiResponse<List<Doctor>> list() { return ApiResponse.ok(repository.findAll()); }
    @PostMapping public ApiResponse<Doctor> create(@RequestBody Doctor value) { return ApiResponse.ok(repository.save(value)); }
    @PutMapping("/{id}") public ApiResponse<Doctor> update(@PathVariable Long id, @RequestBody Doctor value) { value.setId(id); return ApiResponse.ok(repository.save(value)); }
    @DeleteMapping("/{id}") public ApiResponse<Void> delete(@PathVariable Long id) { repository.deleteById(id); return ApiResponse.ok(null); }
}
