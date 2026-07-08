package com.hospital.hospitalmanagement.admin;

import com.hospital.hospitalmanagement.common.ApiResponse;
import com.hospital.hospitalmanagement.schedule.DoctorSchedule;
import com.hospital.hospitalmanagement.schedule.DoctorScheduleRepository;
import java.util.List;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin/schedules")
public class AdminScheduleController {
    private final DoctorScheduleRepository repository;
    public AdminScheduleController(DoctorScheduleRepository repository) { this.repository = repository; }
    @GetMapping public ApiResponse<List<DoctorSchedule>> list() { return ApiResponse.ok(repository.findAll()); }
    @PostMapping public ApiResponse<DoctorSchedule> create(@RequestBody DoctorSchedule value) { return ApiResponse.ok(repository.save(value)); }
    @PutMapping("/{id}") public ApiResponse<DoctorSchedule> update(@PathVariable Long id, @RequestBody DoctorSchedule value) { value.setId(id); return ApiResponse.ok(repository.save(value)); }
    @DeleteMapping("/{id}") public ApiResponse<Void> delete(@PathVariable Long id) { repository.deleteById(id); return ApiResponse.ok(null); }
}
