package com.hospital.hospitalmanagement.doctor;

import com.hospital.hospitalmanagement.appointment.Appointment;
import com.hospital.hospitalmanagement.appointment.AppointmentRepository;
import com.hospital.hospitalmanagement.common.ApiResponse;
import com.hospital.hospitalmanagement.common.CurrentUser;
import com.hospital.hospitalmanagement.medicalrecord.DiagnoseRequest;
import com.hospital.hospitalmanagement.medicalrecord.DiagnosisService;
import com.hospital.hospitalmanagement.medicalrecord.MedicalRecord;
import com.hospital.hospitalmanagement.medicalrecord.MedicalRecordRepository;
import com.hospital.hospitalmanagement.medicine.Medicine;
import com.hospital.hospitalmanagement.medicine.MedicineRepository;
import com.hospital.hospitalmanagement.prescription.CreateAppointmentPrescriptionRequest;
import com.hospital.hospitalmanagement.prescription.CreatePrescriptionRequest;
import com.hospital.hospitalmanagement.prescription.Prescription;
import com.hospital.hospitalmanagement.prescription.PrescriptionService;
import java.util.List;
import java.util.Map;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/doctor")
public class DoctorController {
    private final DoctorRepository doctorRepository;
    private final AppointmentRepository appointmentRepository;
    private final DiagnosisService diagnosisService;
    private final MedicalRecordRepository medicalRecordRepository;
    private final MedicineRepository medicineRepository;
    private final PrescriptionService prescriptionService;

    public DoctorController(DoctorRepository doctorRepository, AppointmentRepository appointmentRepository,
                            DiagnosisService diagnosisService, MedicalRecordRepository medicalRecordRepository,
                            MedicineRepository medicineRepository, PrescriptionService prescriptionService) {
        this.doctorRepository = doctorRepository;
        this.appointmentRepository = appointmentRepository;
        this.diagnosisService = diagnosisService;
        this.medicalRecordRepository = medicalRecordRepository;
        this.medicineRepository = medicineRepository;
        this.prescriptionService = prescriptionService;
    }

    @GetMapping("/dashboard")
    public ApiResponse<Map<String, Long>> dashboard(@RequestHeader("Authorization") String authorization) {
        Doctor doctor = doctorRepository.findByUserId(CurrentUser.userId(authorization)).orElseThrow();
        return ApiResponse.ok(Map.of("appointments", (long) appointmentRepository.findByDoctorId(doctor.getId()).size()));
    }

    @GetMapping("/appointments")
    public ApiResponse<List<Appointment>> appointments(@RequestHeader("Authorization") String authorization) {
        Doctor doctor = doctorRepository.findByUserId(CurrentUser.userId(authorization)).orElseThrow();
        return ApiResponse.ok(appointmentRepository.findByDoctorId(doctor.getId()));
    }

    @GetMapping("/appointments/{id}")
    public ApiResponse<Appointment> appointment(@PathVariable Long id) {
        return ApiResponse.ok(appointmentRepository.findById(id).orElseThrow());
    }

    @PostMapping("/appointments/{id}/diagnose")
    public ApiResponse<MedicalRecord> diagnose(@RequestHeader("Authorization") String authorization, @PathVariable Long id, @RequestBody DiagnoseRequest request) {
        return ApiResponse.ok(diagnosisService.diagnose(CurrentUser.userId(authorization), id, request));
    }

    @PostMapping("/prescriptions")
    public ApiResponse<Prescription> prescribe(@RequestHeader("Authorization") String authorization, @RequestBody CreatePrescriptionRequest request) {
        return ApiResponse.ok(prescriptionService.createPrescription(CurrentUser.userId(authorization), request));
    }

    @PostMapping("/appointments/{id}/prescriptions")
    public ApiResponse<Prescription> prescribeForAppointment(@RequestHeader("Authorization") String authorization,
                                                             @PathVariable Long id,
                                                             @RequestBody CreateAppointmentPrescriptionRequest request) {
        return ApiResponse.ok(prescriptionService.createPrescriptionForAppointment(CurrentUser.userId(authorization), id, request));
    }

    @GetMapping("/medical-records")
    public ApiResponse<List<MedicalRecord>> records(@RequestHeader("Authorization") String authorization) {
        Doctor doctor = doctorRepository.findByUserId(CurrentUser.userId(authorization)).orElseThrow();
        return ApiResponse.ok(medicalRecordRepository.findByDoctorId(doctor.getId()));
    }

    @GetMapping("/medicines")
    public ApiResponse<List<Medicine>> medicines() {
        return ApiResponse.ok(medicineRepository.findAll());
    }
}
