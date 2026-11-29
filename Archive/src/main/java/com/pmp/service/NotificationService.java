package com.pmp.service;

import com.pmp.dto.notification.NotificationDto;
import com.pmp.entity.*;
import com.pmp.repository.NotificationRepository;
import com.pmp.repository.StudentRepository;
import com.pmp.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class NotificationService {

    private final NotificationRepository notificationRepository;
    private final UserRepository userRepository;
    private final StudentRepository studentRepository;
    private final EligibilityService eligibilityService;

    @Transactional
    public void sendNotification(User user, String message, NotificationType type) {
        if (user == null) return;
        Notification notification = Notification.builder()
                .user(user)
                .message(message)
                .type(type)
                .isRead(false)
                .build();
        notificationRepository.save(notification);
    }

    @Transactional
    public void notifyAdmins(String message, NotificationType type) {
        List<User> admins = userRepository.findByRoleAndStatus(Role.ADMIN, UserStatus.ACTIVE);
        for (User admin : admins) {
            sendNotification(admin, message, type);
        }
    }

    @Transactional
    public void notifyEligibleStudentsForDrive(Drive drive) {
        if (drive.getEligibilityCriteria() == null) return;
        List<Student> allStudents = studentRepository.findAll();
        for (Student student : allStudents) {
            if (student.getUser() != null && student.getUser().getStatus() == UserStatus.ACTIVE) {
                var eval = eligibilityService.evaluate(student, drive.getEligibilityCriteria());
                if (eval.isEligible()) {
                    String msg = String.format("New Drive Alert: %s has posted a drive for '%s' (Package: %s). Apply before %s.",
                            drive.getCompany().getCompanyName(), drive.getJobRole(), drive.getPackageRange(), drive.getDeadline());
                    sendNotification(student.getUser(), msg, NotificationType.DRIVE_APPROVED);
                }
            }
        }
    }

    @Transactional
    public void notifyAllUsers(String message, NotificationType type) {
        List<User> users = userRepository.findAll();
        for (User user : users) {
            sendNotification(user, message, type);
        }
    }

    @Transactional(readOnly = true)
    public List<NotificationDto> getUserNotifications(User user) {
        return notificationRepository.findByUserOrderBySentAtDesc(user).stream()
                .map(this::toDto)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public Page<NotificationDto> getUserNotifications(User user, Pageable pageable) {
        return notificationRepository.findByUserOrderBySentAtDesc(user, pageable)
                .map(this::toDto);
    }

    @Transactional
    public void markAsRead(Long notificationId, User user) {
        notificationRepository.findById(notificationId).ifPresent(n -> {
            if (n.getUser().getUserId().equals(user.getUserId())) {
                n.setRead(true);
                notificationRepository.save(n);
            }
        });
    }

    @Transactional(readOnly = true)
    public long getUnreadCount(User user) {
        return notificationRepository.countByUserAndIsReadFalse(user);
    }

    public NotificationDto toDto(Notification notification) {
        return NotificationDto.builder()
                .notificationId(notification.getNotificationId())
                .userId(notification.getUser().getUserId())
                .message(notification.getMessage())
                .type(notification.getType())
                .sentAt(notification.getSentAt())
                .isRead(notification.isRead())
                .build();
    }
}

