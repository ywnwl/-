package com.hospital.hospitalmanagement.admin;

import com.hospital.hospitalmanagement.common.ApiResponse;
import com.hospital.hospitalmanagement.order.OrderRepository;
import java.util.Map;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin/orders/statistics")
public class AdminOrderStatisticsController {
    private final OrderRepository orderRepository;
    public AdminOrderStatisticsController(OrderRepository orderRepository) { this.orderRepository = orderRepository; }
    @GetMapping
    public ApiResponse<Map<String, Long>> statistics() {
        return ApiResponse.ok(Map.of("totalOrders", orderRepository.count()));
    }
}
