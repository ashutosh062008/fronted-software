package com.pmp.dto.auth;

import com.pmp.entity.Role;
import com.pmp.entity.UserStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserSummaryDto {
    private Long userId;
    private String email;
    private Role role;
    private UserStatus status;
    private LocalDateTime createdAt;
}

