package com.pmp.repository;

import com.pmp.entity.Notification;
import com.pmp.entity.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface NotificationRepository extends JpaRepository<Notification, Long> {
    List<Notification> findByUserOrderBySentAtDesc(User user);
    Page<Notification> findByUserOrderBySentAtDesc(User user, Pageable pageable);
    long countByUserAndIsReadFalse(User user);
}

