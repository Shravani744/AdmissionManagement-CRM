package com.admission.crm.repository;

import com.admission.crm.entity.Applicant;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ApplicantRepository extends JpaRepository<Applicant, Long> {

    Optional<Applicant> findByEmail(String email);

    List<Applicant> findByDocumentStatus(String documentStatus);

    List<Applicant> findByQuotaType(String quotaType);
}