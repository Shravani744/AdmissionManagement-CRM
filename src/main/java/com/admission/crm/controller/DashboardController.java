package com.admission.crm.controller;

import com.admission.crm.dto.DashboardStats;
import com.admission.crm.service.DashboardService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class DashboardController {

    @Autowired
    private DashboardService dashboardService;

    @GetMapping("/dashboard")
    public String dashboard(Model model, Authentication auth) {

        DashboardStats stats = dashboardService.getDashboardStats();

        model.addAttribute("stats", stats);

        if (auth != null && auth.getAuthorities() != null) {
            model.addAttribute("role",
                    auth.getAuthorities().iterator().next().getAuthority());
        }

        model.addAttribute("pendingFees", dashboardService.getPendingFeeList());
        model.addAttribute("pendingDocs", dashboardService.getPendingDocumentList());

        return "management/dashboard";
    }
}