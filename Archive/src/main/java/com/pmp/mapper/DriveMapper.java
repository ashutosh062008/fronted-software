package com.pmp.mapper;

import com.pmp.dto.drive.DriveResponseDto;
import com.pmp.dto.drive.EligibilityCriteriaDto;
import com.pmp.dto.drive.RoundDto;
import com.pmp.entity.Drive;
import com.pmp.entity.EligibilityCriteria;
import com.pmp.entity.Round;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Component
public class DriveMapper {

    public DriveResponseDto toDto(Drive drive) {
        if (drive == null) {
            return null;
        }

        EligibilityCriteriaDto criteriaDto = null;
        if (drive.getEligibilityCriteria() != null) {
            EligibilityCriteria ec = drive.getEligibilityCriteria();
            criteriaDto = EligibilityCriteriaDto.builder()
                    .criteriaId(ec.getCriteriaId())
                    .allowedBranches(ec.getAllowedBranches())
                    .minCgpa(ec.getMinCgpa())
                    .maxBacklogs(ec.getMaxBacklogs())
                    .gradYear(ec.getGradYear())
                    .build();
        }

        List<RoundDto> roundDtos = new ArrayList<>();
        if (drive.getRounds() != null) {
            roundDtos = drive.getRounds().stream()
                    .map(r -> RoundDto.builder()
                            .roundId(r.getRoundId())
                            .roundNo(r.getRoundNo())
                            .roundName(r.getRoundName())
                            .build())
                    .collect(Collectors.toList());
        }

        return DriveResponseDto.builder()
                .driveId(drive.getDriveId())
                .companyId(drive.getCompany() != null ? drive.getCompany().getCompanyId() : null)
                .companyName(drive.getCompany() != null ? drive.getCompany().getCompanyName() : null)
                .jobRole(drive.getJobRole())
                .packageRange(drive.getPackageRange())
                .location(drive.getLocation())
                .driveDate(drive.getDriveDate())
                .deadline(drive.getDeadline())
                .approvalStatus(drive.getApprovalStatus())
                .returnComments(drive.getReturnComments())
                .eligibilityCriteria(criteriaDto)
                .rounds(roundDtos)
                .build();
    }
}

