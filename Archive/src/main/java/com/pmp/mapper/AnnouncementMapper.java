package com.pmp.mapper;

import com.pmp.dto.admin.AnnouncementDto;
import com.pmp.entity.Announcement;
import org.springframework.stereotype.Component;

@Component
public class AnnouncementMapper {

    public AnnouncementDto toDto(Announcement announcement) {
        if (announcement == null) return null;
        return AnnouncementDto.builder()
                .id(announcement.getId())
                .title(announcement.getTitle())
                .message(announcement.getMessage())
                .postedBy(announcement.getPostedBy())
                .createdAt(announcement.getCreatedAt())
                .build();
    }
}

