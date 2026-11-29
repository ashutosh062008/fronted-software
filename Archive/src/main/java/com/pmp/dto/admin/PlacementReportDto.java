package com.pmp.dto.admin;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PlacementReportDto {
    private long totalDrives;
    private long totalApplications;
    private long totalSelections;
    private long totalPlacedStudents;
    private long totalVerifiedStudents;
    private double overallPlacementRate;

    private Double highestPackageLpa;
    private Double averagePackageLpa;
    private Double medianPackageLpa;

    private long unplacedStudentsCount;

    @Builder.Default
    private List<BranchStatsDto> branchWiseStats = new ArrayList<>();

    @Builder.Default
    private List<CompanyStatsDto> companyWiseStats = new ArrayList<>();

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class BranchStatsDto {
        private String branch;
        private long totalStudents;
        private long placedStudents;
        private double placementRate;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class CompanyStatsDto {
        private String companyName;
        private long drivesCount;
        private long selectionsCount;
    }
}

