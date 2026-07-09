package com.hospital.hospitalmanagement.pharmacist;

import com.hospital.hospitalmanagement.common.ApiResponse;
import com.hospital.hospitalmanagement.common.CurrentUser;
import com.hospital.hospitalmanagement.medicine.Medicine;
import com.hospital.hospitalmanagement.medicine.MedicineRepository;
import com.hospital.hospitalmanagement.prescription.PharmacistPrescriptionService;
import com.hospital.hospitalmanagement.prescription.Prescription;
import com.hospital.hospitalmanagement.prescription.PrescriptionItemRepository;
import com.hospital.hospitalmanagement.prescription.PrescriptionRepository;
import com.hospital.hospitalmanagement.prescription.PrescriptionStatus;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/pharmacist")
public class PharmacistController {
    private static final int LOW_STOCK_THRESHOLD = 10;

    private final PrescriptionRepository prescriptionRepository;
    private final PrescriptionItemRepository prescriptionItemRepository;
    private final PharmacistPrescriptionService pharmacistPrescriptionService;
    private final MedicineRepository medicineRepository;

    public PharmacistController(PrescriptionRepository prescriptionRepository,
                                PrescriptionItemRepository prescriptionItemRepository,
                                PharmacistPrescriptionService pharmacistPrescriptionService,
                                MedicineRepository medicineRepository) {
        this.prescriptionRepository = prescriptionRepository;
        this.prescriptionItemRepository = prescriptionItemRepository;
        this.pharmacistPrescriptionService = pharmacistPrescriptionService;
        this.medicineRepository = medicineRepository;
    }

    @GetMapping("/dashboard")
    public ApiResponse<Map<String, Long>> dashboard() {
        List<Prescription> prescriptions = prescriptionRepository.findAll();
        long paid = countByStatus(prescriptions, PrescriptionStatus.PAID);
        long approved = countByStatus(prescriptions, PrescriptionStatus.APPROVED);
        long dispensed = countByStatus(prescriptions, PrescriptionStatus.DISPENSED);
        long lowStockMedicines = medicineRepository.findAll().stream()
                .filter(medicine -> medicine.getStock() != null && medicine.getStock() <= LOW_STOCK_THRESHOLD)
                .count();

        Map<String, Long> data = new LinkedHashMap<>();
        data.put("pendingReview", paid);
        data.put("paid", paid);
        data.put("approved", approved);
        data.put("dispensed", dispensed);
        data.put("lowStockMedicines", lowStockMedicines);
        data.put("prescriptions", (long) prescriptions.size());
        data.put("medicines", medicineRepository.count());
        return ApiResponse.ok(data);
    }

    @GetMapping("/prescriptions")
    public ApiResponse<List<PharmacistPrescriptionView>> prescriptions(@RequestParam(required = false) PrescriptionStatus status) {
        List<Prescription> prescriptions = status == null
                ? prescriptionRepository.findAll()
                : prescriptionRepository.findByStatus(status);
        Map<Long, Long> itemCounts = countItemsByPrescriptionId(prescriptions);
        return ApiResponse.ok(prescriptions.stream()
                .map(prescription -> toView(prescription, itemCounts.getOrDefault(prescription.getId(), 0L)))
                .toList());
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

    private long countByStatus(List<Prescription> prescriptions, PrescriptionStatus status) {
        return prescriptions.stream().filter(prescription -> prescription.getStatus() == status).count();
    }

    private Map<Long, Long> countItemsByPrescriptionId(List<Prescription> prescriptions) {
        List<Long> prescriptionIds = prescriptions.stream()
                .map(Prescription::getId)
                .toList();
        if (prescriptionIds.isEmpty()) {
            return Map.of();
        }

        return prescriptionItemRepository.findByPrescriptionIdIn(prescriptionIds).stream()
                .collect(Collectors.groupingBy(
                        item -> item.getPrescription().getId(),
                        Collectors.counting()
                ));
    }

    private PharmacistPrescriptionView toView(Prescription prescription, long itemCount) {
        return new PharmacistPrescriptionView(
                prescription.getId(),
                prescription.getPatient().getId(),
                prescription.getPatient().getUser().getRealName(),
                prescription.getPatient().getMedicalCardNo(),
                prescription.getDoctor().getUser().getRealName(),
                prescription.getRecord().getDiagnosis(),
                prescription.getStatus(),
                prescription.getTotalAmount(),
                itemCount,
                prescription.getStatus() == PrescriptionStatus.APPROVED,
                prescription.getCreatedAt()
        );
    }
}
