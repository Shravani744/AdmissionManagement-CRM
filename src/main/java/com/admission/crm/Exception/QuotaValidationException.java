package com.admission.crm.Exception;

public class QuotaValidationException extends RuntimeException {

    public QuotaValidationException(String message) {
        super(message);
    }

    public QuotaValidationException(String message, Throwable cause) {
        super(message, cause);
    }
}