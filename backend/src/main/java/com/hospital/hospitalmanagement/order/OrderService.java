package com.hospital.hospitalmanagement.order;

import com.hospital.hospitalmanagement.appointment.Appointment;
import com.hospital.hospitalmanagement.appointment.AppointmentRepository;
import com.hospital.hospitalmanagement.appointment.AppointmentStatus;
import com.hospital.hospitalmanagement.common.BusinessException;
import com.hospital.hospitalmanagement.patient.Patient;
import com.hospital.hospitalmanagement.patient.PatientRepository;
import com.hospital.hospitalmanagement.prescription.Prescription;
import com.hospital.hospitalmanagement.prescription.PrescriptionRepository;
import com.hospital.hospitalmanagement.prescription.PrescriptionStatus;
import java.time.LocalDateTime;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class OrderService {
    private final OrderRepository orderRepository;
    private final PatientRepository patientRepository;
    private final AppointmentRepository appointmentRepository;
    private final PrescriptionRepository prescriptionRepository;

    public OrderService(OrderRepository orderRepository, PatientRepository patientRepository,
                        AppointmentRepository appointmentRepository, PrescriptionRepository prescriptionRepository) {
        this.orderRepository = orderRepository;
        this.patientRepository = patientRepository;
        this.appointmentRepository = appointmentRepository;
        this.prescriptionRepository = prescriptionRepository;
    }

    @Transactional
    public Order payOrder(Long patientUserId, Long orderId) {
        Patient patient = patientRepository.findByUserId(patientUserId)
                .orElseThrow(() -> new BusinessException("病人信息不存在"));
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new BusinessException("订单不存在"));
        if (!order.getPatient().getId().equals(patient.getId())) {
            throw new BusinessException("不能支付他人的订单");
        }
        if (order.getStatus() != OrderStatus.UNPAID) {
            throw new BusinessException("当前订单状态不可支付");
        }

        if (order.getOrderType() == OrderType.REGISTRATION) {
            Appointment appointment = appointmentRepository.findById(order.getRelatedId())
                    .orElseThrow(() -> new BusinessException("预约不存在"));
            if (appointment.getStatus() != AppointmentStatus.PENDING_PAYMENT) {
                throw new BusinessException("当前预约状态不可支付");
            }
            order.setStatus(OrderStatus.PAID);
            order.setPaidAt(LocalDateTime.now());
            appointment.setStatus(AppointmentStatus.PAID);
            return order;
        }

        if (order.getOrderType() == OrderType.PRESCRIPTION) {
            Prescription prescription = prescriptionRepository.findById(order.getRelatedId())
                    .orElseThrow(() -> new BusinessException("处方不存在"));
            if (prescription.getStatus() != PrescriptionStatus.PENDING_PAYMENT) {
                throw new BusinessException("当前处方状态不可支付");
            }
            order.setStatus(OrderStatus.PAID);
            order.setPaidAt(LocalDateTime.now());
            prescription.setStatus(PrescriptionStatus.PAID);
            return order;
        }

        order.setStatus(OrderStatus.PAID);
        order.setPaidAt(LocalDateTime.now());
        return order;
    }
}
