package com.admission.crm.controller;

import com.admission.crm.entity.Admission;
import com.admission.crm.entity.Applicant;
import com.admission.crm.service.AdmissionService;
import com.admission.crm.service.ApplicantService;
import com.admission.crm.service.DashboardService;
import com.admission.crm.service.FeeService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/officer")
@PreAuthorize("hasAnyRole('ADMIN','OFFICER')")
public class OfficerController {

    @Autowired
    private ApplicantService applicantService;

    @Autowired
    private AdmissionService admissionService;

    @Autowired
    private FeeService feeService;

    @Autowired
    private DashboardService dashboardService;

    @GetMapping("/add-applicant")
    public String addApplicant(Model model) {
        model.addAttribute("applicant", new Applicant());
        return "officer/add-applicant";
    }

    @PostMapping("/add-applicant")
    public String saveApplicant(@ModelAttribute Applicant applicant,
                                RedirectAttributes redirectAttributes) {

        applicantService.createApplicant(applicant);
        redirectAttributes.addFlashAttribute("success", "Applicant created successfully!");
        return "redirect:/dashboard";
    }

    @GetMapping("/allocate/{applicantId}")
    public String allocateSeat(@PathVariable Long applicantId, Model model) {

        model.addAttribute("applicantId", applicantId);
        model.addAttribute("applicant", applicantService.findById(applicantId));

        return "officer/allocate-seat";
    }

    @PostMapping("/allocate")
    public String processAllocation(@RequestParam Long applicantId,
                                    @RequestParam Long quotaId,
                                    @RequestParam(required = false) String allotmentNumber,
                                    RedirectAttributes redirectAttributes) {

        try {
            admissionService.allocateSeat(applicantId, quotaId, allotmentNumber);
            redirectAttributes.addFlashAttribute("success", "Seat allocated successfully!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }

        return "redirect:/dashboard";
    }

    @GetMapping("/verify-documents")
    public String verifyDocuments(Model model) {

        model.addAttribute("applicants",
                applicantService.findByDocumentStatus("PENDING"));

        return "officer/verify-documents";
    }

    @PostMapping("/verify-doc/{id}")
    public String verifyDocument(@PathVariable Long id,
                                 RedirectAttributes redirectAttributes) {

        Applicant applicant = applicantService.findById(id);

        if (applicant != null) {
            applicant.setDocumentStatus("VERIFIED");
            applicantService.updateApplicant(id, applicant);
            redirectAttributes.addFlashAttribute("success", "Documents verified!");
        }

        return "redirect:/officer/verify-documents";
    }

    @GetMapping("/update-fee")
    public String updateFee(@RequestParam(required = false) String admNumber,
                            Model model) {

        if (admNumber != null) {
            Admission admission =
                    admissionService.findByAdmissionNumber(admNumber);

            model.addAttribute("admission", admission);
        }

        return "officer/update-fee";
    }

    @PostMapping("/pay-fee/{id}")
    public String payFee(@PathVariable Long id,
                         @RequestParam(required = false) String transactionRef,
                         RedirectAttributes redirectAttributes) throws Throwable {

        feeService.updateFeeStatus(id, transactionRef);

        redirectAttributes.addFlashAttribute("success", "Fee marked as PAID!");

        return "redirect:/dashboard";
    }

    @GetMapping("/confirm-admission/{id}")
    public String confirmAdmission(@PathVariable Long id, Model model) {

        model.addAttribute("admission",
                admissionService.getAllAdmissions()
                        .stream()
                        .filter(a -> a.getId().equals(id))
                        .findFirst()
                        .orElse(null));

        return "officer/confirm-admission";
    }

    @PostMapping("/confirm/{id}")
    public String processConfirmation(@PathVariable Long id,
                                      RedirectAttributes redirectAttributes) {

        try {
            admissionService.confirmAdmission(id);
            redirectAttributes.addFlashAttribute("success", "Admission confirmed!");
        } catch (Throwable e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }

        return "redirect:/dashboard";
    }
}