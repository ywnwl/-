package com.hospital.hospitalmanagement.auth;

public record RegisterPatientRequest(
        String username,
        String password,
        String realName,
        String phone,
        String gender,
        Integer age,
        String idCard,
        String address
) {
}
