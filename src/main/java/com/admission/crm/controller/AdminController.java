package com.admission.crm.controller;

import com.admission.crm.entity.Institution;
import com.admission.crm.entity.Program;
import com.admission.crm.service.MasterSetupService;
import com.admission.crm.service.DashboardService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin")
@PreAuthorize("hasRole('ADMIN')")
public class AdminController {

    @Autowired
    private MasterSetupService setupService;

    @Autowired
    private DashboardService dashboardService;

    /**
     * Institution Setup Page
     */
    @GetMapping("/setup-institution")
    public String setupInstitution(Model model) {
        model.addAttribute("institution", new Institution());
        return "admin/setup-institution";
    }

    /**
     * Save Institution
     */
    @PostMapping("/setup-institution")
    public String saveInstitution(@ModelAttribute Institution institution,
                                  RedirectAttributes redirectAttributes) {

        setupService.createInstitution(institution);
        redirectAttributes.addFlashAttribute("success",
                "Institution created successfully!");

        return "redirect:/dashboard";
    }

    /**
     * Program Setup Page
     */
    @GetMapping("/setup-program")
    public String setupProgram(Model model) {
        model.addAttribute("program", new Program());
        return "admin/setup-program";
    }

    /**
     * Save Program with Quotas
     */
    @PostMapping("/setup-program")
    public String saveProgram(@ModelAttribute Program program,
                              @RequestParam int kcet,
                              @RequestParam int comedk,
                              @RequestParam int mgmt,
                              RedirectAttributes redirectAttributes) {

        try {
            setupService.createProgramWithQuotas(program, kcet, comedk, mgmt);
            redirectAttributes.addFlashAttribute("success",
                    "Program and quotas created successfully!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }

        return "redirect:/dashboard";
    }

    /**
     * Manage Quotas Page
     */
    @GetMapping("/manage-quotas")
    public String manageQuotas(Model model) {

        model.addAttribute("dashboardStats",
                dashboardService.getDashboardStats());

        return "admin/manage-quotas";
    }
}