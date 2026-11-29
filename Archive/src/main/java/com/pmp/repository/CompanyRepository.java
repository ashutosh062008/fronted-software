package com.pmp.repository;

import com.pmp.entity.Company;
import com.pmp.entity.User;
import com.pmp.entity.UserStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CompanyRepository extends JpaRepository<Company, Long> {
    Optional<Company> findByUser(User user);
    Optional<Company> findByUser_UserId(Long userId);

    @Query("SELECT c FROM Company c WHERE c.user.status = :status")
    List<Company> findByUserStatus(UserStatus status);
}

