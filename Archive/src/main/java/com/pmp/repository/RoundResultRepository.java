package com.pmp.repository;

import com.pmp.entity.Application;
import com.pmp.entity.Round;
import com.pmp.entity.RoundResult;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface RoundResultRepository extends JpaRepository<RoundResult, Long> {
    List<RoundResult> findByApplication(Application application);
    Optional<RoundResult> findByApplicationAndRound(Application application, Round round);
}

