package com.mplad.fraud.config;

import com.mplad.fraud.entity.*;
import com.mplad.fraud.repository.*;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.time.LocalDate;

/**
 * Runs once when Spring Boot starts.
 * Seeds default demo users, constituencies, vendors, and sample MPLAD works
 * if the database is empty, so you can log in and test right away!
 */
@Component
public class DataInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final ConstituencyRepository constituencyRepository;
    private final VendorRepository vendorRepository;
    private final MpladWorkRepository workRepository;
    private final AuditAlertRepository alertRepository;
    private final PasswordEncoder passwordEncoder;

    public DataInitializer(UserRepository userRepository,
                           ConstituencyRepository constituencyRepository,
                           VendorRepository vendorRepository,
                           MpladWorkRepository workRepository,
                           AuditAlertRepository alertRepository,
                           PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.constituencyRepository = constituencyRepository;
        this.vendorRepository = vendorRepository;
        this.workRepository = workRepository;
        this.alertRepository = alertRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        // 1. Seed default demo accounts if missing
        if (!userRepository.existsByUsername("auditor")) {
            userRepository.save(new User(
                    "auditor",
                    passwordEncoder.encode("auditor123"),
                    "Chief MPLAD Auditor",
                    "ROLE_AUDITOR"
            ));
        }

        if (!userRepository.existsByUsername("officer")) {
            userRepository.save(new User(
                    "officer",
                    passwordEncoder.encode("officer123"),
                    "District Nodal Officer",
                    "ROLE_OFFICER"
            ));
        }

        // 2. Seed sample constituencies, vendors, and works if works table is empty
        if (workRepository.count() == 0) {
            Constituency pune = constituencyRepository.findByNameIgnoreCase("Pune")
                    .orElseGet(() -> constituencyRepository.save(
                            new Constituency("Pune", "Maharashtra", "Murlidhar Mohol", 50000000.0)));

            Constituency varanasi = constituencyRepository.findByNameIgnoreCase("Varanasi")
                    .orElseGet(() -> constituencyRepository.save(
                            new Constituency("Varanasi", "Uttar Pradesh", "Narendra Modi", 50000000.0)));

            Constituency jaipur = constituencyRepository.findByNameIgnoreCase("Jaipur Rural")
                    .orElseGet(() -> constituencyRepository.save(
                            new Constituency("Jaipur Rural", "Rajasthan", "Rao Rajendra Singh", 50000000.0)));

            Vendor apex = vendorRepository.findByGstNumberIgnoreCase("27AABCA1234F1Z5")
                    .orElseGet(() -> vendorRepository.save(
                            new Vendor("Apex Infra Builders", "27AABCA1234F1Z5", "Maharashtra", false)));

            Vendor ganga = vendorRepository.findByGstNumberIgnoreCase("09AABCG5678K1Z2")
                    .orElseGet(() -> vendorRepository.save(
                            new Vendor("Ganga Civil Works", "09AABCG5678K1Z2", "Uttar Pradesh", false)));

            Vendor rapid = vendorRepository.findByGstNumberIgnoreCase("08AABCR9999M1Z9")
                    .orElseGet(() -> vendorRepository.save(
                            new Vendor("Rapid Road Contractors", "08AABCR9999M1Z9", "Rajasthan", true)));

            MpladWork w1 = createWork("BILL-1001", "Primary School Classroom Block", "Education",
                    1200000.0, 1180000.0, LocalDate.now().minusDays(20), LocalDate.now().minusDays(18),
                    "COMPLETED", pune, apex, false, 0.12, "Normal financial & timeline pattern", false);

            MpladWork w2 = createWork("BILL-1002", "Solar Street Lights Phase 1", "Energy",
                    800000.0, 790000.0, LocalDate.now().minusDays(15), LocalDate.now().minusDays(10),
                    "COMPLETED", varanasi, ganga, false, 0.15, "Normal financial & timeline pattern", false);

            // Anomalous cost spike work
            MpladWork w3 = createWork("BILL-1003", "Village Approach Road Repair", "Roads",
                    1000000.0, 1950000.0, LocalDate.now().minusDays(90), LocalDate.now().minusDays(5),
                    "DELAYED", jaipur, rapid, true, 0.78,
                    "Unusual cost spike (1.95x of allocated budget); Delayed milestone (85 days overdue)", false);

            // Duplicate bill number example
            MpladWork w4 = createWork("BILL-1001", "Duplicate Claim - School Classroom", "Education",
                    1200000.0, 1200000.0, LocalDate.now().minusDays(10), null,
                    "IN_PROGRESS", pune, apex, false, 0.22, "Normal financial & timeline pattern", true);

            workRepository.save(w1);
            workRepository.save(w2);
            workRepository.save(w3);
            workRepository.save(w4);

            alertRepository.save(new AuditAlert(w3, "AI_ANOMALY", "HIGH",
                    "AI Flag (score 0.78): Unusual cost spike (1.95x of allocated budget); Delayed milestone (85 days overdue)"));
            alertRepository.save(new AuditAlert(w4, "DUPLICATE_BILL", "HIGH",
                    "Duplicate bill number detected: BILL-1001 (Duplicate Claim - School Classroom)"));
        }
    }

    private MpladWork createWork(String bill, String title, String category,
                                 double allocated, double spent,
                                 LocalDate expectedEnd, LocalDate actualEnd,
                                 String status, Constituency c, Vendor v,
                                 boolean anomalyFlag, double anomalyScore,
                                 String anomalyReason, boolean duplicateFlag) {
        MpladWork w = new MpladWork();
        w.setBillNumber(bill);
        w.setProjectTitle(title);
        w.setCategory(category);
        w.setAllocatedAmount(allocated);
        w.setActualSpend(spent);
        w.setExpectedEndDate(expectedEnd);
        w.setActualEndDate(actualEnd);
        w.setStatus(status);
        w.setConstituency(c);
        w.setVendor(v);
        w.setAnomalyFlag(anomalyFlag);
        w.setAnomalyScore(anomalyScore);
        w.setAnomalyReason(anomalyReason);
        w.setDuplicateFlag(duplicateFlag);
        w.setUploadedBy("system_seed");
        return w;
    }
}
