package com.admission.crm.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "departments")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Department {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    // ✅ ADD THIS (Very Important)
    @ManyToOne
    @JoinColumn(name = "campus_id", nullable = false)
    private Campus campus;
}