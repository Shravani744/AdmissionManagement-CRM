package com.admission.crm.service;

import com.admission.crm.entity.*;
import com.admission.crm.repository.*;
import com.admission.crm.Exception.QuotaValidationException;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.Assert;

@Service
public class MasterSetupService {

    private static final Logger log =
            LoggerFactory.getLogger(MasterSetupService.class);

    public static final String QUOTA_TYPE_KCET = "KCET";
    public static final String QUOTA_TYPE_COMEDK = "COMEDK";
    public static final String QUOTA_TYPE_MANAGEMENT = "MANAGEMENT";

    private final InstitutionRepository institutionRepo;
    private final CampusRepository campusRepo;
    private final DepartmentRepository departmentRepo;
    private final ProgramRepository programRepo;
    private final SeatQuotaRepository quotaRepo;
    private final QuotaService quotaService;

    public MasterSetupService(InstitutionRepository institutionRepo,
                              CampusRepository campusRepo,
                              DepartmentRepository departmentRepo,
                              ProgramRepository programRepo,
                              SeatQuotaRepository quotaRepo,
                              QuotaService quotaService) {

        this.institutionRepo = institutionRepo;
        this.campusRepo = campusRepo;
        this.departmentRepo = departmentRepo;
        this.programRepo = programRepo;
        this.quotaRepo = quotaRepo;
        this.quotaService = quotaService;
    }

    @Transactional
    public Institution createInstitution(Institution institution) {

        Assert.notNull(institution, "Institution cannot be null");

        log.info("Creating institution: {}", institution.getName());

        return institutionRepo.save(institution);
    }

    @Transactional
    public Campus createCampus(Campus campus) {

        Assert.notNull(campus, "Campus cannot be null");

        log.info("Creating campus: {}", campus.getCampusName());

        return campusRepo.save(campus);
    }

    @Transactional
    public Department createDepartment(Department department) {

        Assert.notNull(department, "Department cannot be null");

        log.info("Creating department: {}", department.getDepartmentName());

        return departmentRepo.save(department);
    }

    @Transactional
    public Program createProgramWithQuotas(Program program,
                                           int kcet,
                                           int comedk,
                                           int mgmt) {

        Assert.notNull(program, "Program cannot be null");

        Integer intake = program.getTotalIntake();

        Assert.isTrue(intake != null && intake > 0,
                "Total intake must be positive");

        Assert.isTrue(kcet >= 0 && comedk >= 0 && mgmt >= 0,
                "Quota values cannot be negative");

        int totalQuota = kcet + comedk + mgmt;

        if (!quotaService.validateQuotaSum(program, kcet, comedk, mgmt)) {

            log.error("Quota validation failed: {} != {}", totalQuota, intake);

            throw new QuotaValidationException(
                    "Quota sum (" + totalQuota +
                            ") must equal total intake (" + intake + ")"
            );
        }

        Program savedProgram = (Program) programRepo.save(program);

        log.info("Program saved: {}", savedProgram.getCode());

        createQuota(savedProgram, QUOTA_TYPE_KCET, kcet);
        createQuota(savedProgram, QUOTA_TYPE_COMEDK, comedk);
        createQuota(savedProgram, QUOTA_TYPE_MANAGEMENT, mgmt);

        log.info("Quotas created for program {}", savedProgram.getCode());

        return savedProgram;
    }

    private void createQuota(Program program, String quotaType, int seats) {

        SeatQuota quota = new SeatQuota();

        quota.setProgram(program);
        quota.setQuotaType(quotaType);
        quota.setTotalSeats(seats);
        quota.setAllocatedSeats(0);

        quotaRepo.save(quota);

        log.debug("Quota created: {} seats for {}", seats, quotaType);
    }
}