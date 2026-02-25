package com.admission.crm.repository;

import com.admission.crm.entity.AcademicYear;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.Optional;

@Repository
public interface AcademicYearRepository<AcademicYear> extends JpaRepository<AcademicYear, Long> {
    <AcademicYear> Optional<AcademicYear> findByYear(String year);
    <AcademicYear> Optional<AcademicYear> findByActiveTrue();
}
