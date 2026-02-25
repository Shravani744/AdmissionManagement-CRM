package com.admission.crm.dto;

import lombok.Data;

@Data
public class AllocationRequest {
    private Long applicantId;
    private Long quotaId;
    private String allotmentNumber;
}