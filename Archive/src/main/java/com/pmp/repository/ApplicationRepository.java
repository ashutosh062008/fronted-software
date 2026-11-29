package com.pmp.repository;

import com.pmp.entity.Application;
import com.pmp.entity.ApplicationStatus;
import com.pmp.entity.Drive;
import com.pmp.entity.Student;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ApplicationRepository extends JpaRepository<Application, Long>, JpaSpecificationExecutor<Application> {

    List<Application> findByStudentOrderByAppliedOnDesc(Student student);

    List<Application> findByDriveOrderByAppliedOnDesc(Drive drive);

    Optional<Application> findByStudentAndDrive(Student student, Drive drive);

    boolean existsByStudentAndDrive(Student student, Drive drive);

    List<Application> findByDriveAndStatus(Drive drive, ApplicationStatus status);

    @Query("SELECT COUNT(a) FROM Application a WHERE a.drive.driveId = :driveId")
    long countByDriveId(@Param("driveId") Long driveId);

    @Query("SELECT COUNT(a) FROM Application a WHERE a.status = :status")
    long countByStatus(@Param("status") ApplicationStatus status);
}

