package com.hospital.hospitalmanagement.admin;

import com.hospital.hospitalmanagement.common.ApiResponse;
import com.hospital.hospitalmanagement.pharmacist.Pharmacist;
import com.hospital.hospitalmanagement.pharmacist.PharmacistRepository;
import java.util.List;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin/pharmacists")
public class AdminPharmacistController {
    private final PharmacistRepository repository;
    public AdminPharmacistController(PharmacistRepository repository) { this.repository = repository; }
    @GetMapping public ApiResponse<List<Pharmacist>> list() { return ApiResponse.ok(repository.findAll()); }
    @PostMapping public ApiResponse<Pharmacist> create(@RequestBody Pharmacist value) { return ApiResponse.ok(repository.save(value)); }
    @PutMapping("/{id}") public ApiResponse<Pharmacist> update(@PathVariable Long id, @RequestBody Pharmacist value) { value.setId(id); return ApiResponse.ok(repository.save(value)); }
    @DeleteMapping("/{id}") public ApiResponse<Void> delete(@PathVariable Long id) { repository.deleteById(id); return ApiResponse.ok(null); }
}
