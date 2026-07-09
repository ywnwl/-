package com.hospital.hospitalmanagement.medicalrecord;

import com.hospital.hospitalmanagement.appointment.Appointment;
import com.hospital.hospitalmanagement.appointment.AppointmentRepository;
import com.hospital.hospitalmanagement.appointment.AppointmentStatus;
import com.hospital.hospitalmanagement.common.BusinessException;
import com.hospital.hospitalmanagement.doctor.Doctor;
import com.hospital.hospitalmanagement.doctor.DoctorRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class DiagnosisService {
    private final MedicalRecordRepository medicalRecordRepository;
    private final AppointmentRepository appointmentRepository;
    private final DoctorRepository doctorRepository;

    public DiagnosisService(MedicalRecordRepository medicalRecordRepository, AppointmentRepository appointmentRepository,
                            DoctorRepository doctorRepository) {
        this.medicalRecordRepository = medicalRecordRepository;
        this.appointmentRepository = appointmentRepository;
        this.doctorRepository = doctorRepository;
    }

    @Transactional
    public MedicalRecord diagnose(Long doctorUserId, Long appointmentId, DiagnoseRequest request) {
        Doctor doctor = doctorRepository.findByUserId(doctorUserId)
                .orElseThrow(() -> new BusinessException("医生信息不存在"));
        Appointment appointment = appointmentRepository.findById(appointmentId)
                .orElseThrow(() -> new BusinessException("预约不存在"));
        if (!appointment.getDoctor().getId().equals(doctor.getId())) {
            throw new BusinessException("不能诊断其他医生的预约");
        }
        if (appointment.getStatus() != AppointmentStatus.PAID && appointment.getStatus() != AppointmentStatus.COMPLETED) {
            throw new BusinessException("预约未支付或不可诊断");
        }
        MedicalRecord record = medicalRecordRepository.findByAppointmentId(appointmentId).orElseGet(MedicalRecord::new);
        record.setAppointment(appointment);
        record.setPatient(appointment.getPatient());
        record.setDoctor(doctor);
        record.setChiefComplaint(request.chiefComplaint());
        record.setDiagnosis(request.diagnosis());
        record.setAdvice(request.advice());
        appointment.setStatus(AppointmentStatus.COMPLETED);
        return medicalRecordRepository.save(record);
    }
}
