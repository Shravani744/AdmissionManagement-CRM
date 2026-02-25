package com.admission.crm.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDate;

@Entity
@Table(name = "admissions")
@Data
public class Admission {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne
    @JoinColumn(name = "applicant_id", nullable = false, unique = true)
    private Applicant applicant;

    @ManyToOne
    @JoinColumn(name = "seat_quota_id", nullable = false)
    private SeatQuota seatQuota;

    // Admission Number (Unique & Immutable)
    @Column(unique = true, nullable = false, updatable = false)
    private String admissionNumber;

    // Fee Status
    @Column(nullable = false, length = 20)
    private String feeStatus = "PENDING";

    // Confirmed only if fee paid
    @Column(nullable = false)
    private boolean confirmed = false;

    private LocalDate admissionDate;

    private String transactionRef;

    @PrePersist
    public void prePersist() {
        if (admissionDate == null) {
            admissionDate = LocalDate.now();
        }
    }
}