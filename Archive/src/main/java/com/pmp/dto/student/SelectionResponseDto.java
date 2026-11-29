package com.pmp.dto.student;

import com.pmp.entity.OfferStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SelectionResponseDto {
    private Long selectionId;
    private Long applicationId;
    private Long studentId;
    private String studentName;
    private String rollNo;
    private String branch;
    private Long driveId;
    private String jobRole;
    private String companyName;
    private String role;
    private String packageOffered;
    private boolean confirmedByAdmin;
    private OfferStatus offerStatus;
    private LocalDateTime createdAt;
}

