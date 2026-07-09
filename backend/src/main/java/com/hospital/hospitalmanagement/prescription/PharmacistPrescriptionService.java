package com.hospital.hospitalmanagement.prescription;

import com.hospital.hospitalmanagement.common.BusinessException;
import com.hospital.hospitalmanagement.medicine.InventoryLog;
import com.hospital.hospitalmanagement.medicine.InventoryLogRepository;
import com.hospital.hospitalmanagement.medicine.Medicine;
import com.hospital.hospitalmanagement.medicine.MedicineRepository;
import com.hospital.hospitalmanagement.user.User;
import com.hospital.hospitalmanagement.user.UserRepository;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class PharmacistPrescriptionService {
    private final PrescriptionRepository prescriptionRepository;
    private final PrescriptionItemRepository itemRepository;
    private final MedicineRepository medicineRepository;
    private final InventoryLogRepository inventoryLogRepository;
    private final UserRepository userRepository;

    public PharmacistPrescriptionService(PrescriptionRepository prescriptionRepository, PrescriptionItemRepository itemRepository,
                                         MedicineRepository medicineRepository, InventoryLogRepository inventoryLogRepository,
                                         UserRepository userRepository) {
        this.prescriptionRepository = prescriptionRepository;
        this.itemRepository = itemRepository;
        this.medicineRepository = medicineRepository;
        this.inventoryLogRepository = inventoryLogRepository;
        this.userRepository = userRepository;
    }

    @Transactional
    public Prescription approve(Long pharmacistUserId, Long prescriptionId) {
        User pharmacist = userRepository.findById(pharmacistUserId)
                .orElseThrow(() -> new BusinessException("药师账号不存在"));
        Prescription prescription = prescriptionRepository.findById(prescriptionId)
                .orElseThrow(() -> new BusinessException("处方不存在"));
        if (prescription.getStatus() != PrescriptionStatus.PAID) {
            throw new BusinessException("处方未支付，不能审核");
        }
        prescription.setStatus(PrescriptionStatus.APPROVED);
        prescription.setReviewedBy(pharmacist);
        prescription.setReviewedAt(LocalDateTime.now());
        return prescription;
    }

    @Transactional
    public Prescription reject(Long pharmacistUserId, Long prescriptionId) {
        User pharmacist = userRepository.findById(pharmacistUserId)
                .orElseThrow(() -> new BusinessException("药师账号不存在"));
        Prescription prescription = prescriptionRepository.findById(prescriptionId)
                .orElseThrow(() -> new BusinessException("处方不存在"));
        if (prescription.getStatus() != PrescriptionStatus.PAID) {
            throw new BusinessException("当前处方状态不可驳回");
        }
        prescription.setStatus(PrescriptionStatus.REJECTED);
        prescription.setReviewedBy(pharmacist);
        prescription.setReviewedAt(LocalDateTime.now());
        return prescription;
    }

    @Transactional
    public Prescription dispense(Long pharmacistUserId, Long prescriptionId) {
        User pharmacist = userRepository.findById(pharmacistUserId)
                .orElseThrow(() -> new BusinessException("药师账号不存在"));
        Prescription prescription = prescriptionRepository.findById(prescriptionId)
                .orElseThrow(() -> new BusinessException("处方不存在"));
        if (prescription.getStatus() != PrescriptionStatus.APPROVED) {
            throw new BusinessException("处方未审核通过，不能发药");
        }
        List<PrescriptionItem> items = itemRepository.findByPrescriptionId(prescriptionId);
        for (PrescriptionItem item : items) {
            if (item.getMedicine().getStock() < item.getQuantity()) {
                throw new BusinessException("药品库存不足：" + item.getMedicine().getName());
            }
        }
        for (PrescriptionItem item : items) {
            Medicine medicine = item.getMedicine();
            int before = medicine.getStock();
            int after = before - item.getQuantity();
            medicine.setStock(after);
            medicineRepository.save(medicine);

            InventoryLog log = new InventoryLog();
            log.setMedicine(medicine);
            log.setChangeType("DISPENSE");
            log.setQuantity(item.getQuantity());
            log.setBeforeStock(before);
            log.setAfterStock(after);
            log.setOperator(pharmacist);
            log.setRemark("处方发药：" + prescriptionId);
            inventoryLogRepository.save(log);
        }
        prescription.setStatus(PrescriptionStatus.DISPENSED);
        return prescription;
    }
}
