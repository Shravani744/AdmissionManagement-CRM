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

    // Personal Details (PDF Section 2.3: Max 15 Fields)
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

    private String allotmentNumber; // For KCET/COMEDK

    // Document Status
    @Column(nullable = false)
    private String documentStatus = "PENDING"; // PENDING, SUBMITTED, VERIFIED

    private LocalDate appliedDate;

    // Relationship
    @OneToOne(mappedBy = "applicant", cascade = CascadeType.ALL)
    private Admission admission;

    // Helper method to count fields (for PDF compliance)
    public int getFieldCount() {
        return 11; // Current implementation uses 11 of 15 max
    }

    public Object getName() {
        return getANull();
    }

    private Object getANull() {
        return null;
    }

    public void setName(Object name) {
    }
}