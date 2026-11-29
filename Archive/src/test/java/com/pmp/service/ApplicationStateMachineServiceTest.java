package com.pmp.service;

import com.pmp.common.exception.InvalidStateTransitionException;
import com.pmp.entity.Application;
import com.pmp.entity.ApplicationStatus;
import com.pmp.entity.Role;
import com.pmp.repository.StatusHistoryRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class ApplicationStateMachineServiceTest {

    @Mock
    private StatusHistoryRepository statusHistoryRepository;

    @InjectMocks
    private ApplicationStateMachineService stateMachineService;

    private Application application;

    @BeforeEach
    void setUp() {
        application = Application.builder()
                .applicationId(101L)
                .status(ApplicationStatus.APPLIED)
                .build();
    }

    @Test
    @DisplayName("Company transitions APPLIED -> SHORTLISTED successfully")
    void testCompanyShortlistsApplicant() {
        stateMachineService.validateAndTransition(
                application, ApplicationStatus.SHORTLISTED, 1L, Role.COMPANY, "Shortlisted based on aptitude score");

        assertEquals(ApplicationStatus.SHORTLISTED, application.getStatus());
        verify(statusHistoryRepository).save(any());
    }

    @Test
    @DisplayName("Company transitions SHORTLISTED -> INTERVIEW successfully")
    void testCompanyAdvancesToInterview() {
        application.setStatus(ApplicationStatus.SHORTLISTED);

        stateMachineService.validateAndTransition(
                application, ApplicationStatus.INTERVIEW, 1L, Role.COMPANY, "Interview scheduled");

        assertEquals(ApplicationStatus.INTERVIEW, application.getStatus());
        verify(statusHistoryRepository).save(any());
    }

    @Test
    @DisplayName("Company transitions INTERVIEW -> SELECTED successfully")
    void testCompanySelectsCandidate() {
        application.setStatus(ApplicationStatus.INTERVIEW);

        stateMachineService.validateAndTransition(
                application, ApplicationStatus.SELECTED, 1L, Role.COMPANY, "Selected for hire");

        assertEquals(ApplicationStatus.SELECTED, application.getStatus());
        verify(statusHistoryRepository).save(any());
    }

    @Test
    @DisplayName("Company can REJECT from APPLIED, SHORTLISTED, or INTERVIEW")
    void testCompanyRejectionFromAllowedStates() {
        // From APPLIED
        stateMachineService.validateAndTransition(
                application, ApplicationStatus.REJECTED, 1L, Role.COMPANY, "Profile not matching");
        assertEquals(ApplicationStatus.REJECTED, application.getStatus());

        // From SHORTLISTED
        application.setStatus(ApplicationStatus.SHORTLISTED);
        stateMachineService.validateAndTransition(
                application, ApplicationStatus.REJECTED, 1L, Role.COMPANY, "Failed round 1");
        assertEquals(ApplicationStatus.REJECTED, application.getStatus());

        // From INTERVIEW
        application.setStatus(ApplicationStatus.INTERVIEW);
        stateMachineService.validateAndTransition(
                application, ApplicationStatus.REJECTED, 1L, Role.COMPANY, "Failed technical interview");
        assertEquals(ApplicationStatus.REJECTED, application.getStatus());
    }

    @Test
    @DisplayName("Student can WITHDRAW from APPLIED stage")
    void testStudentWithdrawsFromApplied() {
        stateMachineService.validateAndTransition(
                application, ApplicationStatus.WITHDRAWN, 2L, Role.STUDENT, "Withdrawn by candidate");

        assertEquals(ApplicationStatus.WITHDRAWN, application.getStatus());
        verify(statusHistoryRepository).save(any());
    }

    @Test
    @DisplayName("Student can WITHDRAW from SHORTLISTED stage")
    void testStudentWithdrawsFromShortlisted() {
        application.setStatus(ApplicationStatus.SHORTLISTED);

        stateMachineService.validateAndTransition(
                application, ApplicationStatus.WITHDRAWN, 2L, Role.STUDENT, "Withdrawn before interview");

        assertEquals(ApplicationStatus.WITHDRAWN, application.getStatus());
        verify(statusHistoryRepository).save(any());
    }

    @Test
    @DisplayName("Student CANNOT withdraw after reaching INTERVIEW stage")
    void testStudentCannotWithdrawFromInterviewStage() {
        application.setStatus(ApplicationStatus.INTERVIEW);

        InvalidStateTransitionException ex = assertThrows(InvalidStateTransitionException.class, () ->
                stateMachineService.validateAndTransition(
                        application, ApplicationStatus.WITHDRAWN, 2L, Role.STUDENT, "Attempt withdrawal"));

        assertTrue(ex.getMessage().contains("Withdrawal is not allowed at INTERVIEW stage"));
        assertEquals(ApplicationStatus.INTERVIEW, application.getStatus());
    }

    @Test
    @DisplayName("Student CANNOT withdraw after being SELECTED")
    void testStudentCannotWithdrawFromSelectedStage() {
        application.setStatus(ApplicationStatus.SELECTED);

        assertThrows(InvalidStateTransitionException.class, () ->
                stateMachineService.validateAndTransition(
                        application, ApplicationStatus.WITHDRAWN, 2L, Role.STUDENT, "Attempt withdrawal"));
    }

    @Test
    @DisplayName("Terminal states (SELECTED, REJECTED, WITHDRAWN) cannot transition further")
    void testTerminalStatesCannotTransition() {
        // SELECTED terminal
        application.setStatus(ApplicationStatus.SELECTED);
        assertThrows(InvalidStateTransitionException.class, () ->
                stateMachineService.validateAndTransition(application, ApplicationStatus.REJECTED, 1L, Role.COMPANY, "test"));

        // REJECTED terminal
        application.setStatus(ApplicationStatus.REJECTED);
        assertThrows(InvalidStateTransitionException.class, () ->
                stateMachineService.validateAndTransition(application, ApplicationStatus.SHORTLISTED, 1L, Role.COMPANY, "test"));

        // WITHDRAWN terminal
        application.setStatus(ApplicationStatus.WITHDRAWN);
        assertThrows(InvalidStateTransitionException.class, () ->
                stateMachineService.validateAndTransition(application, ApplicationStatus.APPLIED, 2L, Role.STUDENT, "test"));
    }

    @Test
    @DisplayName("Illegal skip transition (APPLIED directly to SELECTED) throws InvalidStateTransitionException")
    void testIllegalSkipTransitionThrowsException() {
        assertThrows(InvalidStateTransitionException.class, () ->
                stateMachineService.validateAndTransition(application, ApplicationStatus.SELECTED, 1L, Role.COMPANY, "skip"));
    }

    @Test
    @DisplayName("Unauthorized role action throws InvalidStateTransitionException")
    void testUnauthorizedRoleActionThrowsException() {
        // Student cannot advance own application to SHORTLISTED
        assertThrows(InvalidStateTransitionException.class, () ->
                stateMachineService.validateAndTransition(application, ApplicationStatus.SHORTLISTED, 2L, Role.STUDENT, "self-shortlist"));
    }
}

