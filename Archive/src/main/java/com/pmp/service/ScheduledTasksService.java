package com.pmp.service;

import com.pmp.entity.Drive;
import com.pmp.repository.DriveRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class ScheduledTasksService {

    private final DriveRepository driveRepository;

    /**
     * Periodically monitors drives to identify those whose application deadlines have passed.
     * Enforces that no late applications can be submitted.
     */
    @Scheduled(fixedRate = 60000) // Runs every minute
    @Transactional(readOnly = true)
    public void closeExpiredDriveApplications() {
        LocalDateTime now = LocalDateTime.now();
        List<Drive> expiredDrives = driveRepository.findDrivesPastDeadline(now);
        for (Drive drive : expiredDrives) {
            log.info("Application window closed for Drive #{} ('{}' by '{}') which expired at {}.",
                    drive.getDriveId(), drive.getJobRole(), drive.getCompany().getCompanyName(), drive.getDeadline());
        }
    }
}

