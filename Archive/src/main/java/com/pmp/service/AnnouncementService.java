package com.pmp.service;

import com.pmp.dto.admin.AnnouncementCreateRequest;
import com.pmp.dto.admin.AnnouncementDto;
import com.pmp.entity.Announcement;
import com.pmp.entity.NotificationType;
import com.pmp.mapper.AnnouncementMapper;
import com.pmp.repository.AnnouncementRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AnnouncementService {

    private final AnnouncementRepository announcementRepository;
    private final NotificationService notificationService;
    private final AnnouncementMapper announcementMapper;

    @Transactional
    public AnnouncementDto createAnnouncement(AnnouncementCreateRequest request, String postedBy) {
        Announcement announcement = Announcement.builder()
                .title(request.getTitle().trim())
                .message(request.getMessage().trim())
                .postedBy(postedBy)
                .build();
        Announcement saved = announcementRepository.save(announcement);

        // Notify all users per prompt: "announcement -> all users"
        String notifMsg = String.format("Campus Announcement: %s - %s", saved.getTitle(), saved.getMessage());
        notificationService.notifyAllUsers(notifMsg, NotificationType.ANNOUNCEMENT);

        return announcementMapper.toDto(saved);
    }

    @Transactional(readOnly = true)
    public List<AnnouncementDto> getAllAnnouncements() {
        return announcementRepository.findAllByOrderByCreatedAtDesc().stream()
                .map(announcementMapper::toDto)
                .collect(Collectors.toList());
    }
}

