package com.pmp.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(
        name = "round_results",
        uniqueConstraints = @UniqueConstraint(
                name = "uk_application_round",
                columnNames = {"application_id", "round_id"}
        )
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RoundResult {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "result_id")
    private Long resultId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "application_id", referencedColumnName = "application_id", nullable = false)
    private Application application;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "round_id", referencedColumnName = "round_id", nullable = false)
    private Round round;

    @Enumerated(EnumType.STRING)
    @Column(name = "result", nullable = false, length = 20)
    private RoundResultStatus result;
}

