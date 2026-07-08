package com.hospital.hospitalmanagement.auth;

import com.hospital.hospitalmanagement.user.Role;

public record AuthResponse(
        String token,
        Long userId,
        String username,
        String realName,
        Role role
) {
}
