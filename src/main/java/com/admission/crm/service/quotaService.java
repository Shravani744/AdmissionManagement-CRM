package com.admission.crm.service;  // ✅ Service layer package

import com.admission.crm.dto.QuotaAllocationSummary;
import com.admission.crm.entity.Program;
import com.admission.crm.entity.SeatQuota;
import com.admission.crm.Exception.QuotaFullException;
import com.admission.crm.repository.SeatQuotaRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor  // ✅ Lombok: Generates constructor for final fields
@Slf4j  // ✅ Lombok: Generates logger instance 'log'
class QuotaService {

    private final SeatQuotaRepository quotaRepo;  // ✅ Final + constructor injection

    /**
     * PDF Rule #1: Quota seats cannot exceed intake
     * Validates: KCET + COMEDK + Management == Total Intake
     *
     * @param program The program to validate
     * @param kcet KCET quota seats
     * @param comedk COMEDK quota seats
     * @param mgmt Management quota seats
     * @return true if quota sum equals intake, false otherwise
     */
    public boolean validateQuotaSum(Program program, int kcet, int comedk, int mgmt) {
        if (program == null || program.getTotalIntake() == null) {
            log.warn("Cannot validate quota: program or totalIntake is null");
            return false;
        }
        int quotaSum = kcet + comedk + mgmt;
        boolean isValid = quotaSum == program.getTotalIntake();

        if (!isValid) {
            log.warn("Quota validation failed: {} + {} + {} = {} != {}",
                    kcet, comedk, mgmt, quotaSum, program.getTotalIntake());
        }
        return isValid;
    }

    /**
     * PDF Rule #2: No seat allocation if quota full
     * PDF Rule #5: Seat counters update in real time
     *
     * @param quotaId The ID of the quota to allocate from
     * @return Updated SeatQuota entity with incremented allocatedSeats
     * @throws QuotaFullException if quota has no remaining seats or not found
     */
    @Transactional  // ✅ Ensures atomicity: read-check-update-save as one transaction
    public SeatQuota allocateSeat(Long quotaId) throws QuotaFullException {
        if (quotaId == null) {
            log.error("Quota ID cannot be null");
            throw new QuotaFullException("Quota ID cannot be null");
        }

        SeatQuota quota = quotaRepo.findById(quotaId)
                .orElseThrow(() -> {
                    log.error("Quota not found with ID: {}", quotaId);
                    return new QuotaFullException("Quota not found with ID: " + quotaId);
                });

        // ✅ PDF Rule #2: Block if quota is full
        if (quota.isFull()) {
            String errorMsg = String.format("Quota Full: %s (%d/%d seats allocated)",
                    quota.getQuotaType(),
                    quota.getAllocatedSeats(),
                    quota.getTotalSeats());
            log.warn("Allocation blocked: {}", errorMsg);
            throw new QuotaFullException(errorMsg);
        }

        // ✅ PDF Rule #5: Real-time counter update
        quota.incrementAllocatedSeats();  // Uses entity method with validation
        SeatQuota saved = quotaRepo.save(quota);

        log.info("Seat allocated: {} ({}->{}/{})",
                quota.getQuotaType(),
                quota.getAllocatedSeats() - 1,
                quota.getAllocatedSeats(),
                quota.getTotalSeats());

        return saved;
    }

    /**
     * Rollback seat allocation if admission process fails
     * Prevents "ghost" allocated seats when transaction fails
     *
     * @param quotaId The quota ID to decrement
     */
    @Transactional
    public void rollbackSeatAllocation(Long quotaId) {
        if (quotaId == null) {
            log.warn("Cannot rollback: quotaId is null");
            return;
        }

        Optional<SeatQuota> quotaOpt = quotaRepo.findById(quotaId);
        if (quotaOpt.isPresent()) {
            SeatQuota quota = quotaOpt.get();
            if (quota.getAllocatedSeats() != null && quota.getAllocatedSeats() > 0) {
                quota.decrementAllocatedSeats();
                quotaRepo.save(quota);
                log.info("Seat allocation rolled back for quota: {}", quota.getQuotaType());
            }
        } else {
            log.warn("Cannot rollback: quota not found with ID: {}", quotaId);
        }
    }

    /**
     * Get all quotas for a program (for dropdowns, dashboards)
     *
     * @param programId The program ID
     * @return List of SeatQuota entities, or empty list if not found
     */
    public List<SeatQuota> getQuotasByProgram(Long programId) {
        if (programId == null) {
            log.warn("programId is null, returning empty list");
            return List.of();
        }
        return quotaRepo.findByProgramId(programId);
    }

    /**
     * Get quota by ID with null-safe Optional return
     *
     * @param quotaId The quota ID
     * @return Optional containing SeatQuota if found, empty otherwise
     */
    public Optional<SeatQuota> getQuotaById(Long quotaId) {
        if (quotaId == null) {
            return Optional.empty();
        }
        return quotaRepo.findById(quotaId);
    }

    /**
     * Get remaining seats for a quota (null-safe)
     * Used for UI display and pre-allocation checks
     *
     * @param quotaId The quota ID
     * @return Number of remaining seats, or 0 if quota not found
     */
    public int getRemainingSeats(Long quotaId) {
        if (quotaId == null) return 0;

        return quotaRepo.findById(quotaId)
                .map(SeatQuota::getRemainingSeats)
                .orElse(0);
    }

    /**
     * Check if a quota is available for allocation (convenience method)
     *
     * @param quotaId The quota ID
     * @return true if remaining seats > 0, false otherwise
     */
    public boolean isQuotaAvailable(Long quotaId) {
        return getRemainingSeats(quotaId) > 0;
    }

    /**
     * Get allocation summary for dashboard display
     *
     * @param programId The program ID
     * @return QuotaAllocationSummary DTO with stats
     */
    public QuotaAllocationSummary getAllocationSummary(Long programId) {
        if (programId == null) {
            return new QuotaAllocationSummary(0, 0, 0, List.of());
        }

        List<SeatQuota> quotas = getQuotasByProgram(programId);

        int totalIntake = quotas.stream()
                .mapToInt(q -> q.getTotalSeats() != null ? q.getTotalSeats() : 0)
                .sum();

        int totalAllocated = quotas.stream()
                .mapToInt(q -> q.getAllocatedSeats() != null ? q.getAllocatedSeats() : 0)
                .sum();

        int totalRemaining = Math.max(0, totalIntake - totalAllocated);

        return new QuotaAllocationSummary(totalIntake, totalAllocated, totalRemaining, quotas);
    }
}