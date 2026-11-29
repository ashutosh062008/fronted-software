package com.pmp.service;

import com.pmp.common.exception.OfferLimitExceededException;
import com.pmp.common.exception.ResourceNotFoundException;
import com.pmp.common.exception.UnauthorizedOperationException;
import com.pmp.dto.admin.ConfirmSelectionsRequest;
import com.pmp.dto.company.FinalSelectionSubmissionRequest;
import com.pmp.dto.student.OfferResponseRequest;
import com.pmp.dto.student.SelectionResponseDto;
import com.pmp.entity.*;
import com.pmp.mapper.SelectionMapper;
import com.pmp.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class SelectionService {

    private final SelectionRepository selectionRepository;
    private final ApplicationRepository applicationRepository;
    private final DriveRepository driveRepository;
    private final StudentRepository studentRepository;
    private final AuditLogRepository auditLogRepository;
    private final NotificationService notificationService;
    private final SelectionMapper selectionMapper;

    @Value("${pmp.placement.max-offers-allowed:1}")
    private int maxOffersAllowed;

    public int getMaxOffersAllowed() {
        return maxOffersAllowed;
    }

    public void setMaxOffersAllowed(int maxOffersAllowed) {
        this.maxOffersAllowed = maxOffersAllowed;
    }

    @Transactional
    public List<SelectionResponseDto> submitFinalList(
            Long driveId, String companyEmail, FinalSelectionSubmissionRequest request) {
        Drive drive = driveRepository.findById(driveId)
                .orElseThrow(() -> new ResourceNotFoundException("Drive not found with ID: " + driveId));

        if (!drive.getCompany().getUser().getEmail().equalsIgnoreCase(companyEmail)) {
            throw new UnauthorizedOperationException("You can only submit final lists for your company's drives.");
        }

        List<Application> candidatesToSelect = new ArrayList<>();

        if (request != null && request.getSelections() != null && !request.getSelections().isEmpty()) {
            for (var item : request.getSelections()) {
                Application app = applicationRepository.findById(item.getApplicationId())
                        .orElseThrow(() -> new ResourceNotFoundException("Application not found with ID: " + item.getApplicationId()));
                if (!app.getDrive().getDriveId().equals(driveId)) {
                    throw new IllegalArgumentException("Application #" + app.getApplicationId() + " does not belong to Drive #" + driveId);
                }
                // Update to SELECTED if not already
                if (app.getStatus() != ApplicationStatus.SELECTED) {
                    app.setStatus(ApplicationStatus.SELECTED);
                    applicationRepository.save(app);
                }

                String role = item.getRole() != null && !item.getRole().isBlank() ? item.getRole().trim() : drive.getJobRole();
                String pkg = item.getPackageOffered() != null && !item.getPackageOffered().isBlank() ? item.getPackageOffered().trim() : drive.getPackageRange();

                saveOrUpdateSelection(app, role, pkg);
                candidatesToSelect.add(app);
            }
        } else {
            // Find all applicants currently in SELECTED status for this drive
            List<Application> selectedApps = applicationRepository.findByDriveAndStatus(drive, ApplicationStatus.SELECTED);
            if (selectedApps.isEmpty()) {
                throw new IllegalArgumentException("No applicants found in SELECTED status for drive #" + driveId + ". Please select candidates first.");
            }
            for (Application app : selectedApps) {
                saveOrUpdateSelection(app, drive.getJobRole(), drive.getPackageRange());
                candidatesToSelect.add(app);
            }
        }

        // Notify Admin of final list submission
        String adminMsg = String.format("Final Selection List Submitted: %s submitted %d candidate selections for '%s'. Please verify and confirm.",
                drive.getCompany().getCompanyName(), candidatesToSelect.size(), drive.getJobRole());
        notificationService.notifyAdmins(adminMsg, NotificationType.SELECTION_CONFIRMED);

        List<Selection> selections = selectionRepository.findByDriveId(driveId);
        return selections.stream().map(selectionMapper::toDto).collect(Collectors.toList());
    }

    private void saveOrUpdateSelection(Application app, String role, String pkg) {
        Selection selection = selectionRepository.findByApplication(app)
                .orElseGet(() -> Selection.builder()
                        .application(app)
                        .confirmedByAdmin(false)
                        .offerStatus(OfferStatus.PENDING)
                        .build());
        selection.setRole(role);
        selection.setPackageOffered(pkg);
        selectionRepository.save(selection);
    }

    @Transactional
    public List<SelectionResponseDto> confirmSelections(
            Long driveId, Long adminUserId, ConfirmSelectionsRequest request) {
        Drive drive = driveRepository.findById(driveId)
                .orElseThrow(() -> new ResourceNotFoundException("Drive not found with ID: " + driveId));

        List<Selection> driveSelections = selectionRepository.findByDriveId(driveId);
        List<Selection> targetSelections = driveSelections.stream()
                .filter(s -> {
                    if (request != null && request.getSelectionIds() != null && !request.getSelectionIds().isEmpty()) {
                        return request.getSelectionIds().contains(s.getSelectionId());
                    }
                    return !s.isConfirmedByAdmin();
                })
                .collect(Collectors.toList());

        if (targetSelections.isEmpty()) {
            throw new IllegalArgumentException("No unconfirmed selections found to confirm for drive #" + driveId);
        }

        List<SelectionResponseDto> confirmedResults = new ArrayList<>();

        for (Selection selection : targetSelections) {
            Student student = selection.getApplication().getStudent();

            // Enforce Offer Limit
            int currentOffers = selectionRepository.countConfirmedOffersByStudentId(student.getStudentId());
            if (currentOffers >= maxOffersAllowed) {
                throw new OfferLimitExceededException(String.format(
                        "Policy Offer Limit Exceeded: Student %s (%s) already holds %d confirmed offer(s). Maximum permitted offers: %d.",
                        student.getName(), student.getRollNo(), currentOffers, maxOffersAllowed));
            }

            selection.setConfirmedByAdmin(true);
            selection.setOfferStatus(OfferStatus.PENDING);
            Selection saved = selectionRepository.save(selection);

            // Audit log
            auditLogRepository.save(AuditLog.builder()
                    .adminUserId(adminUserId)
                    .action("CONFIRM_SELECTION")
                    .entityType("SELECTION")
                    .entityId(saved.getSelectionId())
                    .comments(String.format("Confirmed selection for student %s (%s) by %s.",
                            student.getName(), student.getRollNo(), drive.getCompany().getCompanyName()))
                    .build());

            // Notify Student: Placed status & offer confirmation
            String studentMsg = String.format(
                    "CONGRATULATIONS! Your selection at %s for '%s' (Package: %s) has been officially confirmed by the TPO. You are now marked as PLACED! Please accept or decline the offer.",
                    drive.getCompany().getCompanyName(), saved.getRole(), saved.getPackageOffered());
            notificationService.sendNotification(student.getUser(), studentMsg, NotificationType.SELECTION_CONFIRMED);

            // Notify Company
            String compMsg = String.format("Selection Confirmed: TPO has officially confirmed candidate %s (%s) for '%s'.",
                    student.getName(), student.getRollNo(), saved.getRole());
            notificationService.sendNotification(drive.getCompany().getUser(), compMsg, NotificationType.SELECTION_CONFIRMED);

            confirmedResults.add(selectionMapper.toDto(saved));
        }

        return confirmedResults;
    }

    @Transactional
    public SelectionResponseDto respondToOfferByStudent(
            Long selectionId, String studentEmail, OfferResponseRequest request) {
        Selection selection = selectionRepository.findById(selectionId)
                .orElseThrow(() -> new ResourceNotFoundException("Selection record not found with ID: " + selectionId));

        if (!selection.getApplication().getStudent().getUser().getEmail().equalsIgnoreCase(studentEmail)) {
            throw new UnauthorizedOperationException("You can only respond to your own offers.");
        }

        if (!selection.isConfirmedByAdmin()) {
            throw new UnauthorizedOperationException("Cannot respond to an offer that has not been confirmed by the TPO.");
        }

        selection.setOfferStatus(request.getOfferStatus());
        Selection saved = selectionRepository.save(selection);

        Student student = selection.getApplication().getStudent();
        Drive drive = selection.getApplication().getDrive();

        // Notify Company
        String compMsg = String.format("Offer Response: Candidate %s (%s) has %s your offer for '%s'.",
                student.getName(), student.getRollNo(), request.getOfferStatus(), selection.getRole());
        notificationService.sendNotification(drive.getCompany().getUser(), compMsg, NotificationType.SELECTION_CONFIRMED);

        // Notify Admin
        String adminMsg = String.format("Offer Response: %s (%s) %s offer from %s.",
                student.getName(), student.getRollNo(), request.getOfferStatus(), drive.getCompany().getCompanyName());
        notificationService.notifyAdmins(adminMsg, NotificationType.SELECTION_CONFIRMED);

        return selectionMapper.toDto(saved);
    }

    @Transactional
    public SelectionResponseDto recordOfferResponseByAdmin(
            Long selectionId, Long adminUserId, OfferResponseRequest request) {
        Selection selection = selectionRepository.findById(selectionId)
                .orElseThrow(() -> new ResourceNotFoundException("Selection not found with ID: " + selectionId));

        selection.setOfferStatus(request.getOfferStatus());
        Selection saved = selectionRepository.save(selection);

        auditLogRepository.save(AuditLog.builder()
                .adminUserId(adminUserId)
                .action("RECORD_OFFER_RESPONSE")
                .entityType("SELECTION")
                .entityId(selectionId)
                .comments("Admin recorded candidate response: " + request.getOfferStatus() + (request.getRemarks() != null ? " (" + request.getRemarks() + ")" : ""))
                .build());

        return selectionMapper.toDto(saved);
    }

    @Transactional(readOnly = true)
    public List<SelectionResponseDto> getSelectionsForStudent(String studentEmail) {
        Student student = studentRepository.findAll().stream()
                .filter(s -> s.getUser() != null && s.getUser().getEmail().equalsIgnoreCase(studentEmail))
                .findFirst()
                .orElseThrow(() -> new ResourceNotFoundException("Student not found."));

        return selectionRepository.findByStudent(student).stream()
                .map(selectionMapper::toDto)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<SelectionResponseDto> getSelectionsByDrive(Long driveId) {
        return selectionRepository.findByDriveId(driveId).stream()
                .map(selectionMapper::toDto)
                .collect(Collectors.toList());
    }
}

