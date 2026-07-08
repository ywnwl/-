package com.hospital.hospitalmanagement.auth;

public record RegisterStaffRequest(
        String username,
        String password,
        String realName,
        String phone,
        Long departmentId,
        String title,
        String specialty,
        String employeeNo
) {
}
