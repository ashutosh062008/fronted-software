package com.pmp.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "selections")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Selection {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "selection_id")
    private Long selectionId;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "application_id", referencedColumnName = "application_id", nullable = false, unique = true)
    private Application application;

    @Column(name = "role", nullable = false, length = 100)
    private String role;

    @Column(name = "package", nullable = false, length = 50)
    private String packageOffered; // 'package' is a Java reserved keyword, mapped to column 'package'

    @Column(name = "confirmed_by_admin", nullable = false)
    @Builder.Default
    private boolean confirmedByAdmin = false;

    @Enumerated(EnumType.STRING)
    @Column(name = "offer_status", nullable = false, length = 20)
    private OfferStatus offerStatus;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;
}

