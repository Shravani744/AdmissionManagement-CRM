package com.admission.crm.dto;

import lombok.Data;
import java.time.LocalDate;

@Data
public class ApplicantForm {
    private String firstName;
    private String lastName;
    private String email;
    private String phone;
    private String category;
    private String entryType;
    private String quotaType;
    private Double qualifyingMarks;
    private String allotmentNumber;
    private String documentStatus;
    private LocalDate appliedDate;
}
