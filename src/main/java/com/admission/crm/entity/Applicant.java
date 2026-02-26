package com.admission.crm.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDate;

@Entity
@Table(name = "applicants")
@Data
public class Applicant {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String firstName;

    @Column(nullable = false)
    private String lastName;

    @Column(unique = true)
    private String email;

    private String phone;

    private String category; // GM, SC, ST, OBC
    private String entryType; // Regular, Lateral
    private String quotaType; // KCET, COMEDK, MANAGEMENT
    private Double qualifyingMarks;
    private String allotmentNumber;

    @Column(nullable = false)
    private String documentStatus = "PENDING"; // PENDING, SUBMITTED, VERIFIED

    private LocalDate appliedDate;

    @OneToOne(mappedBy = "applicant", cascade = CascadeType.ALL)
    private Admission admission;

    public int getFieldCount() {
        return 11;
    }
}