package com.pmp.dto.drive;

import com.pmp.entity.DriveApprovalStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DriveResponseDto {
    private Long driveId;
    private Long companyId;
    private String companyName;
    private String jobRole;
    private String packageRange;
    private String location;
    private LocalDate driveDate;
    private LocalDateTime deadline;
    private DriveApprovalStatus approvalStatus;
    private String returnComments;
    private EligibilityCriteriaDto eligibilityCriteria;
    @Builder.Default
    private List<RoundDto> rounds = new ArrayList<>();
    private Integer applicantsCount;
    private Boolean isEligible;
    @Builder.Default
    private List<String> ineligibilityReasons = new ArrayList<>();
    private Boolean hasApplied;
}

