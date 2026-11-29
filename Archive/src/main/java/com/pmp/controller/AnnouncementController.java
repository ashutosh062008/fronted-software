package com.pmp.controller;

import com.pmp.common.dto.ApiResponse;
import com.pmp.dto.admin.AnnouncementDto;
import com.pmp.service.AnnouncementService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/announcements")
@RequiredArgsConstructor
@Tag(name = "Announcements", description = "Public & User endpoint for reading campus announcements")
public class AnnouncementController {

    private final AnnouncementService announcementService;

    @GetMapping
    @Operation(summary = "Get Campus Announcements", description = "Returns all placement and campus recruitment notices ordered by recent date.")
    public ResponseEntity<ApiResponse<List<AnnouncementDto>>> getAnnouncements() {
        List<AnnouncementDto> list = announcementService.getAllAnnouncements();
        return ResponseEntity.ok(ApiResponse.success(list));
    }
}

