package com.hospital.hospitalmanagement.admin;

import com.hospital.hospitalmanagement.common.ApiResponse;
import com.hospital.hospitalmanagement.medicine.Medicine;
import com.hospital.hospitalmanagement.medicine.MedicineRepository;
import java.util.List;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin/medicines")
public class AdminMedicineController {
    private final MedicineRepository repository;
    public AdminMedicineController(MedicineRepository repository) { this.repository = repository; }
    @GetMapping public ApiResponse<List<Medicine>> list() { return ApiResponse.ok(repository.findAll()); }
    @PostMapping public ApiResponse<Medicine> create(@RequestBody Medicine value) { return ApiResponse.ok(repository.save(value)); }
    @PutMapping("/{id}") public ApiResponse<Medicine> update(@PathVariable Long id, @RequestBody Medicine value) { value.setId(id); return ApiResponse.ok(repository.save(value)); }
    @DeleteMapping("/{id}") public ApiResponse<Void> delete(@PathVariable Long id) { repository.deleteById(id); return ApiResponse.ok(null); }
}
