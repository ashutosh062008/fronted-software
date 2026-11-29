package com.pmp.controller;

import com.pmp.common.dto.ApiResponse;
import com.pmp.dto.auth.CompanyRegisterRequest;
import com.pmp.dto.auth.LoginRequest;
import com.pmp.dto.auth.LoginResponse;
import com.pmp.dto.auth.StudentRegisterRequest;
import com.pmp.service.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
@Tag(name = "Authentication", description = "Endpoints for user registration and JWT authentication")
public class AuthController {

    private final AuthService authService;

    @PostMapping("/register/student")
    @Operation(summary = "Register a new Student", description = "Creates a student account in PENDING_VERIFICATION status.")
    public ResponseEntity<ApiResponse<LoginResponse>> registerStudent(@Valid @RequestBody StudentRegisterRequest request) {
        LoginResponse response = authService.registerStudent(request);
        return new ResponseEntity<>(ApiResponse.success("Student registered successfully. Awaiting admin verification.", response), HttpStatus.CREATED);
    }

    @PostMapping("/register/company")
    @Operation(summary = "Register a new Company", description = "Creates a company account in PENDING_APPROVAL status.")
    public ResponseEntity<ApiResponse<LoginResponse>> registerCompany(@Valid @RequestBody CompanyRegisterRequest request) {
        LoginResponse response = authService.registerCompany(request);
        return new ResponseEntity<>(ApiResponse.success("Company registered successfully. Awaiting admin approval.", response), HttpStatus.CREATED);
    }

    @PostMapping("/login")
    @Operation(summary = "User Login", description = "Authenticates user using email or roll number and password. Returns JWT token.")
    public ResponseEntity<ApiResponse<LoginResponse>> login(@Valid @RequestBody LoginRequest request) {
        LoginResponse response = authService.login(request);
        return ResponseEntity.ok(ApiResponse.success("Login successful", response));
    }
}

