package com.admission.crm.repository;

import com.admission.crm.entity.DocumentChecklist;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface DocumentChecklistRepository
        extends JpaRepository<DocumentChecklist, Long> {

    List<DocumentChecklist> findByApplicantId(Long applicantId);

    List<DocumentChecklist> findByStatus(String status);
}