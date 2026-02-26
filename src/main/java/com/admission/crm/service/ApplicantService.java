package com.admission.crm.service;

import com.admission.crm.entity.Applicant;
import com.admission.crm.repository.ApplicantRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
public class ApplicantService {

    private final ApplicantRepository applicantRepo;

    public ApplicantService(ApplicantRepository applicantRepo) {
        this.applicantRepo = applicantRepo;
    }

    /**
     * Create Applicant
     */
    @Transactional
    public Applicant createApplicant(Applicant applicant) {
        applicant.setAppliedDate(LocalDate.now());
        applicant.setDocumentStatus("PENDING");
        return applicantRepo.save(applicant);
    }

    /**
     * Update Applicant
     */
    @Transactional
    public Applicant updateApplicant(Long id, Applicant applicant) {

        Applicant existingApplicant = applicantRepo.findById(id)
                .orElseThrow(() -> new RuntimeException("Applicant not found"));

        existingApplicant.setFirstName(applicant.getFirstName());
        existingApplicant.setLastName(applicant.getLastName());
        existingApplicant.setEmail(applicant.getEmail());
        existingApplicant.setPhone(applicant.getPhone());
        existingApplicant.setCategory(applicant.getCategory());
        existingApplicant.setEntryType(applicant.getEntryType());
        existingApplicant.setQuotaType(applicant.getQuotaType());
        existingApplicant.setQualifyingMarks(applicant.getQualifyingMarks());
        existingApplicant.setAllotmentNumber(applicant.getAllotmentNumber());
        existingApplicant.setDocumentStatus(applicant.getDocumentStatus());

        return applicantRepo.save(existingApplicant);
    }

    /**
     * Find Applicant by ID
     */
    public Applicant findById(Long id) {
        return applicantRepo.findById(id).orElse(null);
    }

    /**
     * Get All Applicants
     */
    public List<Applicant> findAll() {
        return applicantRepo.findAll();
    }

    /**
     * Find Applicants by Document Status
     */
    public List<Applicant> findByDocumentStatus(String status) {
        return applicantRepo.findByDocumentStatus(status);
    }

    public Applicant saveApplicant(Applicant applicant) {
        return applicantRepo.save(applicant);
    }
}