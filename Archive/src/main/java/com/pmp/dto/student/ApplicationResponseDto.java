package com.pmp.dto.student;

import com.pmp.entity.ApplicationStatus;
import com.pmp.entity.OfferStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ApplicationResponseDto {
    private Long applicationId;
    private Long studentId;
    private String studentName;
    private String rollNo;
    private String branch;
    private Float cgpa;
    private Integer activeBacklogs;
    private Long driveId;
    private String jobRole;
    private String companyName;
    private String resumePath;
    private LocalDateTime appliedOn;
    private ApplicationStatus status;

    @Builder.Default
    private List<RoundResultDto> roundResults = new ArrayList<>();

    @Builder.Default
    private List<StatusHistoryDto> statusHistories = new ArrayList<>();

    private SelectionSummaryDto selection;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class RoundResultDto {
        private Long resultId;
        private Long roundId;
        private Integer roundNo;
        private String roundName;
        private String result;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class StatusHistoryDto {
        private Long id;
        private ApplicationStatus fromStatus;
        private ApplicationStatus toStatus;
        private Long changedByUserId;
        private String comments;
        private LocalDateTime changedAt;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class SelectionSummaryDto {
        private Long selectionId;
        private String role;
        private String packageOffered;
        private boolean confirmedByAdmin;
        private OfferStatus offerStatus;
    }
}

