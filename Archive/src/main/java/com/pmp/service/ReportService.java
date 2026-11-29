package com.pmp.service;

import com.pmp.dto.admin.PlacementReportDto;
import com.pmp.entity.*;
import com.pmp.repository.*;
import lombok.RequiredArgsConstructor;
import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVPrinter;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.StringWriter;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ReportService {

    private final DriveRepository driveRepository;
    private final ApplicationRepository applicationRepository;
    private final SelectionRepository selectionRepository;
    private final StudentRepository studentRepository;
    private final CompanyRepository companyRepository;

    private static final Pattern NUMERIC_PATTERN = Pattern.compile("(\\d+(\\.\\d+)?)");

    @Transactional(readOnly = true)
    public PlacementReportDto generatePlacementReport() {
        long totalDrives = driveRepository.count();
        long totalApplications = applicationRepository.count();

        List<Selection> confirmedSelections = selectionRepository.findAllConfirmedSelections();
        long totalSelections = confirmedSelections.size();

        List<Student> allStudents = studentRepository.findAll();
        List<Student> verifiedStudents = allStudents.stream()
                .filter(s -> s.getUser() != null && s.getUser().getStatus() == UserStatus.ACTIVE)
                .toList();

        Set<Long> placedStudentIds = confirmedSelections.stream()
                .map(s -> s.getApplication().getStudent().getStudentId())
                .collect(Collectors.toSet());

        long totalPlacedStudents = placedStudentIds.size();
        long totalVerifiedCount = verifiedStudents.size();
        double overallPlacementRate = totalVerifiedCount > 0
                ? Math.round(((double) totalPlacedStudents / totalVerifiedCount) * 10000.0) / 100.0
                : 0.0;
        long unplacedStudentsCount = Math.max(0, totalVerifiedCount - totalPlacedStudents);

        // Package statistics (parse numeric LPA from package strings)
        List<Double> packages = new ArrayList<>();
        for (Selection s : confirmedSelections) {
            Double val = extractPackageValue(s.getPackageOffered());
            if (val != null) {
                packages.add(val);
            }
        }
        Collections.sort(packages);

        Double highest = packages.isEmpty() ? 0.0 : packages.get(packages.size() - 1);
        Double average = packages.isEmpty() ? 0.0 : Math.round((packages.stream().mapToDouble(Double::doubleValue).average().orElse(0.0)) * 100.0) / 100.0;
        Double median = 0.0;
        if (!packages.isEmpty()) {
            int mid = packages.size() / 2;
            if (packages.size() % 2 == 1) {
                median = packages.get(mid);
            } else {
                median = Math.round(((packages.get(mid - 1) + packages.get(mid)) / 2.0) * 100.0) / 100.0;
            }
        }

        // Branch-wise stats
        Map<String, List<Student>> branchMap = verifiedStudents.stream()
                .collect(Collectors.groupingBy(Student::getBranch));
        List<PlacementReportDto.BranchStatsDto> branchStats = new ArrayList<>();

        for (Map.Entry<String, List<Student>> entry : branchMap.entrySet()) {
            String branch = entry.getKey();
            List<Student> branchStudents = entry.getValue();
            long branchTotal = branchStudents.size();
            long branchPlaced = branchStudents.stream()
                    .filter(s -> placedStudentIds.contains(s.getStudentId()))
                    .count();
            double rate = branchTotal > 0 ? Math.round(((double) branchPlaced / branchTotal) * 10000.0) / 100.0 : 0.0;

            branchStats.add(PlacementReportDto.BranchStatsDto.builder()
                    .branch(branch)
                    .totalStudents(branchTotal)
                    .placedStudents(branchPlaced)
                    .placementRate(rate)
                    .build());
        }

        // Company-wise stats
        List<Company> companies = companyRepository.findAll();
        List<PlacementReportDto.CompanyStatsDto> companyStats = new ArrayList<>();
        for (Company comp : companies) {
            long driveCount = driveRepository.findByCompany(comp).size();
            long selCount = confirmedSelections.stream()
                    .filter(s -> s.getApplication().getDrive().getCompany().getCompanyId().equals(comp.getCompanyId()))
                    .count();
            companyStats.add(PlacementReportDto.CompanyStatsDto.builder()
                    .companyName(comp.getCompanyName())
                    .drivesCount(driveCount)
                    .selectionsCount(selCount)
                    .build());
        }

        return PlacementReportDto.builder()
                .totalDrives(totalDrives)
                .totalApplications(totalApplications)
                .totalSelections(totalSelections)
                .totalPlacedStudents(totalPlacedStudents)
                .totalVerifiedStudents(totalVerifiedCount)
                .overallPlacementRate(overallPlacementRate)
                .highestPackageLpa(highest)
                .averagePackageLpa(average)
                .medianPackageLpa(median)
                .unplacedStudentsCount(unplacedStudentsCount)
                .branchWiseStats(branchStats)
                .companyWiseStats(companyStats)
                .build();
    }

    @Transactional(readOnly = true)
    public String exportPlacementReportCsv() {
        PlacementReportDto report = generatePlacementReport();
        StringWriter writer = new StringWriter();

        try (CSVPrinter printer = new CSVPrinter(writer, CSVFormat.DEFAULT)) {
            printer.printRecord("PLACEMENT MANAGEMENT PORTAL (PMP) - EXECUTIVE SUMMARY REPORT");
            printer.println();

            printer.printRecord("Metric", "Value");
            printer.printRecord("Total Placement Drives", report.getTotalDrives());
            printer.printRecord("Total Candidate Applications", report.getTotalApplications());
            printer.printRecord("Total Confirmed Selections", report.getTotalSelections());
            printer.printRecord("Total Placed Students", report.getTotalPlacedStudents());
            printer.printRecord("Total Verified Registered Students", report.getTotalVerifiedStudents());
            printer.printRecord("Overall Placement Percentage", report.getOverallPlacementRate() + "%");
            printer.printRecord("Highest Package (LPA)", report.getHighestPackageLpa());
            printer.printRecord("Average Package (LPA)", report.getAveragePackageLpa());
            printer.printRecord("Median Package (LPA)", report.getMedianPackageLpa());
            printer.printRecord("Unplaced Students Count", report.getUnplacedStudentsCount());
            printer.println();

            printer.printRecord("BRANCH-WISE PLACEMENT BREAKDOWN");
            printer.printRecord("Branch", "Total Students", "Placed Students", "Placement Rate (%)");
            for (var b : report.getBranchWiseStats()) {
                printer.printRecord(b.getBranch(), b.getTotalStudents(), b.getPlacedStudents(), b.getPlacementRate());
            }
            printer.println();

            printer.printRecord("COMPANY-WISE RECRUITMENT SUMMARY");
            printer.printRecord("Company Name", "Drives Conducted", "Selections Confirmed");
            for (var c : report.getCompanyWiseStats()) {
                printer.printRecord(c.getCompanyName(), c.getDrivesCount(), c.getSelectionsCount());
            }

            printer.flush();
            return writer.toString();
        } catch (Exception e) {
            throw new RuntimeException("Failed to export placement report to CSV", e);
        }
    }

    private Double extractPackageValue(String packageStr) {
        if (packageStr == null || packageStr.isBlank()) return null;
        Matcher matcher = NUMERIC_PATTERN.matcher(packageStr);
        List<Double> numbers = new ArrayList<>();
        while (matcher.find()) {
            try {
                numbers.add(Double.parseDouble(matcher.group(1)));
            } catch (NumberFormatException ignored) {}
        }
        if (numbers.isEmpty()) return null;
        // If range like 10-14, take average
        return numbers.stream().mapToDouble(Double::doubleValue).average().orElse(0.0);
    }
}

