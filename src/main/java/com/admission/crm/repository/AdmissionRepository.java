package com.admission.crm.repository;

import com.admission.crm.entity.Admission;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

@Repository
public interface AdmissionRepository<Admission> extends JpaRepository<Admission, Long> {
    Optional<Admission> findByAdmissionNumber(String admissionNumber);

    @Query("SELECT COUNT(a) FROM Admission a WHERE a.seatQuota.id = :quotaId")
    long countBySeatQuotaId(@Param("quotaId") Long quotaId);

    @Query("SELECT COUNT(a) FROM Admission a WHERE a.confirmed = true")
    long countConfirmedAdmissions();

    @Query("SELECT a FROM Admission a WHERE a.feeStatus = 'PENDING'")
    <Admission>
    List<Admission> findByFeeStatusPending();

    @Query("SELECT a FROM Admission a WHERE a.applicant.documentStatus != 'VERIFIED'")
    <Admission>
    List<Admission> findByPendingDocuments();

    Collection<Object> findByFeeStatus(String pending);

    List<com.admission.crm.entity.Admission> findByDocumentStatus(String pending);

    List<com.admission.crm.entity.Admission> findTop10ByOrderByIdDesc();

    boolean existsByAdmissionNumber(String admissionNumber);
}