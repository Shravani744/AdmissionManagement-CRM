package com.admission.crm.service;

import com.admission.crm.dto.DashboardStats;
import com.admission.crm.entity.Admission;
import com.admission.crm.entity.Program;
import com.admission.crm.entity.SeatQuota;
import com.admission.crm.repository.*;

import org.springframework.stereotype.Service;

import java.util.*;

@Service
public class DashboardService {

    private final ProgramRepository programRepo;
    private final SeatQuotaRepository quotaRepo;
    private final AdmissionRepository admissionRepo;
    private final ApplicantRepository applicantRepo;

    public DashboardService(ProgramRepository programRepo,
                            SeatQuotaRepository quotaRepo,
                            AdmissionRepository admissionRepo,
                            ApplicantRepository applicantRepo) {
        this.programRepo = programRepo;
        this.quotaRepo = quotaRepo;
        this.admissionRepo = admissionRepo;
        this.applicantRepo = applicantRepo;
    }

    /**
     * Dashboard statistics
     */
    public DashboardStats getDashboardStats() {

        DashboardStats stats = new DashboardStats();

        // Total intake
        List<Program> programs = programRepo.findAll();
        int totalIntake = programs.stream()
                .mapToInt(Program::getTotalIntake)
                .sum();

        stats.setTotalIntake(totalIntake);

        // Total admitted
        long totalAdmitted = admissionRepo.count();
        stats.setTotalAdmitted((int) totalAdmitted);

        // Remaining seats
        stats.setRemainingSeats(totalIntake - (int) totalAdmitted);

        // Fill rate
        if (totalIntake > 0) {
            stats.setFillRate((int) ((totalAdmitted * 100.0) / totalIntake));
        } else {
            stats.setFillRate(0);
        }

        // Pending documents
        stats.setPendingDocs(applicantRepo.findByDocumentStatus("PENDING").size());

        // Pending fees
        stats.setPendingFees(admissionRepo.findByFeeStatus("PENDING").size());

        return stats;
    }

    /**
     * Quota statistics
     */
    public Map<String, Object> getQuotaStats(Long programId) {

        Map<String, Object> stats = new HashMap<>();

        List<SeatQuota> quotas = quotaRepo.findByProgramId(programId);

        for (SeatQuota quota : quotas) {

            Map<String, Integer> quotaData = new HashMap<>();

            quotaData.put("total", quota.getTotalSeats());
            quotaData.put("allocated", quota.getAllocatedSeats());
            quotaData.put("remaining",
                    quota.getTotalSeats() - quota.getAllocatedSeats());

            stats.put(quota.getQuotaType(), quotaData);
        }

        return stats;
    }

    public List<Admission> getPendingFeeList() {
        return (List<Admission>) admissionRepo.findByFeeStatus("PENDING");
    }

    public List<Admission> getPendingDocumentList() {
        return admissionRepo.findByPendingDocuments("PENDING");
    }

    public List<Admission> getRecentAdmissions() {
        return admissionRepo.findTop10ByOrderByIdDesc();
    }
}