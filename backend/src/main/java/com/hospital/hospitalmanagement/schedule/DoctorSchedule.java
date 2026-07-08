package com.hospital.hospitalmanagement.schedule;

import com.hospital.hospitalmanagement.doctor.Doctor;
import jakarta.persistence.*;
import java.time.LocalDate;

@Entity
@Table(name = "doctor_schedules")
public class DoctorSchedule {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    private Doctor doctor;
    private LocalDate workDate;
    private String timeSlot;
    private Integer totalQuota;
    private Integer availableQuota;
    @Enumerated(EnumType.STRING)
    private ScheduleStatus status = ScheduleStatus.AVAILABLE;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Doctor getDoctor() { return doctor; }
    public void setDoctor(Doctor doctor) { this.doctor = doctor; }
    public LocalDate getWorkDate() { return workDate; }
    public void setWorkDate(LocalDate workDate) { this.workDate = workDate; }
    public String getTimeSlot() { return timeSlot; }
    public void setTimeSlot(String timeSlot) { this.timeSlot = timeSlot; }
    public Integer getTotalQuota() { return totalQuota; }
    public void setTotalQuota(Integer totalQuota) { this.totalQuota = totalQuota; }
    public Integer getAvailableQuota() { return availableQuota; }
    public void setAvailableQuota(Integer availableQuota) { this.availableQuota = availableQuota; }
    public ScheduleStatus getStatus() { return status; }
    public void setStatus(ScheduleStatus status) { this.status = status; }
}
