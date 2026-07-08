package com.hospital.hospitalmanagement.auth;

import com.hospital.hospitalmanagement.common.ApiResponse;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/login")
    public ApiResponse<AuthResponse> login(@RequestBody LoginRequest request) {
        return ApiResponse.ok(authService.login(request));
    }

    @PostMapping("/register/patient")
    public ApiResponse<Long> registerPatient(@RequestBody RegisterPatientRequest request) {
        return ApiResponse.ok(authService.registerPatient(request));
    }

    @PostMapping("/register/doctor")
    public ApiResponse<Long> registerDoctor(@RequestBody RegisterStaffRequest request) {
        return ApiResponse.ok(authService.registerDoctor(request));
    }

    @PostMapping("/register/pharmacist")
    public ApiResponse<Long> registerPharmacist(@RequestBody RegisterStaffRequest request) {
        return ApiResponse.ok(authService.registerPharmacist(request));
    }

    @GetMapping("/me")
    public ApiResponse<AuthResponse> me(@RequestHeader(value = "Authorization", required = false) String authorization) {
        return ApiResponse.ok(authService.me(authorization));
    }

    @PostMapping("/logout")
    public ApiResponse<Void> logout() {
        return ApiResponse.ok(null);
    }
}
