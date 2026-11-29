package com.pmp.service;

import com.pmp.common.exception.InvalidStateTransitionException;
import com.pmp.entity.Application;
import com.pmp.entity.ApplicationStatus;
import com.pmp.entity.Role;
import com.pmp.entity.StatusHistory;
import com.pmp.repository.StatusHistoryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Set;

@Service
@RequiredArgsConstructor
public class ApplicationStateMachineService {

    private final StatusHistoryRepository statusHistoryRepository;

    private static final Set<ApplicationStatus> TERMINAL_STATES = Set.of(
            ApplicationStatus.SELECTED,
            ApplicationStatus.REJECTED,
            ApplicationStatus.WITHDRAWN
    );

    public boolean isValidTransition(ApplicationStatus from, ApplicationStatus to, Role actorRole) {
        if (from == null || to == null) {
            return false;
        }

        // Terminal states cannot transition to anything
        if (TERMINAL_STATES.contains(from)) {
            return false;
        }

        // Student actions: can only WITHDRAW from APPLIED or SHORTLISTED
        if (actorRole == Role.STUDENT) {
            return to == ApplicationStatus.WITHDRAWN &&
                    (from == ApplicationStatus.APPLIED || from == ApplicationStatus.SHORTLISTED);
        }

        // Company actions
        if (actorRole == Role.COMPANY) {
            switch (from) {
                case APPLIED:
                    return to == ApplicationStatus.SHORTLISTED || to == ApplicationStatus.REJECTED;
                case SHORTLISTED:
                    return to == ApplicationStatus.INTERVIEW || to == ApplicationStatus.REJECTED;
                case INTERVIEW:
                    return to == ApplicationStatus.SELECTED || to == ApplicationStatus.REJECTED;
                default:
                    return false;
            }
        }

        return false;
    }

    public void validateAndTransition(Application application, ApplicationStatus targetStatus, Long userId, Role actorRole, String comments) {
        ApplicationStatus currentStatus = application.getStatus();

        if (currentStatus == targetStatus) {
            throw new InvalidStateTransitionException(
                    String.format("Application #%d is already in status %s.", application.getApplicationId(), currentStatus));
        }

        if (TERMINAL_STATES.contains(currentStatus)) {
            throw new InvalidStateTransitionException(
                    String.format("Cannot transition application #%d from terminal state %s to %s.",
                            application.getApplicationId(), currentStatus, targetStatus));
        }

        if (actorRole == Role.STUDENT && targetStatus == ApplicationStatus.WITHDRAWN) {
            if (currentStatus != ApplicationStatus.APPLIED && currentStatus != ApplicationStatus.SHORTLISTED) {
                throw new InvalidStateTransitionException(
                        String.format("Withdrawal is not allowed at %s stage. Students may only withdraw before the interview stage (from APPLIED or SHORTLISTED).",
                                currentStatus));
            }
        } else if (!isValidTransition(currentStatus, targetStatus, actorRole)) {
            throw new InvalidStateTransitionException(
                    String.format("Invalid state transition for %s from %s to %s.",
                            actorRole, currentStatus, targetStatus));
        }

        // Apply transition
        application.setStatus(targetStatus);

        // Record Status History
        StatusHistory history = StatusHistory.builder()
                .application(application)
                .fromStatus(currentStatus)
                .toStatus(targetStatus)
                .changedByUserId(userId)
                .comments(comments)
                .build();
        statusHistoryRepository.save(history);
    }
}

