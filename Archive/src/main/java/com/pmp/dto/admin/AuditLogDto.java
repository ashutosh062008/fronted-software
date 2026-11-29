package com.pmp.dto.admin;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AuditLogDto {
    private Long id;
    private Long adminUserId;
    private String action;
    private String entityType;
    private Long entityId;
    private String comments;
    private LocalDateTime createdAt;
}

