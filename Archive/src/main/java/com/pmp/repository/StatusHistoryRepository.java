package com.pmp.repository;

import com.pmp.entity.Application;
import com.pmp.entity.StatusHistory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface StatusHistoryRepository extends JpaRepository<StatusHistory, Long> {
    List<StatusHistory> findByApplicationOrderByChangedAtAsc(Application application);
}

