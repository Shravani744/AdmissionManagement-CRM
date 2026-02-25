package com.admission.crm.entity;

import com.admission.crm.entity.Applicant;
import jakarta.persistence.*;
import lombok.Data;

@Entity
@Table(name = "document_checklist")
@Data
public class DocumentChecklist {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "applicant_id")
    private Applicant applicant;

    @Column(nullable = false)
    private String documentName; // 10th Marks, 12th Marks, ID Proof, etc.

    @Column(nullable = false)
    private String status = "PENDING"; // PENDING, SUBMITTED, VERIFIED

    private String uploadedPath;
}
