package com.pmp.repository;

import com.pmp.entity.Student;
import com.pmp.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface StudentRepository extends JpaRepository<Student, Long>, JpaSpecificationExecutor<Student> {
    Optional<Student> findByUser(User user);
    Optional<Student> findByUser_UserId(Long userId);
    Optional<Student> findByRollNo(String rollNo);
    boolean existsByRollNo(String rollNo);
}

