package com.admission.crm.dto;

import com.admission.crm.entity.SeatQuota;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.util.List;

/**
 * DTO for quota allocation dashboard statistics
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class QuotaAllocationSummary {
    private int totalIntake;
    private int totalAllocated;
    private int totalRemaining;
    private List<SeatQuota> quotas;

    /**
     * Calculate fill percentage (0.0 to 100.0)
     */
    public double getFillPercentage() {
        if (totalIntake == 0) return 0.0;
        return Math.min(100.0, (totalAllocated * 100.0) / totalIntake);
    }

    /**
     * Check if program is fully admitted
     */
    public boolean isFullyAdmitted() {
        return totalRemaining <= 0;
    }
}
