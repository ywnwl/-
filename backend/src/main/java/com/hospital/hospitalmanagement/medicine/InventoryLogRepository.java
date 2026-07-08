package com.hospital.hospitalmanagement.medicine;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface InventoryLogRepository extends JpaRepository<InventoryLog, Long> {
    List<InventoryLog> findByMedicineId(Long medicineId);
}
