package com.admission.crm.config;  // ✅ Ensure package matches your project

import com.admission.crm.entity.Program;
import com.admission.crm.entity.SeatQuota;
import com.admission.crm.entity.User;
import com.admission.crm.repository.ProgramRepository;
import com.admission.crm.repository.SeatQuotaRepository;
import com.admission.crm.repository.UserRepository;

import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Component
@RequiredArgsConstructor  // ✅ Lombok: Generates constructor for final fields
@Slf4j  // ✅ Lombok: Generates logger
public class DataInitializer implements CommandLineRunner {

    private final UserRepository userRepo;
    private final ProgramRepository programRepo;
    private final SeatQuotaRepository quotaRepo;
    private final PasswordEncoder passwordEncoder;

    /**
     * PDF Section 2.1 & 2.2: Initialize master data on startup
     * Creates default users and sample program with quotas
     */
    @Override
    @Transactional  // ✅ Ensures all operations succeed or rollback together
    public void run(String... args) {
        log.info("🚀 Initializing application data...");

        try {
            initializeUsers();
            initializePrograms();
            log.info("✅ Data initialization completed successfully");
        } catch (Exception e) {
            log.error("❌ Data initialization failed: {}", e.getMessage(), e);
            // Don't throw - let app start even if seed data fails
        }
    }

    /**
     * Create default users for testing (PDF Section 3: User Roles)
     */
    private void initializeUsers() {
        createUserIfNotExists("admin", "Admin User", "admin@eduadmit.com", "ROLE_ADMIN");
        createUserIfNotExists("officer", "Admission Officer", "officer@eduadmit.com", "ROLE_OFFICER");
        createUserIfNotExists("management", "Management User", "mgmt@eduadmit.com", "ROLE_MANAGEMENT");
    }

    /**
     * Create sample program with quotas (PDF Section 2.2: Seat Matrix)
     * PDF Rule #1: Quota sum must equal intake
     */
    private void initializePrograms() {
        // Only seed if no programs exist (prevents duplicates on restart)
        if (programRepo.count() > 0) {
            log.info("⏭️ Programs already exist, skipping seed data");
            return;
        }

        log.info("📚 Creating sample program: Computer Science (CSE)");

        Program program = new Program();
        program.setName("Computer Science and Engineering");
        program.setCode("CSE");
        program.setCourseType("UG");
        program.setEntryType("Regular");
        program.setTotalIntake(100);  // Total intake

        Program savedProgram = (Program) programRepo.save(program);
        log.info("✓ Program saved: {} (Intake: {})", program.getCode(), program.getTotalIntake());

        // Create quotas - MUST sum to intake (PDF Rule #1)
        int kcetSeats = 50;
        int comedkSeats = 30;
        int mgmtSeats = 20;
        int quotaSum = kcetSeats + comedkSeats + mgmtSeats;

        // Validate Rule #1 before saving
        if (quotaSum != program.getTotalIntake()) {
            throw new IllegalStateException(
                    String.format("Quota validation failed: %d != %d (intake)",
                            quotaSum, program.getTotalIntake())
            );
        }

        createQuotaIfNotExists(savedProgram, "KCET", kcetSeats);
        createQuotaIfNotExists(savedProgram, "COMEDK", comedkSeats);
        createQuotaIfNotExists(savedProgram, "MANAGEMENT", mgmtSeats);

        log.info("✓ Quotas created: KCET={}, COMEDK={}, MGMT={}",
                kcetSeats, comedkSeats, mgmtSeats);
    }

    /**
     * Create user only if username doesn't exist (idempotent)
     */
    private void createUserIfNotExists(String username, String fullName,
                                       String email, String role) {
        if (userRepo.findByUsername(username).isPresent()) {
            log.debug("User '{}' already exists, skipping", username);
            return;
        }

        if (userRepo.findByEmail(email).isPresent()) {
            log.warn("Email '{}' already registered, skipping user '{}'", email, username);
            return;
        }

        User user = new User();
        user.setUsername(username);
        user.setPassword(passwordEncoder.encode("123"));  // Default password
        user.setFullName(fullName);
        user.setEmail(email);
        user.setPhone("9999999999");
        user.setRole(role);
        user.setEnabled(true);

        userRepo.save(user);
        log.info("✓ User created: {} ({})", username, role);
    }

    /**
     * Create quota only if it doesn't exist (idempotent)
     * PDF Rule #1: Validates quota sum equals intake
     */
    private void createQuotaIfNotExists(Program program, String quotaType, int seats) {
        // Check if quota already exists for this program+type
        if (quotaRepo.findByProgramIdAndQuotaType(program.getId(), quotaType).isPresent()) {
            log.debug("Quota '{}' already exists for program {}, skipping",
                    quotaType, program.getCode());
            return;
        }

        SeatQuota quota = new SeatQuota();
        quota.setProgram(program);
        quota.setQuotaType(quotaType);
        quota.setTotalSeats(seats);
        quota.setAllocatedSeats(0);  // Start with 0 allocated

        quotaRepo.save(quota);
        log.debug("✓ Quota created: {} ({}/{})", quotaType, 0, seats);
    }

    // ==================== Utility Methods for Testing ====================

    /**
     * Get default admin credentials for testing
     */
    public static TestCredentials getAdminCredentials() {
        return new TestCredentials("admin", "123", "ROLE_ADMIN");
    }

    /**
     * Get default officer credentials for testing
     */
    public static TestCredentials getOfficerCredentials() {
        return new TestCredentials("officer", "123", "ROLE_OFFICER");
    }

    /**
     * Get default management credentials for testing
     */
    public static TestCredentials getManagementCredentials() {
        return new TestCredentials("management", "123", "ROLE_MANAGEMENT");
    }

    /**
     * Simple DTO for test credentials
     */
    public record TestCredentials(String username, String password, String role) {}
}