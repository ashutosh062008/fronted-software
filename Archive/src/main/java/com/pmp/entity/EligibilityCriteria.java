package com.pmp.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "eligibility_criteria")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class EligibilityCriteria {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "criteria_id")
    private Long criteriaId;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "drive_id", referencedColumnName = "drive_id", nullable = false, unique = true)
    private Drive drive;

    @Column(name = "allowed_branches", nullable = false, length = 200)
    private String allowedBranches; // comma-separated, e.g. "CSE,ECE,IT"

    @Column(name = "min_cgpa", nullable = false)
    private Float minCgpa;

    @Column(name = "max_backlogs", nullable = false)
    private Integer maxBacklogs;

    @Column(name = "grad_year", nullable = false)
    private Integer gradYear;
}

