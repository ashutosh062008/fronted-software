package com.pmp.service;

import com.pmp.common.exception.OfferLimitExceededException;
import com.pmp.dto.admin.ConfirmSelectionsRequest;
import com.pmp.dto.student.SelectionResponseDto;
import com.pmp.entity.*;
import com.pmp.mapper.SelectionMapper;
import com.pmp.repository.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class SelectionServiceTest {

    @Mock
    private SelectionRepository selectionRepository;
    @Mock
    private ApplicationRepository applicationRepository;
    @Mock
    private DriveRepository driveRepository;
    @Mock
    private StudentRepository studentRepository;
    @Mock
    private AuditLogRepository auditLogRepository;
    @Mock
    private NotificationService notificationService;

    @Spy
    private SelectionMapper selectionMapper = new SelectionMapper();

    @InjectMocks
    private SelectionService selectionService;

    private Student student;
    private Company company;
    private Drive drive;
    private Application application;
    private Selection selection;

    @BeforeEach
    void setUp() {
        selectionService.setMaxOffersAllowed(1); // Default offer limit N = 1

        User studentUser = User.builder().userId(10L).email("student@pmp.edu").role(Role.STUDENT).status(UserStatus.ACTIVE).build();
        student = Student.builder().studentId(100L).user(studentUser).name("John Doe").rollNo("CS001").branch("CSE").build();

        User companyUser = User.builder().userId(20L).email("company@pmp.edu").role(Role.COMPANY).status(UserStatus.ACTIVE).build();
        company = Company.builder().companyId(200L).user(companyUser).companyName("TechCorp").build();

        drive = Drive.builder().driveId(300L).company(company).jobRole("SDE-1").packageRange("12 LPA").build();

        application = Application.builder().applicationId(400L).student(student).drive(drive).status(ApplicationStatus.SELECTED).build();

        selection = Selection.builder()
                .selectionId(500L)
                .application(application)
                .role("SDE-1")
                .packageOffered("12 LPA")
                .confirmedByAdmin(false)
                .offerStatus(OfferStatus.PENDING)
                .build();
    }

    @Test
    @DisplayName("Admin confirms selection within offer limit (0 existing offers, limit 1)")
    void testConfirmSelectionWithinOfferLimit() {
        when(driveRepository.findById(300L)).thenReturn(Optional.of(drive));
        when(selectionRepository.findByDriveId(300L)).thenReturn(List.of(selection));
        when(selectionRepository.countConfirmedOffersByStudentId(100L)).thenReturn(0);
        when(selectionRepository.save(any(Selection.class))).thenAnswer(invocation -> invocation.getArgument(0));

        List<SelectionResponseDto> result = selectionService.confirmSelections(300L, 1L, null);

        assertNotNull(result);
        assertEquals(1, result.size());
        assertTrue(result.get(0).isConfirmedByAdmin());
        verify(auditLogRepository).save(any(AuditLog.class));
        verify(notificationService, times(2)).sendNotification(any(), anyString(), any());
    }

    @Test
    @DisplayName("Admin confirmation fails when student reaches offer limit (already holds 1 confirmed offer)")
    void testConfirmSelectionExceedingOfferLimitThrowsException() {
        when(driveRepository.findById(300L)).thenReturn(Optional.of(drive));
        when(selectionRepository.findByDriveId(300L)).thenReturn(List.of(selection));
        when(selectionRepository.countConfirmedOffersByStudentId(100L)).thenReturn(1); // Already holds 1 offer

        OfferLimitExceededException ex = assertThrows(OfferLimitExceededException.class, () ->
                selectionService.confirmSelections(300L, 1L, null));

        assertTrue(ex.getMessage().contains("Policy Offer Limit Exceeded"));
        assertTrue(ex.getMessage().contains("Maximum permitted offers: 1"));
        assertFalse(selection.isConfirmedByAdmin());
        verify(selectionRepository, never()).save(any());
    }

    @Test
    @DisplayName("Configurable offer limit allows multiple offers when N is increased (N = 2)")
    void testConfigurableOfferLimitAllowsSecondOfferWhenNIsTwo() {
        selectionService.setMaxOffersAllowed(2); // Institute policy relaxed to 2 offers

        when(driveRepository.findById(300L)).thenReturn(Optional.of(drive));
        when(selectionRepository.findByDriveId(300L)).thenReturn(List.of(selection));
        when(selectionRepository.countConfirmedOffersByStudentId(100L)).thenReturn(1); // 1 existing offer < 2
        when(selectionRepository.save(any(Selection.class))).thenAnswer(invocation -> invocation.getArgument(0));

        List<SelectionResponseDto> result = selectionService.confirmSelections(300L, 1L, null);

        assertNotNull(result);
        assertEquals(1, result.size());
        assertTrue(result.get(0).isConfirmedByAdmin());
    }
}

