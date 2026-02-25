package com.admission.crm.controller;

import com.admission.crm.entity.Applicant;
import com.admission.crm.service.ApplicantService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/applicants")
public class ApplicantController {

    @Autowired
    private ApplicantService service;

    @PostMapping
    public Applicant createApplicant(@RequestBody Applicant applicant) {
        return service.saveApplicant(applicant);
    }

}
