package com.hospital.hospitalmanagement.prescription;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PrescriptionRepository extends JpaRepository<Prescription, Long> {
    List<Prescription> findByPatientId(Long patientId);
    List<Prescription> findByStatus(PrescriptionStatus status);
    Optional<Prescription> findByRecordId(Long recordId);
    boolean existsByRecordId(Long recordId);
}
