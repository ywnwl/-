package com.hospital.hospitalmanagement.auth;

import com.hospital.hospitalmanagement.user.Role;

public record LoginRequest(String username, String password, Role role) {
}
