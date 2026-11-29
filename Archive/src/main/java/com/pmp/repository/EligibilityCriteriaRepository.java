package com.pmp.repository;

import com.pmp.entity.Drive;
import com.pmp.entity.EligibilityCriteria;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface EligibilityCriteriaRepository extends JpaRepository<EligibilityCriteria, Long> {
    Optional<EligibilityCriteria> findByDrive(Drive drive);
    Optional<EligibilityCriteria> findByDrive_DriveId(Long driveId);
}

