package com.admission.crm.Exception;

/**
 * Custom exception for quota allocation violations
 *
 * PDF Rule #2: No seat allocation if quota full
 * Thrown when attempting to allocate a seat from a full quota
 */
public class QuotaFullException extends Exception {

    public QuotaFullException(String message) {
        super(message);
    }

    public QuotaFullException(String message, Throwable cause) {
        super(message, cause);
    }
}
