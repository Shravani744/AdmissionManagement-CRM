package com.admission.crm.service;

import com.admission.crm.entity.Admission;
import com.admission.crm.entity.Applicant;
import com.admission.crm.entity.SeatQuota;
import com.admission.crm.Exception.AdmissionAlreadyConfirmedException;
import com.admission.crm.Exception.QuotaFullException;
import com.admission.crm.repository.AdmissionRepository;
import com.admission.crm.repository.ApplicantRepository;
import com.admission.crm.utility.AdmissionNumberGenerator;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
public class AdmissionService {

    private final AdmissionRepository admissionRepo;
    private final ApplicantRepository applicantRepo;
    private final QuotaService quotaService;
    private final AdmissionNumberGenerator admissionNumberGenerator;

    public AdmissionService(AdmissionRepository admissionRepo,
                            ApplicantRepository applicantRepo,
                            QuotaService quotaService,
                            AdmissionNumberGenerator admissionNumberGenerator) {

        this.admissionRepo = admissionRepo;
        this.applicantRepo = applicantRepo;
        this.quotaService = quotaService;
        this.admissionNumberGenerator = admissionNumberGenerator;
    }

    /**
     * Allocate seat for applicant
     */
    @Transactional
    public Admission allocateSeat(Long applicantId, Long quotaId, String allotmentNumber)
            throws QuotaFullException {

        Applicant applicant = applicantRepo.findById(applicantId)
                .orElseThrow(() -> new RuntimeException("Applicant not found"));

        // allocate seat from quota
        SeatQuota quota = quotaService.allocateSeat(quotaId);

        Admission admission = new Admission();
        admission.setApplicant(applicant);
        admission.setSeatQuota(quota);
        admission.setFeeStatus("PENDING");
        admission.setConfirmed(false);
        admission.setAdmissionDate(LocalDate.now());
        admission.setTransactionRef(allotmentNumber);

        return (Admission) admissionRepo.save(admission);
    }

    /**
     * Confirm admission
     */
    @Transactional
    public Admission confirmAdmission(Long admissionId) throws Throwable {

        Admission admission = (Admission) admissionRepo.findById(admissionId)
                .orElseThrow(() -> new RuntimeException("Admission not found"));

        if (admission.isConfirmed()) {
            throw new AdmissionAlreadyConfirmedException("Admission already confirmed");
        }

        if (!"PAID".equals(admission.getFeeStatus())) {
            throw new RuntimeException("Cannot confirm admission: Fee not paid");
        }

        // generate admission number
        String admissionNumber = admissionNumberGenerator.generate(admission);

        if (admissionRepo.existsByAdmissionNumber(admissionNumber)) {
            throw new RuntimeException("Admission number already exists");
        }

        admission.setAdmissionNumber(admissionNumber);
        admission.setConfirmed(true);

        return (Admission) admissionRepo.save(admission);
    }

    /**
     * Find admission by admission number
     */
    public Admission findByAdmissionNumber(String number) {
        return (Admission) admissionRepo.findByAdmissionNumber(number).orElse(null);
    }

    /**
     * Get all admissions
     */
    public List<Admission> getAllAdmissions() {
        return admissionRepo.findAll();
    }

    /**
     * Get admissions with pending fees
     */
    public List<Admission> getPendingFeeAdmissions() {
        return (List<Admission>) admissionRepo.findByFeeStatus("PENDING");
    }

    /**
     * Get admissions with pending documents
     */
    public List<Admission> getPendingDocumentAdmissions() {
        return admissionRepo.findByPendingDocuments("PENDING");
    }
}