package com.pmp.repository;

import com.pmp.entity.Company;
import com.pmp.entity.Drive;
import com.pmp.entity.DriveApprovalStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface DriveRepository extends JpaRepository<Drive, Long> {

    List<Drive> findByCompany(Company company);

    Page<Drive> findByCompany(Company company, Pageable pageable);

    List<Drive> findByApprovalStatus(DriveApprovalStatus approvalStatus);

    Page<Drive> findByApprovalStatus(DriveApprovalStatus approvalStatus, Pageable pageable);

    @Query("SELECT d FROM Drive d WHERE d.approvalStatus = 'APPROVED' AND d.deadline > :now")
    List<Drive> findActiveApprovedDrives(@Param("now") LocalDateTime now);

    @Query("SELECT d FROM Drive d WHERE d.approvalStatus = 'APPROVED' AND d.deadline > :now")
    Page<Drive> findActiveApprovedDrives(@Param("now") LocalDateTime now, Pageable pageable);

    // Schedule clash check: other approved drives on the same drive date
    @Query("SELECT d FROM Drive d WHERE d.approvalStatus = 'APPROVED' AND d.driveDate = :driveDate AND (:excludeDriveId IS NULL OR d.driveId != :excludeDriveId)")
    List<Drive> findConflictingApprovedDrives(
            @Param("driveDate") LocalDate driveDate,
            @Param("excludeDriveId") Long excludeDriveId);

    // Check drives that recently passed deadline
    @Query("SELECT d FROM Drive d WHERE d.deadline <= :now AND d.approvalStatus = 'APPROVED'")
    List<Drive> findDrivesPastDeadline(@Param("now") LocalDateTime now);
}

