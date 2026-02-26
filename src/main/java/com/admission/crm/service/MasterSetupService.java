package com.admission.crm.service;

import com.admission.crm.entity.*;
import com.admission.crm.repository.*;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.Assert;

@Service
public class MasterSetupService {

    private static final Logger log =
            LoggerFactory.getLogger(MasterSetupService.class);

    private final InstitutionRepository institutionRepo;
    private final CampusRepository campusRepo;
    private final ProgramRepository programRepo;
    private final SeatQuotaRepository quotaRepo;

    public MasterSetupService(InstitutionRepository institutionRepo,
                              CampusRepository campusRepo,
                              ProgramRepository programRepo,
                              SeatQuotaRepository quotaRepo) {

        this.institutionRepo = institutionRepo;
        this.campusRepo = campusRepo;
        this.programRepo = programRepo;
        this.quotaRepo = quotaRepo;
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
    public Program createProgramWithQuotas(Program program,
                                           int kcet,
                                           int comedk,
                                           int mgmt) {

        Assert.notNull(program, "Program cannot be null");

        int intake = program.getTotalIntake();

        int totalQuota = kcet + comedk + mgmt;

        if (totalQuota != intake) {
            throw new RuntimeException(
                    "Quota sum must equal total intake"
            );
        }

        Program savedProgram = programRepo.save(program);

        createQuota(savedProgram, "KCET", kcet);
        createQuota(savedProgram, "COMEDK", comedk);
        createQuota(savedProgram, "MANAGEMENT", mgmt);

        return savedProgram;
    }

    private void createQuota(Program program, String quotaType, int seats) {

        SeatQuota quota = new SeatQuota();

        quota.setProgram(program);
        quota.setQuotaType(quotaType);
        quota.setTotalSeats(seats);
        quota.setAllocatedSeats(0);

        quotaRepo.save(quota);
    }
}