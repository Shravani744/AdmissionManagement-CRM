package com.admission.crm.repository;

import com.admission.crm.entity.Admission;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface AdmissionRepository extends JpaRepository<Admission, Long> {

    // Find by admission number
    Optional<Admission> findByAdmissionNumber(String admissionNumber);

    // Count by seat quota
    @Query("SELECT COUNT(a) FROM Admission a WHERE a.seatQuota.id = :quotaId")
    long countBySeatQuotaId(@Param("quotaId") Long quotaId);

    // Count confirmed admissions
    @Query("SELECT COUNT(a) FROM Admission a WHERE a.confirmed = true")
    long countConfirmedAdmissions();

    // Find pending fee
    @Query("SELECT a FROM Admission a WHERE a.feeStatus = 'PENDING'")
    List<Admission> findByFeeStatusPending();

    // Find pending documents
    @Query("SELECT a FROM Admission a WHERE a.applicant.documentStatus != 'VERIFIED'")
    List<Admission> findByPendingDocuments(String pending);

    // Find by fee status (dynamic)
    List<Admission> findByFeeStatus(String feeStatus);

    // Latest 10 admissions
    List<Admission> findTop10ByOrderByIdDesc();

    // Check admission number exists
    boolean existsByAdmissionNumber(String admissionNumber);

    // ✅ CORRECT: Find admissions by Program ID (through SeatQuota)
    @Query("SELECT a FROM Admission a WHERE a.seatQuota.program.id = :programId")
    List<Admission> findByProgramId(@Param("programId") Long programId);
}