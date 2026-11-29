package com.pmp.repository;

import com.pmp.entity.Application;
import com.pmp.entity.OfferStatus;
import com.pmp.entity.Selection;
import com.pmp.entity.Student;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface SelectionRepository extends JpaRepository<Selection, Long> {

    Optional<Selection> findByApplication(Application application);

    Optional<Selection> findByApplication_ApplicationId(Long applicationId);

    @Query("SELECT COUNT(s) FROM Selection s WHERE s.application.student.studentId = :studentId AND s.confirmedByAdmin = true")
    int countConfirmedOffersByStudentId(@Param("studentId") Long studentId);

    @Query("SELECT s FROM Selection s WHERE s.application.student = :student ORDER BY s.createdAt DESC")
    List<Selection> findByStudent(@Param("student") Student student);

    @Query("SELECT s FROM Selection s WHERE s.application.drive.driveId = :driveId")
    List<Selection> findByDriveId(@Param("driveId") Long driveId);

    @Query("SELECT s FROM Selection s WHERE s.confirmedByAdmin = true")
    List<Selection> findAllConfirmedSelections();

    @Query("SELECT COUNT(DISTINCT s.application.student.studentId) FROM Selection s WHERE s.confirmedByAdmin = true")
    long countDistinctPlacedStudents();
}

