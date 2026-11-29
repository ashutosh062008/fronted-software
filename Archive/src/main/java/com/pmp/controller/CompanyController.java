package com.pmp.controller;

import com.pmp.common.dto.ApiResponse;
import com.pmp.dto.company.CompanyProfileDto;
import com.pmp.dto.company.CompanyProfileUpdateRequest;
import com.pmp.service.CompanyService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/company")
@RequiredArgsConstructor
@PreAuthorize("hasRole('COMPANY')")
@Tag(name = "Company Operations", description = "Endpoints for companies: profile, placement drives, applicants, rounds")
public class CompanyController {

    private final CompanyService companyService;
    private final com.pmp.service.DriveService driveService;
    private final com.pmp.service.ApplicationService applicationService;
    private final com.pmp.service.SelectionService selectionService;

    @GetMapping("/profile")
    @Operation(summary = "Get Company Profile", description = "Retrieves the authenticated company profile and approval status.")
    public ResponseEntity<ApiResponse<CompanyProfileDto>> getProfile(@AuthenticationPrincipal UserDetails userDetails) {
        CompanyProfileDto profile = companyService.getProfile(userDetails.getUsername());
        return ResponseEntity.ok(ApiResponse.success(profile));
    }

    @PutMapping("/profile")
    @Operation(summary = "Update Company Profile", description = "Updates company details (name, contact, phone, website, industry).")
    public ResponseEntity<ApiResponse<CompanyProfileDto>> updateProfile(
            @AuthenticationPrincipal UserDetails userDetails,
            @Valid @RequestBody CompanyProfileUpdateRequest request) {
        CompanyProfileDto updated = companyService.updateProfile(userDetails.getUsername(), request);
        return ResponseEntity.ok(ApiResponse.success("Company profile updated successfully", updated));
    }

    @PostMapping("/drives")
    @Operation(summary = "Post Placement Drive", description = "Posts a recruitment drive with eligibility criteria and rounds (status becomes PENDING).")
    public ResponseEntity<ApiResponse<com.pmp.dto.drive.DriveResponseDto>> createDrive(
            @AuthenticationPrincipal UserDetails userDetails,
            @Valid @RequestBody com.pmp.dto.drive.DriveCreateRequest request) {
        com.pmp.dto.drive.DriveResponseDto drive = driveService.createDrive(userDetails.getUsername(), request);
        return new ResponseEntity<>(ApiResponse.success("Placement drive posted successfully and submitted to TPO for approval.", drive), org.springframework.http.HttpStatus.CREATED);
    }

    @PutMapping("/drives/{id}")
    @Operation(summary = "Edit Placement Drive", description = "Edits drive details before application deadline; resubmits RETURNED drive to PENDING.")
    public ResponseEntity<ApiResponse<com.pmp.dto.drive.DriveResponseDto>> updateDrive(
            @AuthenticationPrincipal UserDetails userDetails,
            @PathVariable("id") Long id,
            @Valid @RequestBody com.pmp.dto.drive.DriveUpdateRequest request) {
        com.pmp.dto.drive.DriveResponseDto updated = driveService.updateDrive(id, userDetails.getUsername(), request);
        return ResponseEntity.ok(ApiResponse.success("Placement drive updated successfully.", updated));
    }

    @GetMapping("/drives")
    @Operation(summary = "Get Company Drives", description = "Returns all placement drives posted by the authenticated company.")
    public ResponseEntity<ApiResponse<java.util.List<com.pmp.dto.drive.DriveResponseDto>>> getMyDrives(
            @AuthenticationPrincipal UserDetails userDetails) {
        java.util.List<com.pmp.dto.drive.DriveResponseDto> drives = driveService.getCompanyDrives(userDetails.getUsername());
        return ResponseEntity.ok(ApiResponse.success(drives));
    }

    @GetMapping("/drives/{id}")
    @Operation(summary = "Get Drive Details", description = "Retrieves drive details by ID.")
    public ResponseEntity<ApiResponse<com.pmp.dto.drive.DriveResponseDto>> getDriveById(
            @PathVariable("id") Long id) {
        com.pmp.dto.drive.DriveResponseDto drive = driveService.getDriveDetails(id);
        return ResponseEntity.ok(ApiResponse.success(drive));
    }

