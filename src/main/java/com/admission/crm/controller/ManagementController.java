package com.admission.crm.controller;

import com.admission.crm.dto.DashboardStats;
import com.admission.crm.entity.Admission;
import com.admission.crm.service.DashboardService;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import java.util.List;

@Controller
@RequestMapping("/management")
@PreAuthorize("hasAnyRole('ADMIN','OFFICER','MANAGEMENT')")
public class ManagementController {

    private final DashboardService dashboardService;

    public ManagementController(DashboardService dashboardService) {
        this.dashboardService = dashboardService;
    }

    @GetMapping("/dashboard")
    public String dashboard(Model model) {

        DashboardStats stats = dashboardService.getDashboardStats();

        List<Admission> pendingFees = dashboardService.getPendingFeeList();
        List<Admission> pendingDocs = dashboardService.getPendingDocumentList();
        List<Admission> recentAdmissions = dashboardService.getRecentAdmissions();

        model.addAttribute("stats", stats);
        model.addAttribute("pendingFees", pendingFees);
        model.addAttribute("pendingDocs", pendingDocs);
        model.addAttribute("recentAdmissions", recentAdmissions);

        return "management/dashboard";
    }
}