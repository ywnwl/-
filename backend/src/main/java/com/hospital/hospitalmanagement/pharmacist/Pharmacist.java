package com.hospital.hospitalmanagement.pharmacist;

import com.hospital.hospitalmanagement.user.User;
import jakarta.persistence.*;

@Entity
@Table(name = "pharmacists")
public class Pharmacist {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    private User user;
    private String employeeNo;
    private String title;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public User getUser() { return user; }
    public void setUser(User user) { this.user = user; }
    public String getEmployeeNo() { return employeeNo; }
    public void setEmployeeNo(String employeeNo) { this.employeeNo = employeeNo; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
}
