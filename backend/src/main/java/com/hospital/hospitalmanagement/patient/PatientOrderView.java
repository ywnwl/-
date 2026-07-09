package com.hospital.hospitalmanagement.patient;

import com.hospital.hospitalmanagement.order.OrderStatus;
import com.hospital.hospitalmanagement.order.OrderType;
import java.math.BigDecimal;
import java.time.LocalDateTime;

public record PatientOrderView(
        Long orderId,
        String orderNo,
        OrderType orderType,
        OrderStatus status,
        BigDecimal amount,
        Long relatedId,
        boolean payable,
        LocalDateTime createdAt
) {
}
