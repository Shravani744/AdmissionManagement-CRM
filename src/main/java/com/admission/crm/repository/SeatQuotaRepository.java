package com.admission.crm.repository;

import com.admission.crm.entity.SeatQuota;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface SeatQuotaRepository extends JpaRepository<SeatQuota, Long> {

    /**
     * Find all quotas for a program
     */
    List<SeatQuota> findByProgramId(Long programId);

    /**
     * Find specific quota by program and type (for validation)
     */
    Optional<SeatQuota> findByProgramIdAndQuotaType(Long programId, String quotaType);

    /**
     * Count total allocated seats for a program (for dashboard)
     */
    @Query("SELECT SUM(sq.allocatedSeats) FROM SeatQuota sq WHERE sq.program.id = :programId")
    Integer sumAllocatedSeatsByProgramId(@Param("programId") Long programId);

    /**
     * Count total intake for a program (for dashboard)
     */
    @Query("SELECT SUM(sq.totalSeats) FROM SeatQuota sq WHERE sq.program.id = :programId")
    Integer sumTotalSeatsByProgramId(@Param("programId") Long programId);
}