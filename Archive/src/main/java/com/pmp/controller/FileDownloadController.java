package com.pmp.controller;

import com.pmp.service.FileStorageService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/files")
@RequiredArgsConstructor
@Tag(name = "File Retrieval", description = "Endpoints for downloading stored resumes and assets")
public class FileDownloadController {

    private final FileStorageService fileStorageService;

    @GetMapping("/resumes")
    @Operation(summary = "Download Resume by Path", description = "Serves a stored PDF resume file.")
    public ResponseEntity<Resource> downloadResume(@RequestParam("path") String filePath) {
        Resource resource = fileStorageService.loadAsResource(filePath);
        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_PDF)
                .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=\"" + resource.getFilename() + "\"")
                .body(resource);
    }
}

