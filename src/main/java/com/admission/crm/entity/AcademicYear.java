package com.admission.crm.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDate;

@Entity
@Table(name = "academic_years")
@Data
public class AcademicYear {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String year; // e.g., "2026"

    private LocalDate startDate;
    private LocalDate endDate;
    private boolean active = true;
}
