package com.admission.crm.utility;

import com.admission.crm.entity.Program;
import com.admission.crm.entity.SeatQuota;
import java.util.List;

public class ValidationUtils {

    /**
     * Rule: Quota seats cannot exceed intake
     */
    public static boolean validateQuotaIntake(Program program, List<SeatQuota> quotas) {

        int quotaSum = quotas.stream()
                .mapToInt(SeatQuota::getTotalSeats)
                .sum();

        return quotaSum <= program.getIntake();
    }

    /**
     * Validate phone number (10 digits)
     */
    public static boolean isValidPhone(String phone) {
        return phone != null && phone.matches("[0-9]{10}");
    }

    /**
     * Validate email format
     */
    public static boolean isValidEmail(String email) {
        return email != null && email.matches("^[A-Za-z0-9+_.-]+@(.+)$");
    }
}