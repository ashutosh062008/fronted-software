package com.pmp.service;

import com.pmp.common.exception.UnauthorizedOperationException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.net.MalformedURLException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.Objects;
import java.util.UUID;

@Service
public class FileStorageService {

    private final Path uploadLocation;

    public FileStorageService(@Value("${pmp.upload.dir:./uploads/resumes/}") String uploadDir) {
        this.uploadLocation = Paths.get(uploadDir).toAbsolutePath().normalize();
        try {
            Files.createDirectories(this.uploadLocation);
        } catch (IOException e) {
            throw new RuntimeException("Could not create resume upload directory.", e);
        }
    }

    public String storeResume(MultipartFile file, String rollNo) {
        // Validate presence
        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("Cannot store an empty file.");
        }

        // Validate max size: 2MB (2 * 1024 * 1024 bytes)
        if (file.getSize() > 2 * 1024 * 1024) {
            throw new IllegalArgumentException("Resume file size exceeds maximum limit of 2MB.");
        }

        // Validate extension and MIME type
        String originalFilename = StringUtils.cleanPath(Objects.requireNonNull(file.getOriginalFilename()));
        if (!originalFilename.toLowerCase().endsWith(".pdf")) {
            throw new IllegalArgumentException("Only PDF resume files are accepted.");
        }

        String contentType = file.getContentType();
        if (contentType != null && !contentType.equalsIgnoreCase("application/pdf") && !contentType.equalsIgnoreCase("application/octet-stream")) {
            throw new IllegalArgumentException("Invalid file type: expected PDF document.");
        }

        // Generate sanitized unique filename
        String safeRollNo = rollNo.replaceAll("[^a-zA-Z0-9_-]", "_");
        String uniqueFileName = safeRollNo + "_resume_" + UUID.randomUUID().toString().substring(0, 8) + ".pdf";

        try {
            Path targetLocation = this.uploadLocation.resolve(uniqueFileName);
            Files.copy(file.getInputStream(), targetLocation, StandardCopyOption.REPLACE_EXISTING);
            return targetLocation.toString();
        } catch (IOException ex) {
            throw new RuntimeException("Failed to store resume file: " + originalFilename, ex);
        }
    }

    public Resource loadAsResource(String filePath) {
        try {
            Path path = Paths.get(filePath).normalize();
            Resource resource = new UrlResource(path.toUri());
            if (resource.exists() && resource.isReadable()) {
                return resource;
            } else {
                throw new IllegalArgumentException("File not found or not readable: " + filePath);
            }
        } catch (MalformedURLException e) {
            throw new IllegalArgumentException("Invalid file path: " + filePath, e);
        }
    }
}

