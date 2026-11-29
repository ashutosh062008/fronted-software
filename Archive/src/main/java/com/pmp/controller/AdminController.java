package com.pmp.controller;

import com.pmp.common.dto.ApiResponse;
import com.pmp.dto.admin.*;
import com.pmp.dto.company.CompanyProfileDto;
import com.pmp.dto.drive.DriveResponseDto;
import com.pmp.dto.student.ApplicationResponseDto;
import com.pmp.dto.student.OfferResponseRequest;
import com.pmp.dto.student.SelectionResponseDto;
import com.pmp.dto.student.StudentProfileDto;
import com.pmp.entity.User;
import com.pmp.repository.UserRepository;
import com.pmp.service.*;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
@Tag(name = "Admin / TPO Governance", description = "Endpoints for TPO: approvals, drive reviews, confirmations, audit logs, and reports")
public class AdminController {

    private final AdminService adminService;
    private final DriveService driveService;
    private final ApplicationService applicationService;
    private final SelectionService selectionService;
    private final AnnouncementService announcementService;
    private final ReportService reportService;
    private final UserRepository userRepository;

    private Long getAdminUserId(UserDetails userDetails) {
        User user = userRepository.findByEmail(userDetails.getUsername()).orElseThrow();
        return user.getUserId();
    }

    // --- Company Approvals ---

    @GetMapping("/companies/pending")
    @Operation(summary = "Get Pending Companies", description = "Retrieves all companies awaiting TPO registration approval.")
    public ResponseEntity<ApiResponse<List<CompanyProfileDto>>> getPendingCompanies() {
        List<CompanyProfileDto> pending = adminService.getPendingCompanies();
        return ResponseEntity.ok(ApiResponse.success(pending));
    }

    @PutMapping("/companies/{id}/approve")
    @Operation(summary = "Approve Company", description = "Approves company registration, activating their account to post drives.")
    public ResponseEntity<ApiResponse<CompanyProfileDto>> approveCompany(
            @AuthenticationPrincipal UserDetails userDetails,
            @PathVariable("id") Long id) {
        CompanyProfileDto approved = adminService.approveCompany(id, getAdminUserId(userDetails));
        return ResponseEntity.ok(ApiResponse.success("Company registration approved successfully.", approved));
    }

    @PutMapping("/companies/{id}/reject")
    @Operation(summary = "Reject Company", description = "Rejects company registration.")
    public ResponseEntity<ApiResponse<CompanyProfileDto>> rejectCompany(
            @AuthenticationPrincipal UserDetails userDetails,
            @PathVariable("id") Long id,
            @RequestParam(value = "reason", required = false) String reason) {
        CompanyProfileDto rejected = adminService.rejectCompany(id, getAdminUserId(userDetails), reason);
        return ResponseEntity.ok(ApiResponse.success("Company registration rejected.", rejected));
    }

    // --- Student Verification ---

    @GetMapping("/students/pending")
    @Operation(summary = "Get Pending Students", description = "Retrieves all students awaiting identity and academic credential verification.")
    public ResponseEntity<ApiResponse<List<StudentProfileDto>>> getPendingStudents() {
        List<StudentProfileDto> pending = adminService.getPendingStudents();
        return ResponseEntity.ok(ApiResponse.success(pending));
    }

    @PutMapping("/students/{id}/verify")
    @Operation(summary = "Verify Student", description = "Verifies student profile and academic standing, allowing them to apply to placement drives.")
    public ResponseEntity<ApiResponse<StudentProfileDto>> verifyStudent(
            @AuthenticationPrincipal UserDetails userDetails,
            @PathVariable("id") Long id) {
        StudentProfileDto verified = adminService.verifyStudent(id, getAdminUserId(userDetails));
        return ResponseEntity.ok(ApiResponse.success("Student verified successfully.", verified));
    }

    @PutMapping("/students/{id}/reject")
    @Operation(summary = "Reject Student", description = "Rejects student registration.")
    public ResponseEntity<ApiResponse<StudentProfileDto>> rejectStudent(
            @AuthenticationPrincipal UserDetails userDetails,
            @PathVariable("id") Long id,
            @RequestParam(value = "reason", required = false) String reason) {
        StudentProfileDto rejected = adminService.rejectStudent(id, getAdminUserId(userDetails), reason);
        return ResponseEntity.ok(ApiResponse.success("Student verification rejected.", rejected));
    }

    @PutMapping("/students/{id}/academic-details")
    @Operation(summary = "Update Student Academic Details", description = "Authoritative TPO update for student CGPA, backlogs, branch, or grad year.")
    public ResponseEntity<ApiResponse<StudentProfileDto>> updateStudentAcademicDetails(
            @AuthenticationPrincipal UserDetails userDetails,
            @PathVariable("id") Long id,
            @Valid @RequestBody StudentAcademicUpdateRequest request) {
        StudentProfileDto updated = adminService.updateStudentAcademicDetails(id, getAdminUserId(userDetails), request);
        return ResponseEntity.ok(ApiResponse.success("Student academic details updated successfully.", updated));
    }

    // --- Drive Approvals ---

    @GetMapping("/drives/pending")
    @Operation(summary = "Get Pending Placement Drives", description = "Lists all drives submitted by companies awaiting TPO approval.")
    public ResponseEntity<ApiResponse<List<DriveResponseDto>>> getPendingDrives() {
        List<DriveResponseDto> pending = driveService.getPendingDrives();
        return ResponseEntity.ok(ApiResponse.success(pending));
    }

