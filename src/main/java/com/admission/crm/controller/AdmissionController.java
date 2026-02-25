
package com.admission.crm.controller;

import com.admission.crm.entity.Admission;
import com.admission.crm.service.AdmissionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/admissions")
public class AdmissionController {

    @Autowired
    private AdmissionService service;

    @PostMapping("/confirm")
    public Admission confirmAdmission(@RequestBody Admission admission) throws Throwable {
        return service.confirmAdmission(admission.getId());
    }
}