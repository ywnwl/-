package com.hospital.hospitalmanagement.appointment;

import com.hospital.hospitalmanagement.common.BusinessException;
import com.hospital.hospitalmanagement.order.Order;
import com.hospital.hospitalmanagement.order.OrderRepository;
import com.hospital.hospitalmanagement.order.OrderStatus;
import com.hospital.hospitalmanagement.order.OrderType;
import com.hospital.hospitalmanagement.patient.Patient;
import com.hospital.hospitalmanagement.patient.PatientRepository;
import com.hospital.hospitalmanagement.schedule.DoctorSchedule;
import com.hospital.hospitalmanagement.schedule.DoctorScheduleRepository;
import com.hospital.hospitalmanagement.schedule.ScheduleStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AppointmentService {
    private final AppointmentRepository appointmentRepository;
    private final PatientRepository patientRepository;
    private final DoctorScheduleRepository scheduleRepository;
    private final OrderRepository orderRepository;

    public AppointmentService(AppointmentRepository appointmentRepository, PatientRepository patientRepository,
                              DoctorScheduleRepository scheduleRepository, OrderRepository orderRepository) {
        this.appointmentRepository = appointmentRepository;
        this.patientRepository = patientRepository;
        this.scheduleRepository = scheduleRepository;
        this.orderRepository = orderRepository;
    }

    @Transactional
    public Appointment createAppointment(Long patientUserId, CreateAppointmentRequest request) {
        Patient patient = patientRepository.findByUserId(patientUserId)
                .orElseThrow(() -> new BusinessException("病人信息不存在"));
        DoctorSchedule schedule = scheduleRepository.findById(request.scheduleId())
                .orElseThrow(() -> new BusinessException("排班不存在"));
        if (schedule.getStatus() != ScheduleStatus.AVAILABLE) {
            throw new BusinessException("该排班不可预约");
        }
        if (schedule.getAvailableQuota() == null || schedule.getAvailableQuota() <= 0) {
            throw new BusinessException("号源已满");
        }

        schedule.setAvailableQuota(schedule.getAvailableQuota() - 1);
        Appointment appointment = new Appointment();
        appointment.setPatient(patient);
        appointment.setDoctor(schedule.getDoctor());
        appointment.setSchedule(schedule);
        appointment.setAppointmentNo("APT" + System.currentTimeMillis() + patient.getId());
        appointment.setStatus(AppointmentStatus.PENDING_PAYMENT);
        appointment.setSymptomDesc(request.symptomDesc());
        appointment = appointmentRepository.save(appointment);

        Order order = new Order();
        order.setOrderNo("ORD" + System.currentTimeMillis() + appointment.getId());
        order.setPatient(patient);
        order.setOrderType(OrderType.REGISTRATION);
        order.setRelatedId(appointment.getId());
        order.setAmount(schedule.getDoctor().getConsultationFee());
        order.setStatus(OrderStatus.UNPAID);
        orderRepository.save(order);
        return appointment;
    }

    @Transactional
    public void cancelAppointment(Long patientUserId, Long appointmentId) {
        Patient patient = patientRepository.findByUserId(patientUserId)
                .orElseThrow(() -> new BusinessException("病人信息不存在"));
        Appointment appointment = getAppointment(appointmentId);
        if (!appointment.getPatient().getId().equals(patient.getId())) {
            throw new BusinessException("不能取消他人的预约");
        }
        if (appointment.getStatus() == AppointmentStatus.COMPLETED) {
            throw new BusinessException("已完成诊断的预约不能取消");
        }
        appointment.setStatus(AppointmentStatus.CANCELLED);

        orderRepository.findByOrderTypeAndRelatedId(OrderType.REGISTRATION, appointmentId)
                .filter(order -> order.getStatus() == OrderStatus.UNPAID)
                .ifPresent(order -> order.setStatus(OrderStatus.CANCELLED));

        DoctorSchedule schedule = appointment.getSchedule();
        schedule.setAvailableQuota(schedule.getAvailableQuota() + 1);
    }

    @Transactional(readOnly = true)
    public Appointment getAppointment(Long appointmentId) {
        return appointmentRepository.findById(appointmentId)
                .orElseThrow(() -> new BusinessException("预约不存在"));
    }
}
