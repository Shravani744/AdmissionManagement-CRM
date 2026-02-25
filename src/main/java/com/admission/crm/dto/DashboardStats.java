package com.admission.crm.dto;

import lombok.Data;

@Data
public class DashboardStats {
    private int totalIntake;
    private int totalAdmitted;
    private int remainingSeats;
    private int fillRate;
    private int pendingDocs;
    private int pendingFees;
}
