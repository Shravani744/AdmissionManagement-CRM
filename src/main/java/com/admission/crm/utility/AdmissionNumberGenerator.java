package com.admission.crm.utility;

import com.admission.crm.entity.Admission;
import com.admission.crm.repository.AdmissionRepository;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.time.Year;

/**
 * Admission Number Generator
 * Format: INST/2026/UG/CSE/KCET/0001
 * Must be Unique and Immutable
 */

@Component
public class AdmissionNumberGenerator {

    private final AdmissionRepository admissionRepo;

    @Value("${app.institution.code:INST}")
    private String institutionCode;

    public AdmissionNumberGenerator(AdmissionRepository admissionRepo) {
        this.admissionRepo = admissionRepo;
    }

    public String generate(Admission admission) {

        // Current year
        String year = String.valueOf(Year.now().getValue());

        // Program details
        String courseType = admission.getSeatQuota().getProgram().getCourseType();
        String programCode = admission.getSeatQuota().getProgram().getCode();
        String quotaType = admission.getSeatQuota().getQuotaType();

        // Generate sequence number
        long count = admissionRepo
                .countBySeatQuotaId(admission.getSeatQuota().getId()) + 1;

        String sequence = String.format("%04d", count);

        // Final format
        return institutionCode + "/" +
                year + "/" +
                courseType + "/" +
                programCode + "/" +
                quotaType + "/" +
                sequence;
    }
}