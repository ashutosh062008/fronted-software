package com.pmp.mapper;

import com.pmp.dto.student.ApplicationResponseDto;
import com.pmp.entity.Application;
import org.springframework.stereotype.Component;

import java.util.stream.Collectors;

@Component
public class ApplicationMapper {

    public ApplicationResponseDto toDto(Application application) {
        if (application == null) {
            return null;
        }

        var roundResults = application.getRoundResults() != null
                ? application.getRoundResults().stream()
                .map(rr -> ApplicationResponseDto.RoundResultDto.builder()
                        .resultId(rr.getResultId())
                        .roundId(rr.getRound() != null ? rr.getRound().getRoundId() : null)
                        .roundNo(rr.getRound() != null ? rr.getRound().getRoundNo() : null)
                        .roundName(rr.getRound() != null ? rr.getRound().getRoundName() : null)
                        .result(rr.getResult() != null ? rr.getResult().name() : null)
                        .build())
                .collect(Collectors.toList())
                : null;

        var statusHistories = application.getStatusHistories() != null
                ? application.getStatusHistories().stream()
                .map(sh -> ApplicationResponseDto.StatusHistoryDto.builder()
                        .id(sh.getId())
                        .fromStatus(sh.getFromStatus())
                        .toStatus(sh.getToStatus())
                        .changedByUserId(sh.getChangedByUserId())
                        .comments(sh.getComments())
                        .changedAt(sh.getChangedAt())
                        .build())
                .collect(Collectors.toList())
                : null;

        ApplicationResponseDto.SelectionSummaryDto selectionSummary = null;
        if (application.getSelection() != null) {
            var sel = application.getSelection();
            selectionSummary = ApplicationResponseDto.SelectionSummaryDto.builder()
                    .selectionId(sel.getSelectionId())
                    .role(sel.getRole())
                    .packageOffered(sel.getPackageOffered())
                    .confirmedByAdmin(sel.isConfirmedByAdmin())
                    .offerStatus(sel.getOfferStatus())
                    .build();
        }

        return ApplicationResponseDto.builder()
                .applicationId(application.getApplicationId())
                .studentId(application.getStudent() != null ? application.getStudent().getStudentId() : null)
                .studentName(application.getStudent() != null ? application.getStudent().getName() : null)
                .rollNo(application.getStudent() != null ? application.getStudent().getRollNo() : null)
                .branch(application.getStudent() != null ? application.getStudent().getBranch() : null)
                .cgpa(application.getStudent() != null ? application.getStudent().getCgpa() : null)
                .activeBacklogs(application.getStudent() != null ? application.getStudent().getActiveBacklogs() : null)
                .driveId(application.getDrive() != null ? application.getDrive().getDriveId() : null)
                .jobRole(application.getDrive() != null ? application.getDrive().getJobRole() : null)
                .companyName(application.getDrive() != null && application.getDrive().getCompany() != null
                        ? application.getDrive().getCompany().getCompanyName() : null)
                .resumePath(application.getResumePath())
                .appliedOn(application.getAppliedOn())
                .status(application.getStatus())
                .roundResults(roundResults)
                .statusHistories(statusHistories)
                .selection(selectionSummary)
                .build();
    }
}

