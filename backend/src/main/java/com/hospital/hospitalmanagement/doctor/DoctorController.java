package com.hospital.hospitalmanagement.doctor;

import com.hospital.hospitalmanagement.appointment.Appointment;
import com.hospital.hospitalmanagement.appointment.AppointmentRepository;
import com.hospital.hospitalmanagement.appointment.AppointmentStatus;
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
import com.hospital.hospitalmanagement.prescription.PrescriptionRepository;
import com.hospital.hospitalmanagement.prescription.PrescriptionService;
import java.util.List;
import java.util.Optional;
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
    private final PrescriptionRepository prescriptionRepository;

    public DoctorController(DoctorRepository doctorRepository, AppointmentRepository appointmentRepository,
                            DiagnosisService diagnosisService, MedicalRecordRepository medicalRecordRepository,
                            MedicineRepository medicineRepository, PrescriptionService prescriptionService,
                            PrescriptionRepository prescriptionRepository) {
        this.doctorRepository = doctorRepository;
        this.appointmentRepository = appointmentRepository;
        this.diagnosisService = diagnosisService;
        this.medicalRecordRepository = medicalRecordRepository;
        this.medicineRepository = medicineRepository;
        this.prescriptionService = prescriptionService;
        this.prescriptionRepository = prescriptionRepository;
    }

    @GetMapping("/dashboard")
    public ApiResponse<DoctorDashboardSummary> dashboard(@RequestHeader("Authorization") String authorization) {
        Doctor doctor = doctorRepository.findByUserId(CurrentUser.userId(authorization)).orElseThrow();
        List<Appointment> appointments = appointmentRepository.findByDoctorId(doctor.getId());
        List<MedicalRecord> records = medicalRecordRepository.findByDoctorId(doctor.getId());
        long prescribedAppointments = appointments.stream()
                .filter(appointment -> medicalRecordRepository.findByAppointmentId(appointment.getId())
                        .flatMap(record -> prescriptionRepository.findByRecordId(record.getId()))
                        .isPresent())
                .count();
        long prescribableAppointments = appointments.stream()
                .filter(appointment -> appointmentView(appointment).canPrescribe())
                .count();
        return ApiResponse.ok(new DoctorDashboardSummary(
                appointments.size(),
                appointments.stream().filter(appointment -> appointment.getStatus() == AppointmentStatus.PAID).count(),
                appointments.stream().filter(appointment -> appointment.getStatus() == AppointmentStatus.COMPLETED).count(),
                records.size(),
                prescribableAppointments,
                prescribedAppointments
        ));
    }

    @GetMapping("/appointments")
    public ApiResponse<List<DoctorAppointmentView>> appointments(@RequestHeader("Authorization") String authorization) {
        Doctor doctor = doctorRepository.findByUserId(CurrentUser.userId(authorization)).orElseThrow();
        return ApiResponse.ok(appointmentRepository.findByDoctorId(doctor.getId()).stream()
                .map(this::appointmentView)
                .toList());
    }

    private DoctorAppointmentView appointmentView(Appointment appointment) {
        Optional<MedicalRecord> record = medicalRecordRepository.findByAppointmentId(appointment.getId());
        Long medicalRecordId = record.map(MedicalRecord::getId).orElse(null);
        Long prescriptionId = record
                .flatMap(medicalRecord -> prescriptionRepository.findByRecordId(medicalRecord.getId()))
                .map(Prescription::getId)
                .orElse(null);
        boolean canPrescribe = appointment.getStatus() == AppointmentStatus.COMPLETED
                && medicalRecordId != null
                && prescriptionId == null;
        return new DoctorAppointmentView(
                appointment.getId(),
                appointment.getAppointmentNo(),
                appointment.getStatus(),
                appointment.getSymptomDesc(),
                appointment.getCreatedAt(),
                appointment.getPatient(),
                appointment.getDoctor(),
                appointment.getSchedule(),
                record.orElse(null),
                medicalRecordId,
                prescriptionId,
                canPrescribe
        );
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
