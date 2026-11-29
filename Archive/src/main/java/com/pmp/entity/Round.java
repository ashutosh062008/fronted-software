package com.pmp.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "rounds")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Round {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "round_id")
    private Long roundId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "drive_id", referencedColumnName = "drive_id", nullable = false)
    private Drive drive;

    @Column(name = "round_no", nullable = false)
    private Integer roundNo;

    @Column(name = "round_name", nullable = false, length = 100)
    private String roundName;
}

