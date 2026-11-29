package com.pmp.repository;

import com.pmp.entity.Drive;
import com.pmp.entity.Round;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface RoundRepository extends JpaRepository<Round, Long> {
    List<Round> findByDriveOrderByRoundNoAsc(Drive drive);
    List<Round> findByDrive_DriveIdOrderByRoundNoAsc(Long driveId);
    Optional<Round> findByDrive_DriveIdAndRoundNo(Long driveId, Integer roundNo);
}

