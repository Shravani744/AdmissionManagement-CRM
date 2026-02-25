package com.admission.crm.service;

import com.admission.crm.entity.Admission;
import com.admission.crm.repository.AdmissionRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class feeService {

    private final AdmissionRepository admissionRepo;

    public feeService(AdmissionRepository admissionRepo) {
        this.admissionRepo = admissionRepo;
    }

    private static final String STATUS_PAID = "PAID";

    /**
     * Update Fee Status
     */
    @Transactional
    public Admission updateFeeStatus(Long admissionId, String transactionRef) throws Throwable {

        Admission admission = (Admission) admissionRepo.findById(admissionId)
                .orElseThrow(() -> new RuntimeException("Admission not found with id: " + admissionId));

        admission.setFeeStatus(STATUS_PAID);
        admission.setTransactionRef(transactionRef);

        return (Admission) admissionRepo.save(admission);
    }

    /**
     * Check if Fee is Paid
     */
    public boolean isFeePaid(Long admissionId) {

        Admission admission = (Admission) admissionRepo.findById(admissionId).orElse(null);

        if (admission == null) {
            return false;
        }

        return STATUS_PAID.equals(admission.getFeeStatus());
    }
}