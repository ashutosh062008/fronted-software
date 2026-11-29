package com.pmp.dto.auth;

import com.pmp.entity.Role;
import com.pmp.entity.UserStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LoginResponse {
    private String token;
    @Builder.Default
    private String type = "Bearer";
    private Long userId;
    private String email;
    private Role role;
    private UserStatus status;
    private Long profileId; // studentId or companyId if applicable
    private String displayName; // student name or company name
}

