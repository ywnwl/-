package com.hospital.hospitalmanagement.prescription;

import com.hospital.hospitalmanagement.common.BusinessException;
import com.hospital.hospitalmanagement.appointment.Appointment;
import com.hospital.hospitalmanagement.appointment.AppointmentRepository;
import com.hospital.hospitalmanagement.doctor.Doctor;
import com.hospital.hospitalmanagement.doctor.DoctorRepository;
import com.hospital.hospitalmanagement.medicalrecord.MedicalRecord;
import com.hospital.hospitalmanagement.medicalrecord.MedicalRecordRepository;
import com.hospital.hospitalmanagement.medicine.Medicine;
import com.hospital.hospitalmanagement.medicine.MedicineRepository;
import com.hospital.hospitalmanagement.order.Order;
import com.hospital.hospitalmanagement.order.OrderRepository;
import com.hospital.hospitalmanagement.order.OrderStatus;
import com.hospital.hospitalmanagement.order.OrderType;
import java.math.BigDecimal;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class PrescriptionService {
    private final PrescriptionRepository prescriptionRepository;
    private final PrescriptionItemRepository itemRepository;
    private final MedicineRepository medicineRepository;
    private final MedicalRecordRepository medicalRecordRepository;
    private final DoctorRepository doctorRepository;
    private final AppointmentRepository appointmentRepository;
    private final OrderRepository orderRepository;

    public PrescriptionService(PrescriptionRepository prescriptionRepository, PrescriptionItemRepository itemRepository,
                               MedicineRepository medicineRepository, MedicalRecordRepository medicalRecordRepository,
                               DoctorRepository doctorRepository, AppointmentRepository appointmentRepository,
                               OrderRepository orderRepository) {
        this.prescriptionRepository = prescriptionRepository;
        this.itemRepository = itemRepository;
        this.medicineRepository = medicineRepository;
        this.medicalRecordRepository = medicalRecordRepository;
        this.doctorRepository = doctorRepository;
        this.appointmentRepository = appointmentRepository;
        this.orderRepository = orderRepository;
    }

    @Transactional
    public Prescription createPrescription(Long doctorUserId, CreatePrescriptionRequest request) {
        Doctor doctor = doctorRepository.findByUserId(doctorUserId)
                .orElseThrow(() -> new BusinessException("医生信息不存在"));
        MedicalRecord record = medicalRecordRepository.findById(request.recordId())
                .orElseThrow(() -> new BusinessException("病历不存在"));
        if (!record.getDoctor().getId().equals(doctor.getId())) {
            throw new BusinessException("不能为其他医生的病历开方");
        }
        if (prescriptionRepository.existsByRecordId(record.getId())) {
            throw new BusinessException("该病历已开具处方，不能重复开方");
        }
        Prescription prescription = new Prescription();
        prescription.setRecord(record);
        prescription.setPatient(record.getPatient());
        prescription.setDoctor(doctor);
        prescription.setStatus(PrescriptionStatus.PENDING_PAYMENT);
        prescription = prescriptionRepository.save(prescription);

        BigDecimal total = BigDecimal.ZERO;
        for (CreatePrescriptionItemRequest itemRequest : request.items()) {
            Medicine medicine = medicineRepository.findById(itemRequest.medicineId())
                    .orElseThrow(() -> new BusinessException("药品不存在"));
            BigDecimal amount = medicine.getPrice().multiply(BigDecimal.valueOf(itemRequest.quantity()));
            PrescriptionItem item = new PrescriptionItem();
            item.setPrescription(prescription);
            item.setMedicine(medicine);
            item.setQuantity(itemRequest.quantity());
            item.setUsageText(itemRequest.usageText());
            item.setDosage(itemRequest.dosage());
            item.setAmount(amount);
            itemRepository.save(item);
            total = total.add(amount);
        }
        prescription.setTotalAmount(total);

        Order order = new Order();
        order.setOrderNo("RXO" + System.currentTimeMillis() + prescription.getId());
        order.setPatient(record.getPatient());
        order.setOrderType(OrderType.PRESCRIPTION);
        order.setRelatedId(prescription.getId());
        order.setAmount(total);
        order.setStatus(OrderStatus.UNPAID);
        orderRepository.save(order);
        return prescription;
    }

    @Transactional
    public Prescription createPrescriptionForAppointment(Long doctorUserId, Long appointmentId, CreateAppointmentPrescriptionRequest request) {
        Doctor doctor = doctorRepository.findByUserId(doctorUserId)
                .orElseThrow(() -> new BusinessException("医生信息不存在"));
        Appointment appointment = appointmentRepository.findById(appointmentId)
                .orElseThrow(() -> new BusinessException("预约不存在"));
        if (!appointment.getDoctor().getId().equals(doctor.getId())) {
            throw new BusinessException("不能为其他医生的预约开方");
        }
        MedicalRecord record = medicalRecordRepository.findByAppointmentId(appointmentId)
                .orElseThrow(() -> new BusinessException("请先完成诊断，再开具处方"));
        return createPrescription(doctorUserId, new CreatePrescriptionRequest(record.getId(), request.items()));
    }
}
