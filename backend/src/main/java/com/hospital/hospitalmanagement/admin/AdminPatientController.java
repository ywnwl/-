package com.hospital.hospitalmanagement.admin;

import com.hospital.hospitalmanagement.common.ApiResponse;
import com.hospital.hospitalmanagement.patient.Patient;
import com.hospital.hospitalmanagement.patient.PatientRepository;
import java.util.List;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin/patients")
public class AdminPatientController {
    private final PatientRepository repository;
    public AdminPatientController(PatientRepository repository) { this.repository = repository; }
    @GetMapping public ApiResponse<List<Patient>> list() { return ApiResponse.ok(repository.findAll()); }
    @PostMapping public ApiResponse<Patient> create(@RequestBody Patient value) { return ApiResponse.ok(repository.save(value)); }
    @PutMapping("/{id}") public ApiResponse<Patient> update(@PathVariable Long id, @RequestBody Patient value) { value.setId(id); return ApiResponse.ok(repository.save(value)); }
    @DeleteMapping("/{id}") public ApiResponse<Void> delete(@PathVariable Long id) { repository.deleteById(id); return ApiResponse.ok(null); }
}
