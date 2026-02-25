package com.admission.crm.Exception;

import com.admission.crm.Exception.QuotaValidationException;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

@ControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(QuotaValidationException.class)
    public String handleQuotaValidation(QuotaValidationException ex, Model model) {

        model.addAttribute("error", ex.getMessage());

        return "error/500";
    }

    @ExceptionHandler(Exception.class)
    public String handleGeneral(Exception ex, Model model) {

        model.addAttribute("error", ex.getMessage());

        return "error/500";
    }
}