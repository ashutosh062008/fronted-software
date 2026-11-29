package com.pmp.controller;

import com.pmp.common.dto.ApiResponse;
import com.pmp.dto.student.StudentProfileDto;
import com.pmp.dto.student.StudentProfileUpdateRequest;
import com.pmp.service.StudentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/student")
@RequiredArgsConstructor
@PreAuthorize("hasRole('STUDENT')")
@Tag(name = "Student Operations", description = "Endpoints for students: profile, resume upload, drives, applications, selections")
public class StudentController {

    private final StudentService studentService;
    private final com.pmp.service.DriveService driveService;
    private final com.pmp.service.ApplicationService applicationService;
    private final com.pmp.service.SelectionService selectionService;

    @GetMapping("/profile")
    @Operation(summary = "Get Student Profile", description = "Retrieves student profile with completeness percentage and verification status.")
    public ResponseEntity<ApiResponse<StudentProfileDto>> getProfile(@AuthenticationPrincipal UserDetails userDetails) {
        StudentProfileDto profile = studentService.getProfile(userDetails.getUsername());
        return ResponseEntity.ok(ApiResponse.success(profile));
    }

    @PutMapping("/profile")
    @Operation(summary = "Update Student Profile", description = "Updates editable profile fields (academic details remain admin-only).")
    public ResponseEntity<ApiResponse<StudentProfileDto>> updateProfile(
            @AuthenticationPrincipal UserDetails userDetails,
            @Valid @RequestBody StudentProfileUpdateRequest request) {
        StudentProfileDto updated = studentService.updateProfile(userDetails.getUsername(), request);
        return ResponseEntity.ok(ApiResponse.success("Profile updated successfully", updated));
    }

    @PostMapping(value = "/profile/resume", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @Operation(summary = "Upload Student Resume", description = "Uploads or replaces resume in PDF format (maximum 2MB).")
    public ResponseEntity<ApiResponse<StudentProfileDto>> uploadResume(
            @AuthenticationPrincipal UserDetails userDetails,
            @RequestParam("file") MultipartFile file) {
        StudentProfileDto updated = studentService.uploadResume(userDetails.getUsername(), file);
        return ResponseEntity.ok(ApiResponse.success("Resume uploaded successfully", updated));
    }

    @GetMapping("/drives")
    @Operation(summary = "Get Active Placement Drives", description = "Returns all approved drives open for application with personalized eligibility evaluation.")
    public ResponseEntity<ApiResponse<java.util.List<com.pmp.dto.drive.DriveResponseDto>>> getActiveDrives(
            @AuthenticationPrincipal UserDetails userDetails) {
        java.util.List<com.pmp.dto.drive.DriveResponseDto> drives = driveService.getActiveApprovedDrivesForStudent(userDetails.getUsername());
        return ResponseEntity.ok(ApiResponse.success(drives));
    }

    @PostMapping("/drives/{driveId}/apply")
    @Operation(summary = "Apply to Placement Drive", description = "Applies to an approved drive using candidate's current resume after rigorous eligibility check.")
    public ResponseEntity<ApiResponse<com.pmp.dto.student.ApplicationResponseDto>> applyToDrive(
            @AuthenticationPrincipal UserDetails userDetails,
            @PathVariable("driveId") Long driveId) {
        com.pmp.dto.student.ApplicationResponseDto app = applicationService.applyToDrive(userDetails.getUsername(), driveId);
        return new ResponseEntity<>(ApiResponse.success("Application submitted successfully.", app), org.springframework.http.HttpStatus.CREATED);
    }

    @GetMapping("/applications")
    @Operation(summary = "Track Applications", description = "Lists all applications submitted by candidate with current status, round results, and status history.")
    public ResponseEntity<ApiResponse<java.util.List<com.pmp.dto.student.ApplicationResponseDto>>> getMyApplications(
            @AuthenticationPrincipal UserDetails userDetails) {
        java.util.List<com.pmp.dto.student.ApplicationResponseDto> applications = applicationService.getStudentApplications(userDetails.getUsername());
        return ResponseEntity.ok(ApiResponse.success(applications));
    }

    @PutMapping("/applications/{id}/withdraw")
    @Operation(summary = "Withdraw Application", description = "Withdraws application (allowed only before interview stage: from APPLIED or SHORTLISTED).")
    public ResponseEntity<ApiResponse<com.pmp.dto.student.ApplicationResponseDto>> withdrawApplication(
            @AuthenticationPrincipal UserDetails userDetails,
            @PathVariable("id") Long id) {
        com.pmp.dto.student.ApplicationResponseDto app = applicationService.withdrawApplication(id, userDetails.getUsername());
        return ResponseEntity.ok(ApiResponse.success("Application withdrawn successfully.", app));
    }

    @GetMapping("/selections")
    @Operation(summary = "Get Student Selections and Offers", description = "Retrieves all selection and offer records for the student.")
    public ResponseEntity<ApiResponse<java.util.List<com.pmp.dto.student.SelectionResponseDto>>> getMySelections(
            @AuthenticationPrincipal UserDetails userDetails) {
        java.util.List<com.pmp.dto.student.SelectionResponseDto> selections = selectionService.getSelectionsForStudent(userDetails.getUsername());
        return ResponseEntity.ok(ApiResponse.success(selections));
    }

    @PutMapping("/selections/{id}/offer-response")
    @Operation(summary = "Respond to Placement Offer", description = "Accepts or declines a confirmed placement offer.")
    public ResponseEntity<ApiResponse<com.pmp.dto.student.SelectionResponseDto>> respondToOffer(
            @AuthenticationPrincipal UserDetails userDetails,
            @PathVariable("id") Long id,
            @Valid @RequestBody com.pmp.dto.student.OfferResponseRequest request) {
        com.pmp.dto.student.SelectionResponseDto updated = selectionService.respondToOfferByStudent(id, userDetails.getUsername(), request);
        return ResponseEntity.ok(ApiResponse.success("Offer response recorded as " + request.getOfferStatus(), updated));
    }
}
