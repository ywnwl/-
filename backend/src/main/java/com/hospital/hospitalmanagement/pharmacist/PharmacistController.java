package com.hospital.hospitalmanagement.pharmacist;

import com.hospital.hospitalmanagement.common.ApiResponse;
import com.hospital.hospitalmanagement.common.CurrentUser;
import com.hospital.hospitalmanagement.medicine.Medicine;
import com.hospital.hospitalmanagement.medicine.MedicineRepository;
import com.hospital.hospitalmanagement.prescription.PharmacistPrescriptionService;
import com.hospital.hospitalmanagement.prescription.Prescription;
import com.hospital.hospitalmanagement.prescription.PrescriptionRepository;
import com.hospital.hospitalmanagement.prescription.PrescriptionStatus;
import java.util.List;
import java.util.Map;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/pharmacist")
public class PharmacistController {
    private final PrescriptionRepository prescriptionRepository;
    private final PharmacistPrescriptionService pharmacistPrescriptionService;
    private final MedicineRepository medicineRepository;

    public PharmacistController(PrescriptionRepository prescriptionRepository,
                                PharmacistPrescriptionService pharmacistPrescriptionService,
                                MedicineRepository medicineRepository) {
        this.prescriptionRepository = prescriptionRepository;
        this.pharmacistPrescriptionService = pharmacistPrescriptionService;
        this.medicineRepository = medicineRepository;
    }

    @GetMapping("/dashboard")
    public ApiResponse<Map<String, Long>> dashboard() {
        return ApiResponse.ok(Map.of("prescriptions", prescriptionRepository.count(), "medicines", medicineRepository.count()));
    }

    @GetMapping("/prescriptions")
    public ApiResponse<List<Prescription>> prescriptions(@RequestParam(required = false) PrescriptionStatus status) {
        return ApiResponse.ok(status == null ? prescriptionRepository.findAll() : prescriptionRepository.findByStatus(status));
    }

    @GetMapping("/prescriptions/{id}")
    public ApiResponse<Prescription> prescription(@PathVariable Long id) {
        return ApiResponse.ok(prescriptionRepository.findById(id).orElseThrow());
    }

    @PostMapping("/prescriptions/{id}/approve")
    public ApiResponse<Prescription> approve(@RequestHeader("Authorization") String authorization, @PathVariable Long id) {
        return ApiResponse.ok(pharmacistPrescriptionService.approve(CurrentUser.userId(authorization), id));
    }

    @PostMapping("/prescriptions/{id}/reject")
    public ApiResponse<Prescription> reject(@RequestHeader("Authorization") String authorization, @PathVariable Long id) {
        return ApiResponse.ok(pharmacistPrescriptionService.reject(CurrentUser.userId(authorization), id));
    }

    @PostMapping("/prescriptions/{id}/dispense")
    public ApiResponse<Prescription> dispense(@RequestHeader("Authorization") String authorization, @PathVariable Long id) {
        return ApiResponse.ok(pharmacistPrescriptionService.dispense(CurrentUser.userId(authorization), id));
    }

    @GetMapping("/medicines")
    public ApiResponse<List<Medicine>> medicines() {
        return ApiResponse.ok(medicineRepository.findAll());
    }
}
