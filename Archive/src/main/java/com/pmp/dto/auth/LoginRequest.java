package com.pmp.dto.auth;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LoginRequest {
    @NotBlank(message = "Email or Roll Number is required")
    private String username; // can be email or roll number per SRS R2.1

    @NotBlank(message = "Password is required")
    private String password;
}

