package com.hospital.hospitalmanagement.pharmacist;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PharmacistRepository extends JpaRepository<Pharmacist, Long> {
    Optional<Pharmacist> findByUserId(Long userId);
}
