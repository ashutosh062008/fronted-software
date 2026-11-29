package com.pmp.service;

import com.pmp.common.exception.*;
import com.pmp.dto.company.ApplicationStatusUpdateRequest;
import com.pmp.dto.company.RoundResultRequest;
import com.pmp.dto.student.ApplicationResponseDto;
import com.pmp.entity.*;
import com.pmp.mapper.ApplicationMapper;
import com.pmp.mapper.StudentMapper;
import com.pmp.repository.*;
import lombok.RequiredArgsConstructor;
import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVPrinter;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.StringWriter;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ApplicationService {

    private final ApplicationRepository applicationRepository;
    private final DriveRepository driveRepository;
    private final StudentRepository studentRepository;
    private final CompanyRepository companyRepository;
    private final RoundRepository roundRepository;
    private final RoundResultRepository roundResultRepository;
    private final StatusHistoryRepository statusHistoryRepository;
    private final EligibilityService eligibilityService;
    private final ApplicationStateMachineService stateMachineService;
    private final NotificationService notificationService;
    private final ApplicationMapper applicationMapper;
    private final StudentMapper studentMapper;

    @Transactional
    public ApplicationResponseDto applyToDrive(String studentEmail, Long driveId) {
        Student student = studentRepository.findAll().stream()
                .filter(s -> s.getUser() != null && s.getUser().getEmail().equalsIgnoreCase(studentEmail))
                .findFirst()
                .orElseThrow(() -> new ResourceNotFoundException("Student profile not found."));

        // 1. Check Student Verification
        if (student.getUser().getStatus() != UserStatus.ACTIVE) {
            throw new UnauthorizedOperationException("Your account is pending verification by TPO. Only verified students may apply to drives.");
        }

        // 2. Check Resume & Completeness
        if (student.getResumePath() == null || student.getResumePath().isBlank()) {
            throw new IllegalArgumentException("You must upload a resume before applying to placement drives.");
        }
        int completeness = studentMapper.calculateCompleteness(student);
        if (completeness < 80) {
            throw new IllegalArgumentException(String.format("Profile completeness (%d%%) is below the minimum required 80%%.", completeness));
        }

        // 3. Check Drive
        Drive drive = driveRepository.findById(driveId)
                .orElseThrow(() -> new ResourceNotFoundException("Drive not found with ID: " + driveId));

        if (drive.getApprovalStatus() != DriveApprovalStatus.APPROVED) {
            throw new UnauthorizedOperationException("Cannot apply to a drive that has not been approved by the TPO.");
        }

        if (LocalDateTime.now().isAfter(drive.getDeadline())) {
            throw new IllegalArgumentException("Application deadline of " + drive.getDeadline() + " has already passed.");
        }

        // 4. Duplicate Check
        if (applicationRepository.existsByStudentAndDrive(student, drive)) {
            throw new DuplicateResourceException("You have already applied to this placement drive.");
        }

        // 5. Eligibility Check
        if (drive.getEligibilityCriteria() != null) {
            var result = eligibilityService.evaluate(student, drive.getEligibilityCriteria());
            if (!result.isEligible()) {
                throw new IneligibleStudentException("Ineligible to apply: " + String.join(" ", result.getReasons()));
            }
        }

        // 6. Save Application
        Application application = Application.builder()
                .student(student)
                .drive(drive)
                .resumePath(student.getResumePath())
                .status(ApplicationStatus.APPLIED)
                .build();
        Application saved = applicationRepository.save(application);

        // 7. Status History
        StatusHistory history = StatusHistory.builder()
                .application(saved)
                .fromStatus(null)
                .toStatus(ApplicationStatus.APPLIED)
                .changedByUserId(student.getUser().getUserId())
                .comments("Application submitted by candidate.")
                .build();
        statusHistoryRepository.save(history);

        // 8. Notify Company
        String compMsg = String.format("New Application: %s (%s, CGPA: %.2f) applied to your '%s' drive.",
                student.getName(), student.getRollNo(), student.getCgpa(), drive.getJobRole());
        notificationService.sendNotification(drive.getCompany().getUser(), compMsg, NotificationType.APPLICATION_SUBMITTED);

        return applicationMapper.toDto(saved);
    }

    @Transactional(readOnly = true)
    public List<ApplicationResponseDto> getStudentApplications(String studentEmail) {
        Student student = studentRepository.findAll().stream()
                .filter(s -> s.getUser() != null && s.getUser().getEmail().equalsIgnoreCase(studentEmail))
                .findFirst()
                .orElseThrow(() -> new ResourceNotFoundException("Student not found."));

        return applicationRepository.findByStudentOrderByAppliedOnDesc(student).stream()
                .map(applicationMapper::toDto)
                .collect(Collectors.toList());
    }

    @Transactional
    public ApplicationResponseDto withdrawApplication(Long applicationId, String studentEmail) {
        Application application = applicationRepository.findById(applicationId)
                .orElseThrow(() -> new ResourceNotFoundException("Application not found with ID: " + applicationId));

        if (!application.getStudent().getUser().getEmail().equalsIgnoreCase(studentEmail)) {
            throw new UnauthorizedOperationException("You can only withdraw your own applications.");
        }

        stateMachineService.validateAndTransition(
                application,
                ApplicationStatus.WITHDRAWN,
                application.getStudent().getUser().getUserId(),
                Role.STUDENT,
                "Candidate voluntarily withdrew the application.");

        Application saved = applicationRepository.save(application);

        // Notify Company
        String compMsg = String.format("Withdrawal: Candidate %s (%s) withdrew their application for '%s'.",
                application.getStudent().getName(), application.getStudent().getRollNo(), application.getDrive().getJobRole());
        notificationService.sendNotification(application.getDrive().getCompany().getUser(), compMsg, NotificationType.APPLICATION_WITHDRAWN);

        return applicationMapper.toDto(saved);
    }

    @Transactional(readOnly = true)
    public List<ApplicationResponseDto> getDriveApplicants(
            Long driveId, String companyEmail, String branch, Float minCgpa, Float maxCgpa, ApplicationStatus status, String keyword) {
        Drive drive = driveRepository.findById(driveId)
                .orElseThrow(() -> new ResourceNotFoundException("Drive not found with ID: " + driveId));

        if (!drive.getCompany().getUser().getEmail().equalsIgnoreCase(companyEmail)) {
            throw new UnauthorizedOperationException("You can only view applicants for your company's drives.");
        }

        List<Application> applicants = applicationRepository.findByDriveOrderByAppliedOnDesc(drive);

        return applicants.stream()
                .filter(a -> {
                    if (branch != null && !branch.isBlank()) {
                        if (!a.getStudent().getBranch().equalsIgnoreCase(branch.trim())) return false;
                    }
                    if (minCgpa != null && a.getStudent().getCgpa() < minCgpa) {
                        return false;
                    }
                    if (maxCgpa != null && a.getStudent().getCgpa() > maxCgpa) {
                        return false;
                    }
                    if (status != null && a.getStatus() != status) {
                        return false;
                    }
                    if (keyword != null && !keyword.isBlank()) {
                        String kw = keyword.toLowerCase().trim();
                        boolean matches = a.getStudent().getName().toLowerCase().contains(kw)
                                || a.getStudent().getRollNo().toLowerCase().contains(kw)
                                || a.getStudent().getBranch().toLowerCase().contains(kw);
                        if (!matches) return false;
                    }
                    return true;
                })
                .map(applicationMapper::toDto)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public String exportApplicantsCsv(Long driveId, String companyEmail) {
        List<ApplicationResponseDto> applicants = getDriveApplicants(driveId, companyEmail, null, null, null, null, null);

        StringWriter writer = new StringWriter();
        try (CSVPrinter csvPrinter = new CSVPrinter(writer, CSVFormat.DEFAULT.builder()
                .setHeader("Application ID", "Roll Number", "Student Name", "Branch", "Grad Year", "CGPA", "Active Backlogs", "Status", "Applied On", "Resume Path")
                .build())) {

            for (ApplicationResponseDto a : applicants) {
                csvPrinter.printRecord(
                        a.getApplicationId(),
                        a.getRollNo(),
                        a.getStudentName(),
                        a.getBranch(),
                        a.getCgpa(),
                        a.getActiveBacklogs(),
                        a.getStatus(),
                        a.getAppliedOn(),
                        a.getResumePath()
                );
            }
            csvPrinter.flush();
            return writer.toString();
        } catch (Exception e) {
            throw new RuntimeException("Error generating CSV export", e);
        }
    }

    @Transactional
    public ApplicationResponseDto updateApplicationStatus(
            Long applicationId, String companyEmail, ApplicationStatusUpdateRequest request) {
        Application application = applicationRepository.findById(applicationId)
                .orElseThrow(() -> new ResourceNotFoundException("Application not found with ID: " + applicationId));

        if (!application.getDrive().getCompany().getUser().getEmail().equalsIgnoreCase(companyEmail)) {
            throw new UnauthorizedOperationException("You can only update applicant status for your company's drives.");
        }

        Company company = application.getDrive().getCompany();
        stateMachineService.validateAndTransition(
                application,
                request.getToStatus(),
                company.getUser().getUserId(),
                Role.COMPANY,
                request.getComments());

        Application updated = applicationRepository.save(application);

        // Notify Student
        String studentMsg = String.format("Application Update: Your application for %s ('%s') is now in status: %s.%s",
                company.getCompanyName(), application.getDrive().getJobRole(), request.getToStatus(),
                request.getComments() != null ? " Note: " + request.getComments() : "");
        notificationService.sendNotification(application.getStudent().getUser(), studentMsg, NotificationType.STATUS_CHANGED);

        // If SELECTED, also notify Admin per state diagram: "notify student and admin"
        if (request.getToStatus() == ApplicationStatus.SELECTED) {
            String adminMsg = String.format("Candidate Selected: %s selected %s (%s) for '%s'.",
                    company.getCompanyName(), application.getStudent().getName(), application.getStudent().getRollNo(), application.getDrive().getJobRole());
            notificationService.notifyAdmins(adminMsg, NotificationType.STATUS_CHANGED);
        }

        return applicationMapper.toDto(updated);
    }

    @Transactional
    public ApplicationResponseDto recordRoundResult(
            Long applicationId, String companyEmail, RoundResultRequest request) {
        Application application = applicationRepository.findById(applicationId)
                .orElseThrow(() -> new ResourceNotFoundException("Application not found with ID: " + applicationId));

        if (!application.getDrive().getCompany().getUser().getEmail().equalsIgnoreCase(companyEmail)) {
            throw new UnauthorizedOperationException("You can only record round results for your company's applicants.");
        }

        Round round = roundRepository.findById(request.getRoundId())
                .orElseThrow(() -> new ResourceNotFoundException("Round not found with ID: " + request.getRoundId()));

        if (!round.getDrive().getDriveId().equals(application.getDrive().getDriveId())) {
            throw new IllegalArgumentException("Round ID " + request.getRoundId() + " does not belong to Drive ID " + application.getDrive().getDriveId());
        }

        RoundResult roundResult = roundResultRepository.findByApplicationAndRound(application, round)
                .orElseGet(() -> RoundResult.builder()
                        .application(application)
                        .round(round)
                        .build());
        roundResult.setResult(request.getResult());
        roundResultRepository.save(roundResult);

        // If result is FAILED, company may auto reject or student is notified
        String noteMsg = String.format("Round Result: Your result for Round %d (%s) at %s is %s.",
                round.getRoundNo(), round.getRoundName(), application.getDrive().getCompany().getCompanyName(), request.getResult());
        notificationService.sendNotification(application.getStudent().getUser(), noteMsg, NotificationType.STATUS_CHANGED);

        return applicationMapper.toDto(applicationRepository.findById(applicationId).get());
    }

    @Transactional(readOnly = true)
    public List<ApplicationResponseDto> getAllApplicationsForAdmin() {
        return applicationRepository.findAll().stream()
                .map(applicationMapper::toDto)
                .collect(Collectors.toList());
    }
}

