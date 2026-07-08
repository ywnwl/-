package com.hospital.hospitalmanagement.order;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface OrderRepository extends JpaRepository<Order, Long> {
    List<Order> findByPatientId(Long patientId);
    Optional<Order> findByOrderTypeAndRelatedId(OrderType orderType, Long relatedId);
}