    @PutMapping("/drives/{id}/approve")
    @Operation(summary = "Approve Drive", description = "Approves placement drive with schedule clash detection. Notifies eligible students.")
    public ResponseEntity<ApiResponse<DriveResponseDto>> approveDrive(
            @AuthenticationPrincipal UserDetails userDetails,
            @PathVariable("id") Long id,
            @RequestParam(value = "allowClash", defaultValue = "false") boolean allowClash) {
        DriveResponseDto approved = driveService.approveDrive(id, getAdminUserId(userDetails), allowClash);
        return ResponseEntity.ok(ApiResponse.success("Placement drive approved and announced to eligible students.", approved));
    }

    @PutMapping("/drives/{id}/reject")
    @Operation(summary = "Reject Drive", description = "Rejects placement drive.")
    public ResponseEntity<ApiResponse<DriveResponseDto>> rejectDrive(
            @AuthenticationPrincipal UserDetails userDetails,
            @PathVariable("id") Long id,
            @RequestParam(value = "reason", required = false) String reason) {
        DriveResponseDto rejected = driveService.rejectDrive(id, getAdminUserId(userDetails), reason);
        return ResponseEntity.ok(ApiResponse.success("Placement drive rejected.", rejected));
    }

    @PutMapping("/drives/{id}/return")
    @Operation(summary = "Return Drive with Comments", description = "Returns placement drive back to company for corrections with TPO comments.")
    public ResponseEntity<ApiResponse<DriveResponseDto>> returnDrive(
            @AuthenticationPrincipal UserDetails userDetails,
            @PathVariable("id") Long id,
            @Valid @RequestBody DriveReturnRequest request) {
        DriveResponseDto returned = driveService.returnDrive(id, getAdminUserId(userDetails), request.getComments());
        return ResponseEntity.ok(ApiResponse.success("Placement drive returned to company with comments.", returned));
    }

    // --- Selections Confirmation ---

    @PostMapping("/drives/{id}/confirm-selections")
    @Operation(summary = "Confirm Drive Selections", description = "Verifies company's final list, marks confirmed_by_admin=true, enforces placement offer limit, and marks candidate Placed.")
    public ResponseEntity<ApiResponse<List<SelectionResponseDto>>> confirmSelections(
            @AuthenticationPrincipal UserDetails userDetails,
            @PathVariable("id") Long driveId,
            @RequestBody(required = false) ConfirmSelectionsRequest request) {
        List<SelectionResponseDto> confirmed = selectionService.confirmSelections(driveId, getAdminUserId(userDetails), request);
        return ResponseEntity.ok(ApiResponse.success("Selections confirmed, candidates marked Placed, and offer notifications dispatched.", confirmed));
    }

    @PutMapping("/selections/{id}/offer-response")
    @Operation(summary = "Record Student Offer Response (Admin)", description = "Allows TPO to manually record candidate offer acceptance or rejection per SRS R9.4.")
    public ResponseEntity<ApiResponse<SelectionResponseDto>> recordOfferResponse(
            @AuthenticationPrincipal UserDetails userDetails,
            @PathVariable("id") Long selectionId,
            @Valid @RequestBody OfferResponseRequest request) {
        SelectionResponseDto updated = selectionService.recordOfferResponseByAdmin(selectionId, getAdminUserId(userDetails), request);
        return ResponseEntity.ok(ApiResponse.success("Offer response recorded successfully.", updated));
    }

    // --- Applications Overview (Read-Only) ---

    @GetMapping("/applications")
    @Operation(summary = "View All Applications", description = "Read-only listing of all placement applications across all drives and students.")
    public ResponseEntity<ApiResponse<List<ApplicationResponseDto>>> getAllApplications() {
        List<ApplicationResponseDto> applications = applicationService.getAllApplicationsForAdmin();
        return ResponseEntity.ok(ApiResponse.success(applications));
    }

    // --- Announcements ---

    @PostMapping("/announcements")
    @Operation(summary = "Post Campus Announcement", description = "Broadcasts campus recruitment announcement to all registered students and companies.")
    public ResponseEntity<ApiResponse<AnnouncementDto>> createAnnouncement(
            @AuthenticationPrincipal UserDetails userDetails,
            @Valid @RequestBody AnnouncementCreateRequest request) {
        AnnouncementDto announcement = announcementService.createAnnouncement(request, "TPO Admin (" + userDetails.getUsername() + ")");
        return new ResponseEntity<>(ApiResponse.success("Announcement broadcasted successfully to all users.", announcement), HttpStatus.CREATED);
    }

    // --- Reports and Analytics ---

    @GetMapping("/reports")
    @Operation(summary = "Placement Reports & Analytics", description = "Generates comprehensive placement statistics: total drives, applications, selections, placed students, branch-wise and company-wise counts, package stats.")
    public ResponseEntity<ApiResponse<PlacementReportDto>> getPlacementReport() {
        PlacementReportDto report = reportService.generatePlacementReport();
        return ResponseEntity.ok(ApiResponse.success(report));
    }

    @GetMapping(value = "/reports/export", produces = "text/csv")
    @Operation(summary = "Export Placement Report as CSV", description = "Exports full placement analytics report as CSV.")
    public ResponseEntity<String> exportPlacementReportCsv() {
        String csvContent = reportService.exportPlacementReportCsv();
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"placement_report.csv\"")
                .body(csvContent);
    }

    // --- Audit Logs ---

    @GetMapping("/audit-logs")
    @Operation(summary = "View Audit Logs", description = "Returns chronological immutable audit log of administrative decisions (approvals, rejections, returns, confirmations).")
    public ResponseEntity<ApiResponse<List<AuditLogDto>>> getAuditLogs() {
        List<AuditLogDto> logs = adminService.getAuditLogs();
        return ResponseEntity.ok(ApiResponse.success(logs));
    }
}

