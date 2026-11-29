package com.pmp.service;

import com.pmp.common.exception.ResourceNotFoundException;
import com.pmp.common.exception.ScheduleClashException;
import com.pmp.common.exception.UnauthorizedOperationException;
import com.pmp.dto.drive.DriveCreateRequest;
import com.pmp.dto.drive.DriveResponseDto;
import com.pmp.dto.drive.DriveUpdateRequest;
import com.pmp.dto.drive.RoundDto;
import com.pmp.entity.*;
import com.pmp.mapper.DriveMapper;
import com.pmp.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class DriveService {

    private final DriveRepository driveRepository;
    private final CompanyRepository companyRepository;
    private final StudentRepository studentRepository;
    private final RoundRepository roundRepository;
    private final AuditLogRepository auditLogRepository;
    private final EligibilityService eligibilityService;
    private final NotificationService notificationService;
    private final DriveMapper driveMapper;

    @Transactional
    public DriveResponseDto createDrive(String companyEmail, DriveCreateRequest request) {
        Company company = companyRepository.findAll().stream()
                .filter(c -> c.getUser() != null && c.getUser().getEmail().equalsIgnoreCase(companyEmail))
                .findFirst()
                .orElseThrow(() -> new ResourceNotFoundException("Company not found for email: " + companyEmail));

        if (company.getUser().getStatus() != UserStatus.ACTIVE) {
            throw new UnauthorizedOperationException("Company account is not yet approved by TPO. Status: " + company.getUser().getStatus());
        }

        Drive drive = Drive.builder()
                .company(company)
                .jobRole(request.getJobRole().trim())
                .packageRange(request.getPackageRange().trim())
                .location(request.getLocation().trim())
                .driveDate(request.getDriveDate())
                .deadline(request.getDeadline())
                .approvalStatus(DriveApprovalStatus.PENDING)
                .build();

        // Eligibility Criteria
        EligibilityCriteria criteria = EligibilityCriteria.builder()
                .drive(drive)
                .allowedBranches(request.getEligibilityCriteria().getAllowedBranches().trim())
                .minCgpa(request.getEligibilityCriteria().getMinCgpa())
                .maxBacklogs(request.getEligibilityCriteria().getMaxBacklogs())
                .gradYear(request.getEligibilityCriteria().getGradYear())
                .build();
        drive.setEligibilityCriteria(criteria);

        // Rounds
        List<Round> rounds = new ArrayList<>();
        if (request.getRounds() != null) {
            for (RoundDto rDto : request.getRounds()) {
                rounds.add(Round.builder()
                        .drive(drive)
                        .roundNo(rDto.getRoundNo())
                        .roundName(rDto.getRoundName().trim())
                        .build());
            }
        }
        drive.setRounds(rounds);

        Drive savedDrive = driveRepository.save(drive);

        // Notify Admin of new drive submission
        String adminMsg = String.format("Drive Submitted: %s has posted a drive for '%s' (Drive Date: %s). Awaiting your approval.",
                company.getCompanyName(), savedDrive.getJobRole(), savedDrive.getDriveDate());
        notificationService.notifyAdmins(adminMsg, NotificationType.DRIVE_POSTED);

        return driveMapper.toDto(savedDrive);
    }

    @Transactional
    public DriveResponseDto updateDrive(Long driveId, String companyEmail, DriveUpdateRequest request) {
        Drive drive = driveRepository.findById(driveId)
                .orElseThrow(() -> new ResourceNotFoundException("Drive not found with ID: " + driveId));

        if (!drive.getCompany().getUser().getEmail().equalsIgnoreCase(companyEmail)) {
            throw new UnauthorizedOperationException("You can only modify drives created by your company.");
        }

        if (LocalDateTime.now().isAfter(drive.getDeadline())) {
            throw new UnauthorizedOperationException("Cannot modify drive after the application deadline: " + drive.getDeadline());
        }

        drive.setJobRole(request.getJobRole().trim());
        drive.setPackageRange(request.getPackageRange().trim());
        drive.setLocation(request.getLocation().trim());
        drive.setDriveDate(request.getDriveDate());
        drive.setDeadline(request.getDeadline());

        // If returned, resubmit to PENDING
        if (drive.getApprovalStatus() == DriveApprovalStatus.RETURNED) {
            drive.setApprovalStatus(DriveApprovalStatus.PENDING);
            drive.setReturnComments(null);

            String adminMsg = String.format("Resubmitted Drive: %s has updated and resubmitted returned drive #%d for '%s'.",
                    drive.getCompany().getCompanyName(), drive.getDriveId(), drive.getJobRole());
            notificationService.notifyAdmins(adminMsg, NotificationType.DRIVE_POSTED);
        }

        // Update Criteria
        if (drive.getEligibilityCriteria() != null) {
            drive.getEligibilityCriteria().setAllowedBranches(request.getEligibilityCriteria().getAllowedBranches().trim());
            drive.getEligibilityCriteria().setMinCgpa(request.getEligibilityCriteria().getMinCgpa());
            drive.getEligibilityCriteria().setMaxBacklogs(request.getEligibilityCriteria().getMaxBacklogs());
            drive.getEligibilityCriteria().setGradYear(request.getEligibilityCriteria().getGradYear());
        }

        // Update Rounds
        roundRepository.deleteAll(drive.getRounds());
        drive.getRounds().clear();
        if (request.getRounds() != null) {
            for (RoundDto rDto : request.getRounds()) {
                drive.getRounds().add(Round.builder()
                        .drive(drive)
                        .roundNo(rDto.getRoundNo())
                        .roundName(rDto.getRoundName().trim())
                        .build());
            }
        }

        Drive updated = driveRepository.save(drive);
        return driveMapper.toDto(updated);
    }

    @Transactional(readOnly = true)
    public List<DriveResponseDto> getCompanyDrives(String companyEmail) {
        Company company = companyRepository.findAll().stream()
                .filter(c -> c.getUser() != null && c.getUser().getEmail().equalsIgnoreCase(companyEmail))
                .findFirst()
                .orElseThrow(() -> new ResourceNotFoundException("Company not found for email: " + companyEmail));

        return driveRepository.findByCompany(company).stream()
                .map(driveMapper::toDto)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public DriveResponseDto getDriveDetails(Long driveId) {
        Drive drive = driveRepository.findById(driveId)
                .orElseThrow(() -> new ResourceNotFoundException("Drive not found with ID: " + driveId));
        return driveMapper.toDto(drive);
    }

    @Transactional(readOnly = true)
    public List<DriveResponseDto> getActiveApprovedDrivesForStudent(String studentEmail) {
        Student student = studentRepository.findAll().stream()
                .filter(s -> s.getUser() != null && s.getUser().getEmail().equalsIgnoreCase(studentEmail))
                .findFirst()
                .orElseThrow(() -> new ResourceNotFoundException("Student not found for email: " + studentEmail));

        List<Drive> activeApproved = driveRepository.findActiveApprovedDrives(LocalDateTime.now());

        return activeApproved.stream().map(drive -> {
            DriveResponseDto dto = driveMapper.toDto(drive);
            if (drive.getEligibilityCriteria() != null) {
                var eval = eligibilityService.evaluate(student, drive.getEligibilityCriteria());
                dto.setIsEligible(eval.isEligible());
                dto.setIneligibilityReasons(eval.getReasons());
            }
            return dto;
        }).collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<DriveResponseDto> getPendingDrives() {
        return driveRepository.findByApprovalStatus(DriveApprovalStatus.PENDING).stream()
                .map(driveMapper::toDto)
                .collect(Collectors.toList());
    }

    @Transactional
    public DriveResponseDto approveDrive(Long driveId, Long adminUserId, boolean allowClash) {
        Drive drive = driveRepository.findById(driveId)
                .orElseThrow(() -> new ResourceNotFoundException("Drive not found with ID: " + driveId));

        // Schedule clash check with other approved drives on the same date
        List<Drive> clashingDrives = driveRepository.findConflictingApprovedDrives(drive.getDriveDate(), drive.getDriveId());
        if (!clashingDrives.isEmpty() && !allowClash) {
            Drive clash = clashingDrives.get(0);
            throw new ScheduleClashException(String.format(
                    "Schedule Clash: Drive #%d for '%s' by '%s' is already approved for drive date %s.",
                    clash.getDriveId(), clash.getJobRole(), clash.getCompany().getCompanyName(), clash.getDriveDate()));
        }

        drive.setApprovalStatus(DriveApprovalStatus.APPROVED);
        drive.setReturnComments(null);
        Drive saved = driveRepository.save(drive);

        // Record Audit Log
        auditLogRepository.save(AuditLog.builder()
                .adminUserId(adminUserId)
                .action("APPROVE_DRIVE")
                .entityType("DRIVE")
                .entityId(driveId)
                .comments("Approved drive date " + drive.getDriveDate() + (clashingDrives.isEmpty() ? "" : " [Warning: clash acknowledged]"))
                .build());

        // Notify Company
        notificationService.sendNotification(
                drive.getCompany().getUser(),
                String.format("Good news! Your placement drive for '%s' (Date: %s) has been APPROVED by the TPO.",
                        drive.getJobRole(), drive.getDriveDate()),
                NotificationType.DRIVE_APPROVED);

        // Notify eligible students
        notificationService.notifyEligibleStudentsForDrive(saved);

        return driveMapper.toDto(saved);
    }

    @Transactional
    public DriveResponseDto rejectDrive(Long driveId, Long adminUserId, String reason) {
        Drive drive = driveRepository.findById(driveId)
                .orElseThrow(() -> new ResourceNotFoundException("Drive not found with ID: " + driveId));

        drive.setApprovalStatus(DriveApprovalStatus.REJECTED);
        drive.setReturnComments(reason);
        Drive saved = driveRepository.save(drive);

        auditLogRepository.save(AuditLog.builder()
                .adminUserId(adminUserId)
                .action("REJECT_DRIVE")
                .entityType("DRIVE")
                .entityId(driveId)
                .comments(reason)
                .build());

        notificationService.sendNotification(
                drive.getCompany().getUser(),
                String.format("Your placement drive for '%s' was REJECTED by the TPO. Reason: %s",
                        drive.getJobRole(), reason != null ? reason : "Not specified"),
                NotificationType.DRIVE_REJECTED);

        return driveMapper.toDto(saved);
    }

    @Transactional
    public DriveResponseDto returnDrive(Long driveId, Long adminUserId, String comments) {
        Drive drive = driveRepository.findById(driveId)
                .orElseThrow(() -> new ResourceNotFoundException("Drive not found with ID: " + driveId));

        drive.setApprovalStatus(DriveApprovalStatus.RETURNED);
        drive.setReturnComments(comments);
        Drive saved = driveRepository.save(drive);

        auditLogRepository.save(AuditLog.builder()
                .adminUserId(adminUserId)
                .action("RETURN_DRIVE")
                .entityType("DRIVE")
                .entityId(driveId)
                .comments(comments)
                .build());

        notificationService.sendNotification(
                drive.getCompany().getUser(),
                String.format("Your placement drive for '%s' was RETURNED by the TPO with feedback: %s. Please edit and resubmit.",
                        drive.getJobRole(), comments),
                NotificationType.DRIVE_RETURNED);

        return driveMapper.toDto(saved);
    }
}

