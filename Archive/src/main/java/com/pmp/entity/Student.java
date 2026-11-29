package com.pmp.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "students")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Student {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "student_id")
    private Long studentId;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", referencedColumnName = "user_id", nullable = false, unique = true)
    private User user;

    @Column(name = "roll_no", nullable = false, unique = true, length = 50)
    private String rollNo;

    @Column(name = "name", nullable = false, length = 100)
    private String name;

    @Column(name = "branch", nullable = false, length = 50)
    private String branch;

    @Column(name = "grad_year", nullable = false)
    private Integer gradYear;

    @Column(name = "cgpa", nullable = false)
    private Float cgpa;

    @Column(name = "active_backlogs", nullable = false)
    private Integer activeBacklogs;

    @Column(name = "resume_path", length = 255)
    private String resumePath;
}

