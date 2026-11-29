package com.pmp.service;

import com.pmp.common.exception.ResourceNotFoundException;
import com.pmp.dto.admin.AuditLogDto;
import com.pmp.dto.admin.StudentAcademicUpdateRequest;
import com.pmp.dto.company.CompanyProfileDto;
import com.pmp.dto.student.StudentProfileDto;
import com.pmp.entity.*;
import com.pmp.mapper.CompanyMapper;
import com.pmp.mapper.StudentMapper;
import com.pmp.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AdminService {

    private final CompanyRepository companyRepository;
    private final StudentRepository studentRepository;
    private final UserRepository userRepository;
    private final AuditLogRepository auditLogRepository;
    private final NotificationService notificationService;
    private final CompanyMapper companyMapper;
    private final StudentMapper studentMapper;

    @Transactional(readOnly = true)
    public List<CompanyProfileDto> getPendingCompanies() {
        return companyRepository.findByUserStatus(UserStatus.PENDING_APPROVAL).stream()
                .map(companyMapper::toDto)
                .collect(Collectors.toList());
    }

    @Transactional
    public CompanyProfileDto approveCompany(Long companyId, Long adminUserId) {
        Company company = companyRepository.findById(companyId)
                .orElseThrow(() -> new ResourceNotFoundException("Company not found with ID: " + companyId));

        company.getUser().setStatus(UserStatus.ACTIVE);
        userRepository.save(company.getUser());

        // Audit Log
        auditLogRepository.save(AuditLog.builder()
                .adminUserId(adminUserId)
                .action("APPROVE_COMPANY")
                .entityType("COMPANY")
                .entityId(companyId)
                .comments("Approved company registration for " + company.getCompanyName())
                .build());

        // Notify Company
        notificationService.sendNotification(
                company.getUser(),
                "Your company registration for " + company.getCompanyName() + " has been APPROVED by the TPO. You may now post placement drives.",
                NotificationType.DRIVE_APPROVED);

        return companyMapper.toDto(company);
    }

    @Transactional
    public CompanyProfileDto rejectCompany(Long companyId, Long adminUserId, String reason) {
        Company company = companyRepository.findById(companyId)
                .orElseThrow(() -> new ResourceNotFoundException("Company not found with ID: " + companyId));

        company.getUser().setStatus(UserStatus.REJECTED);
        userRepository.save(company.getUser());

        auditLogRepository.save(AuditLog.builder()
                .adminUserId(adminUserId)
                .action("REJECT_COMPANY")
                .entityType("COMPANY")
                .entityId(companyId)
                .comments(reason != null ? reason : "Rejected company registration")
                .build());

        notificationService.sendNotification(
                company.getUser(),
                "Your company registration for " + company.getCompanyName() + " was REJECTED by the TPO." + (reason != null ? " Reason: " + reason : ""),
                NotificationType.DRIVE_REJECTED);

        return companyMapper.toDto(company);
    }

    @Transactional(readOnly = true)
    public List<StudentProfileDto> getPendingStudents() {
        return studentRepository.findAll().stream()
                .filter(s -> s.getUser() != null && s.getUser().getStatus() == UserStatus.PENDING_VERIFICATION)
                .map(s -> studentMapper.toDto(s, 0))
                .collect(Collectors.toList());
    }

    @Transactional
    public StudentProfileDto verifyStudent(Long studentId, Long adminUserId) {
        Student student = studentRepository.findById(studentId)
                .orElseThrow(() -> new ResourceNotFoundException("Student not found with ID: " + studentId));

        student.getUser().setStatus(UserStatus.ACTIVE);
        userRepository.save(student.getUser());

        auditLogRepository.save(AuditLog.builder()
                .adminUserId(adminUserId)
                .action("VERIFY_STUDENT")
                .entityType("STUDENT")
                .entityId(studentId)
                .comments("Verified student academic credentials for " + student.getName() + " (" + student.getRollNo() + ")")
                .build());

        notificationService.sendNotification(
                student.getUser(),
                "Your student profile and academic credentials have been verified by the TPO. You can now apply to open placement drives!",
                NotificationType.STATUS_CHANGED);

        return studentMapper.toDto(student, 0);
    }

    @Transactional
    public StudentProfileDto rejectStudent(Long studentId, Long adminUserId, String reason) {
        Student student = studentRepository.findById(studentId)
                .orElseThrow(() -> new ResourceNotFoundException("Student not found with ID: " + studentId));

        student.getUser().setStatus(UserStatus.REJECTED);
        userRepository.save(student.getUser());

        auditLogRepository.save(AuditLog.builder()
                .adminUserId(adminUserId)
                .action("REJECT_STUDENT")
                .entityType("STUDENT")
                .entityId(studentId)
                .comments(reason != null ? reason : "Rejected student verification")
                .build());

        return studentMapper.toDto(student, 0);
    }

    @Transactional
    public StudentProfileDto updateStudentAcademicDetails(Long studentId, Long adminUserId, StudentAcademicUpdateRequest request) {
        Student student = studentRepository.findById(studentId)
                .orElseThrow(() -> new ResourceNotFoundException("Student not found with ID: " + studentId));

        student.setBranch(request.getBranch().trim().toUpperCase());
        student.setCgpa(request.getCgpa());
        student.setActiveBacklogs(request.getActiveBacklogs());
        student.setGradYear(request.getGradYear());
        Student updated = studentRepository.save(student);

        auditLogRepository.save(AuditLog.builder()
                .adminUserId(adminUserId)
                .action("UPDATE_STUDENT_ACADEMICS")
                .entityType("STUDENT")
                .entityId(studentId)
                .comments(String.format("Updated academics for %s: Branch=%s, CGPA=%.2f, Backlogs=%d, Grad=%d",
                        student.getRollNo(), student.getBranch(), student.getCgpa(), student.getActiveBacklogs(), student.getGradYear()))
                .build());

        return studentMapper.toDto(updated, 0);
    }

    @Transactional(readOnly = true)
    public List<AuditLogDto> getAuditLogs() {
        return auditLogRepository.findAll().stream()
                .map(this::toDto)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public Page<AuditLogDto> getAuditLogs(Pageable pageable) {
        return auditLogRepository.findAllByOrderByCreatedAtDesc(pageable)
                .map(this::toDto);
    }

    private AuditLogDto toDto(AuditLog log) {
        return AuditLogDto.builder()
                .id(log.getId())
                .adminUserId(log.getAdminUserId())
                .action(log.getAction())
                .entityType(log.getEntityType())
                .entityId(log.getEntityId())
                .comments(log.getComments())
                .createdAt(log.getCreatedAt())
                .build();
    }
}