    @GetMapping("/drives/{id}/applicants")
    @Operation(summary = "View Drive Applicants", description = "Retrieves list of applicants with their profile and resume, with filters by branch, CGPA, status, and search keywords.")
    public ResponseEntity<ApiResponse<java.util.List<com.pmp.dto.student.ApplicationResponseDto>>> getDriveApplicants(
            @AuthenticationPrincipal UserDetails userDetails,
            @PathVariable("id") Long driveId,
            @RequestParam(value = "branch", required = false) String branch,
            @RequestParam(value = "minCgpa", required = false) Float minCgpa,
            @RequestParam(value = "maxCgpa", required = false) Float maxCgpa,
            @RequestParam(value = "status", required = false) com.pmp.entity.ApplicationStatus status,
            @RequestParam(value = "keyword", required = false) String keyword) {
        java.util.List<com.pmp.dto.student.ApplicationResponseDto> applicants = applicationService.getDriveApplicants(
                driveId, userDetails.getUsername(), branch, minCgpa, maxCgpa, status, keyword);
        return ResponseEntity.ok(ApiResponse.success(applicants));
    }

    @GetMapping(value = "/drives/{id}/applicants/export", produces = "text/csv")
    @Operation(summary = "Export Applicants as CSV", description = "Downloads full applicant roster for a drive in CSV format.")
    public ResponseEntity<String> exportApplicants(
            @AuthenticationPrincipal UserDetails userDetails,
            @PathVariable("id") Long driveId) {
        String csvContent = applicationService.exportApplicantsCsv(driveId, userDetails.getUsername());
        return ResponseEntity.ok()
                .header(org.springframework.http.HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"drive_" + driveId + "_applicants.csv\"")
                .body(csvContent);
    }

    @PutMapping("/applications/{id}/status")
    @Operation(summary = "Update Applicant Status", description = "Shortlists, advances to interview, selects, or rejects candidate (strictly enforces valid state transitions).")
    public ResponseEntity<ApiResponse<com.pmp.dto.student.ApplicationResponseDto>> updateApplicantStatus(
            @AuthenticationPrincipal UserDetails userDetails,
            @PathVariable("id") Long applicationId,
            @Valid @RequestBody com.pmp.dto.company.ApplicationStatusUpdateRequest request) {
        com.pmp.dto.student.ApplicationResponseDto updated = applicationService.updateApplicationStatus(
                applicationId, userDetails.getUsername(), request);
        return ResponseEntity.ok(ApiResponse.success("Application status updated to " + request.getToStatus(), updated));
    }

    @PostMapping("/applications/{id}/round-results")
    @Operation(summary = "Record Round Result", description = "Records round outcome (PASSED, FAILED, PENDING) for an applicant.")
    public ResponseEntity<ApiResponse<com.pmp.dto.student.ApplicationResponseDto>> recordRoundResult(
            @AuthenticationPrincipal UserDetails userDetails,
            @PathVariable("id") Long applicationId,
            @Valid @RequestBody com.pmp.dto.company.RoundResultRequest request) {
        com.pmp.dto.student.ApplicationResponseDto updated = applicationService.recordRoundResult(
                applicationId, userDetails.getUsername(), request);
        return ResponseEntity.ok(ApiResponse.success("Round result recorded successfully.", updated));
    }

    @PostMapping("/drives/{id}/submit-final-list")
    @Operation(summary = "Submit Final Selection List", description = "Submits finalized list of selected candidates to TPO for verification and official offer confirmation.")
    public ResponseEntity<ApiResponse<java.util.List<com.pmp.dto.student.SelectionResponseDto>>> submitFinalList(
            @AuthenticationPrincipal UserDetails userDetails,
            @PathVariable("id") Long driveId,
            @RequestBody(required = false) com.pmp.dto.company.FinalSelectionSubmissionRequest request) {
        java.util.List<com.pmp.dto.student.SelectionResponseDto> selections = selectionService.submitFinalList(
                driveId, userDetails.getUsername(), request);
        return ResponseEntity.ok(ApiResponse.success("Final selection list submitted to TPO successfully.", selections));
    }

    @GetMapping("/drives/{id}/selections")
    @Operation(summary = "Get Drive Selections", description = "Retrieves all selection records submitted for a placement drive.")
    public ResponseEntity<ApiResponse<java.util.List<com.pmp.dto.student.SelectionResponseDto>>> getDriveSelections(
            @PathVariable("id") Long driveId) {
        java.util.List<com.pmp.dto.student.SelectionResponseDto> selections = selectionService.getSelectionsByDrive(driveId);
        return ResponseEntity.ok(ApiResponse.success(selections));
    }
}
