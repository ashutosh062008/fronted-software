package com.pmp.mapper;

import com.pmp.dto.student.SelectionResponseDto;
import com.pmp.entity.Selection;
import org.springframework.stereotype.Component;

@Component
public class SelectionMapper {

    public SelectionResponseDto toDto(Selection selection) {
        if (selection == null) {
            return null;
        }

        var app = selection.getApplication();
        var student = app != null ? app.getStudent() : null;
        var drive = app != null ? app.getDrive() : null;
        var company = drive != null ? drive.getCompany() : null;

        return SelectionResponseDto.builder()
                .selectionId(selection.getSelectionId())
                .applicationId(app != null ? app.getApplicationId() : null)
                .studentId(student != null ? student.getStudentId() : null)
                .studentName(student != null ? student.getName() : null)
                .rollNo(student != null ? student.getRollNo() : null)
                .branch(student != null ? student.getBranch() : null)
                .driveId(drive != null ? drive.getDriveId() : null)
                .jobRole(drive != null ? drive.getJobRole() : null)
                .companyName(company != null ? company.getCompanyName() : null)
                .role(selection.getRole())
                .packageOffered(selection.getPackageOffered())
                .confirmedByAdmin(selection.isConfirmedByAdmin())
                .offerStatus(selection.getOfferStatus())
                .createdAt(selection.getCreatedAt())
                .build();
    }
}

