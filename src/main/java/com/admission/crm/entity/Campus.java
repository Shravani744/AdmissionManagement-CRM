package com.admission.crm.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "campuses")   // ✅ Always define table name
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Campus {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String campusName;

    // ✅ Relationship with Institution
    @ManyToOne
    @JoinColumn(name = "institution_id", nullable = false)
    private Institution institution;
}