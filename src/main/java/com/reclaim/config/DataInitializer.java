package com.reclaim.config;

import com.reclaim.dto.RepairCreateDto;
import com.reclaim.dto.RepairPartDto;
import com.reclaim.model.*;
import com.reclaim.repository.*;
import com.reclaim.service.*;
import com.reclaim.util.HashUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Component
public class DataInitializer implements CommandLineRunner {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private WarrantyRepository warrantyRepository;

    @Autowired
    private LifecyclePartnerRepository partnerRepository;

    @Autowired
    private RepairRepository repairRepository;

    @Autowired
    private DisputeRepository disputeRepository;

    @Autowired
    private LifecycleRequestRepository lifecycleRequestRepository;

    @Autowired
    private LifecycleEventRepository lifecycleEventRepository;

    @Autowired
    private RecoveredComponentRepository recoveredComponentRepository;

    @Autowired
    private CertificateRepository certificateRepository;

    @Autowired
    private LedgerEntryRepository ledgerEntryRepository;

    @Autowired
    private LedgerService ledgerService;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) throws Exception {
        if (userRepository.count() > 0 && productRepository.count() > 0) {
            System.out.println("ReClaim: Existing demo data found in MySQL. Skipping seed.");
            return;
        }

        System.out.println("ReClaim: Seeding realistic demo data and SHA-256 Hash Ledgers...");
        seedAllData();
        System.out.println("ReClaim: Seeding completed successfully!");
    }

    public void seedAllData() {
        // 1. Seed Users
        String encodedPass = passwordEncoder.encode("password123");

        User admin = userRepository.save(new User("Elena Rostova (Lead Auditor)", "admin@reclaim.org", encodedPass, "ADMIN", "ACTIVE"));
        User customerAlex = userRepository.save(new User("Alex Johnson", "alex.j@gmail.com", encodedPass, "CUSTOMER", "ACTIVE"));
        User customerSarah = userRepository.save(new User("Sarah Miller", "sarah.m@gmail.com", encodedPass, "CUSTOMER", "ACTIVE"));
        User repairCentre = userRepository.save(new User("Apex Care Authorized Service", "apex@repairs.com", encodedPass, "REPAIR_CENTRE", "ACTIVE"));
        User partnerRecycler = userRepository.save(new User("EcoCycle Materials Rep", "ecocycle@partner.org", encodedPass, "LIFECYCLE_PARTNER", "ACTIVE"));

        // 2. Seed Lifecycle Partners
        LifecyclePartner p1 = partnerRepository.save(new LifecyclePartner(
                "EcoCycle Materials & E-Waste Solutions",
                "EWASTE_RECYCLER",
                "R2v3-CERT-94812",
                "+91 80 4122 9001",
                "operations@ecocycle.org",
                "Plot 44, Electronic City Phase 1, Bangalore, Karnataka",
                "Certified R2v3 and e-Stewards electronics processor with 99.4% landfill diversion rate."
        ));

        LifecyclePartner p2 = partnerRepository.save(new LifecyclePartner(
                "EduTech Foundation for Rural Schools",
                "NGO",
                "NGO-FED-KAR-2021-88",
                "+91 80 2234 5510",
                "donations@edutechschools.org",
                "12 Cross, Malleshwaram, Bangalore, Karnataka",
                "Refurbishes working educational laptops and tablets for underfunded primary schools."
        ));

        LifecyclePartner p3 = partnerRepository.save(new LifecyclePartner(
                "Apex Certified Refurbishers Hub",
                "REFURBISHER",
                "CIRC-REFURB-IND-77",
                "+91 80 6711 0022",
                "refurb@apexcare.com",
                "Indiranagar 100ft Road, Bangalore, Karnataka",
                "Certified second-life restoration center with 120-point diagnostic quality testing."
        ));

        LifecyclePartner p4 = partnerRepository.save(new LifecyclePartner(
                "TerraCycle EPR Take-Back Alliance",
                "MANUFACTURER_TAKEBACK",
                "CPCB-EPR-AUTH-2024-912",
                "+91 11 4055 7700",
                "epr@terracycle-alliance.in",
                "Aerocity, New Delhi",
                "Government authorized Extended Producer Responsibility collective take-back framework."
        ));

        // 3. Product 1: MacBook Pro 16" M3 Max (Owned by Alex, with 1 confirmed repair and active warranty)
        Product macbook = new Product();
        macbook.setProductName("Apple MacBook Pro 16\" M3 Max");
        macbook.setBrand("Apple");
        macbook.setModel("MacBook Pro 16-inch (Late 2023)");
        macbook.setCategory("Laptop");
        macbook.setSerialNumber("C02G8901MD6R");
        macbook.setOwner(customerAlex);
        macbook.setQrToken("REC-MBP-9011");
        macbook.setLifecycleStatus("REPAIRED");
        macbook.setPurchaseDate(LocalDate.now().minusMonths(4));
        macbook.setInvoiceRef("INV-APL-2024-99812");
        macbook.setImageUrl("https://images.unsplash.com/photo-1517336714731-489689fd1ca8?auto=format&fit=crop&w=600&q=80");
        macbook = productRepository.save(macbook);

        Warranty w1 = new Warranty();
        w1.setProduct(macbook);
        w1.setPurchaseDate(macbook.getPurchaseDate());
        w1.setDurationMonths(24);
        w1.setExpiryDate(macbook.getPurchaseDate().plusMonths(24));
        w1.setStatus("ACTIVE");
        w1.setCoverageDetails("AppleCare+ Comprehensive Extended Coverage (Accidental damage & battery service included)");
        warrantyRepository.save(w1);

        // Ledger Block 0: Registration
        ledgerService.appendEntry(macbook, "REGISTRATION", "GENESIS",
                "{\"event\":\"PRODUCT_REGISTRATION\",\"serial\":\"C02G8901MD6R\",\"model\":\"MacBook Pro 16\",\"owner\":\"Alex Johnson\",\"purchase\":\"" + macbook.getPurchaseDate() + "\",\"warrantyExpiry\":\"" + w1.getExpiryDate() + "\"}",
                "APPLE_OFFICIAL_REGISTRAR");

        // Repair 1 for MacBook
        Repair r1 = new Repair();
        r1.setProduct(macbook);
        r1.setRepairCentre(repairCentre);
        r1.setIssue("Liquid splash on trackpad causing unresponsive haptic feedback and battery drain.");
        r1.setDiagnosis("Force Touch trackpad daughterboard corroded; cells inspected and safe.");
        r1.setAction("Ultrasonic cleaning performed; trackpad replaced with genuine OEM module; thermal paste renewed.");
        r1.setRepairDate(LocalDate.now().minusWeeks(2));
        r1.setStatus("CONFIRMED");
        r1.setTechnicianName("Kavya Sharma (ACMT #9021)");
        r1.setCost(new BigDecimal("14500.00"));
        r1.setEvidenceRef("EVID-REP-MBP-4410");

        RepairPart p1_part = new RepairPart("OEM Force Touch Trackpad Module", "APL-TP-99281-A", "NEW_OEM", new BigDecimal("12000.00"));
        r1.addPart(p1_part);
        r1 = repairRepository.save(r1);

        // Ledger Block 1: Repair Logged
        ledgerService.appendEntry(macbook, "REPAIR_LOGGED", r1.getId().toString(),
                "{\"event\":\"REPAIR_LOGGED\",\"repairId\":" + r1.getId() + ",\"action\":\"Replaced Trackpad\",\"part\":\"APL-TP-99281-A\",\"cost\":14500.00}",
                repairCentre.getName());

        // Ledger Block 2: Repair Confirmed by Customer
        ledgerService.appendEntry(macbook, "REPAIR_CONFIRMED", r1.getId().toString(),
                "{\"event\":\"REPAIR_CONFIRMED\",\"repairId\":" + r1.getId() + ",\"customer\":\"Alex Johnson\",\"status\":\"APPROVED_INSPECTION_PASSED\"}",
                customerAlex.getName());

        // 4. Product 2: ThinkPad X1 Carbon Gen 11 (Owned by Sarah, with a DISPUTED repair!)
        Product thinkpad = new Product();
        thinkpad.setProductName("Lenovo ThinkPad X1 Carbon Gen 11");
        thinkpad.setBrand("Lenovo");
        thinkpad.setModel("ThinkPad X1 Carbon (Intel i7 13th Gen, 32GB RAM)");
        thinkpad.setCategory("Laptop");
        thinkpad.setSerialNumber("PF4892K1");
        thinkpad.setOwner(customerSarah);
        thinkpad.setQrToken("REC-TP-4892");
        thinkpad.setLifecycleStatus("DISPUTED");
        thinkpad.setPurchaseDate(LocalDate.now().minusMonths(14));
        thinkpad.setInvoiceRef("INV-LEN-2023-44102");
        thinkpad.setImageUrl("https://images.unsplash.com/photo-1588872657578-7efd1f1555ed?auto=format&fit=crop&w=600&q=80");
        thinkpad = productRepository.save(thinkpad);

        Warranty w2 = new Warranty();
        w2.setProduct(thinkpad);
        w2.setPurchaseDate(thinkpad.getPurchaseDate());
        w2.setDurationMonths(12);
        w2.setExpiryDate(thinkpad.getPurchaseDate().plusMonths(12));
        w2.setStatus("EXPIRED");
        w2.setCoverageDetails("Lenovo Premier On-site Support (1 Year - Standard Depot)");
        warrantyRepository.save(w2);

        ledgerService.appendEntry(thinkpad, "REGISTRATION", "GENESIS",
                "{\"event\":\"PRODUCT_REGISTRATION\",\"serial\":\"PF4892K1\",\"model\":\"ThinkPad X1 Carbon\",\"owner\":\"Sarah Miller\",\"purchase\":\"" + thinkpad.getPurchaseDate() + "\"}",
                "LENOVO_REGISTRAR");

        Repair r2 = new Repair();
        r2.setProduct(thinkpad);
        r2.setRepairCentre(repairCentre);
        r2.setIssue("Battery holding charge for only 45 minutes; sudden shutdowns under load.");
        r2.setDiagnosis("Original battery exceeded 850 cycles; internal resistance elevated.");
        r2.setAction("Replaced internal 57Wh battery assembly.");
        r2.setRepairDate(LocalDate.now().minusDays(5));
        r2.setStatus("DISPUTED");
        r2.setTechnicianName("Rohan Mehta");
        r2.setCost(new BigDecimal("6800.00"));
        r2.setEvidenceRef("EVID-REP-LEN-8812");

        RepairPart p2_part = new RepairPart("57Wh Replacement Li-Polymer Battery", "BAT-COMPAT-99120", "COMPATIBLE_THIRD_PARTY", new BigDecimal("5500.00"));
        r2.addPart(p2_part);
        r2 = repairRepository.save(r2);

        ledgerService.appendEntry(thinkpad, "REPAIR_LOGGED", r2.getId().toString(),
                "{\"event\":\"REPAIR_LOGGED\",\"repairId\":" + r2.getId() + ",\"action\":\"Replaced Battery\",\"part\":\"BAT-COMPAT-99120\",\"condition\":\"COMPATIBLE_THIRD_PARTY\"}",
                repairCentre.getName());

        Dispute dispute = new Dispute();
        dispute.setRepair(r2);
        dispute.setCustomer(customerSarah);
        dispute.setReason("Unauthorized non-OEM battery installed! The repair centre billed for OEM original but Lenovo Vantage diagnostic reports an unauthenticated third-party battery pack.");
        dispute.setEvidenceRef("EVID-DISP-SARAH-01");
        dispute.setStatus("OPEN");
        dispute = disputeRepository.save(dispute);

        ledgerService.appendEntry(thinkpad, "REPAIR_DISPUTED", dispute.getId().toString(),
                "{\"event\":\"REPAIR_DISPUTED\",\"disputeId\":" + dispute.getId() + ",\"repairId\":" + r2.getId() + ",\"customer\":\"Sarah Miller\",\"reason\":\"Unauthorized non-OEM battery installed!\"}",
                customerSarah.getName());

        // 5. Product 3: Dell XPS 15 (Completed Circular EOL: Recycled by EcoCycle with Certificate!)
        Product dell = new Product();
        dell.setProductName("Dell XPS 15 9530");
        dell.setBrand("Dell");
        dell.setModel("Dell XPS 15 (Intel Core i9, RTX 4070)");
        dell.setCategory("Laptop");
        dell.setSerialNumber("DL-99281-XPS");
        dell.setOwner(customerAlex);
        dell.setQrToken("REC-DELL-9530");
        dell.setLifecycleStatus("RECYCLED");
        dell.setPurchaseDate(LocalDate.now().minusYears(3));
        dell.setInvoiceRef("INV-DELL-2021-39901");
        dell.setImageUrl("https://images.unsplash.com/photo-1593642632823-8f785ba67e45?auto=format&fit=crop&w=600&q=80");
        dell = productRepository.save(dell);

        Warranty w3 = new Warranty();
        w3.setProduct(dell);
        w3.setPurchaseDate(dell.getPurchaseDate());
        w3.setDurationMonths(24);
        w3.setExpiryDate(dell.getPurchaseDate().plusMonths(24));
        w3.setStatus("EXPIRED");
        w3.setCoverageDetails("Dell ProSupport Plus (Expired)");
        warrantyRepository.save(w3);

        ledgerService.appendEntry(dell, "REGISTRATION", "GENESIS",
                "{\"event\":\"PRODUCT_REGISTRATION\",\"serial\":\"DL-99281-XPS\",\"model\":\"Dell XPS 15\",\"owner\":\"Alex Johnson\"}",
                "DELL_REGISTRAR");

        // Lifecycle Request
        LifecycleRequest req1 = new LifecycleRequest();
        req1.setProduct(dell);
        req1.setOwner(customerAlex);
        req1.setOptionType("EWASTE_RECYCLING");
        req1.setPartner(p1); // EcoCycle
        req1.setPickupOrDropoff("PICKUP");
        req1.setPickupAddress("42 Palm Meadows, Whitefield, Bangalore");
        req1.setNotes("Motherboard GPU failure. Owner chose responsible zero-landfill e-waste recovery instead of dumping.");
        req1.setStatus("COMPLETED");
        req1.setScheduledDate("2026-10-15");
        req1.setRequestedAt(LocalDateTime.now().minusDays(20));
        req1.setUpdatedAt(LocalDateTime.now().minusDays(2));
        req1 = lifecycleRequestRepository.save(req1);

        ledgerService.appendEntry(dell, "LIFECYCLE_REQUEST", req1.getId().toString(),
                "{\"event\":\"LIFECYCLE_REQUEST\",\"type\":\"EWASTE_RECYCLING\",\"partner\":\"EcoCycle Materials\"}",
                customerAlex.getName());

        // Event 1: Accepted
        LifecycleEvent ev1 = lifecycleEventRepository.save(new LifecycleEvent(
                req1, "ACCEPTED", p1.getName(), "RECYCLER_OPS", "Logistics scheduled for pickup at customer location.", "LOG-PICK-991"
        ));

        // Event 2: Collected & Received
        LifecycleEvent ev2 = lifecycleEventRepository.save(new LifecycleEvent(
                req1, "COLLECTED", "Logistics Agent Vikram", "DISPATCH", "Device securely picked up in anti-static tamper-sealed pouch.", "SEAL-TRK-771"
        ));

        // Event 3: Processing & Component Recovery
        LifecycleEvent ev3 = lifecycleEventRepository.save(new LifecycleEvent(
                req1, "COMPONENTS_RECOVERED", "Senior Dismantling Specialist Anita Roy", "LAB_OPERATIONS",
                "Device systematically disassembled under cleanroom conditions. Valuable working components harvested for repair ecosystem.",
                "LAB-LOG-3301"
        ));

        // Harvested components
        recoveredComponentRepository.save(new RecoveredComponent(ev3, "Samsung 32GB DDR5 SO-DIMM RAM (2x16GB)", "SAM-D5-32G-882", "TESTED_WORKING", "INVENTORY_SPARE"));
        recoveredComponentRepository.save(new RecoveredComponent(ev3, "SK Hynix 1TB PCIe Gen4 NVMe SSD (Wiped DoD 5220.22-M)", "SKH-NVME-1TB-001", "TESTED_WORKING", "REFURBISHED"));
        recoveredComponentRepository.save(new RecoveredComponent(ev3, "Dell 86Wh Lithium-Ion Battery Pack", "DEL-BAT-86W-441", "HAZARDOUS_NEUTRALIZED", "RECYCLED_SMELTED"));
        recoveredComponentRepository.save(new RecoveredComponent(ev3, "CNC Aluminum Top & Bottom Chassis (840 grams)", "CHASS-XPS15-RAW", "RECYCLED_MATERIAL", "RECYCLED_SMELTED"));

        ledgerService.appendEntry(dell, "LIFECYCLE_COMPONENTS_RECOVERED", ev3.getId().toString(),
                "{\"event\":\"PARTS_HARVESTED\",\"ram\":\"32GB DDR5\",\"ssd\":\"1TB NVMe\",\"metalRecovery\":\"840g Aluminum\"}",
                p1.getName());

        // Final Certificate of Outcome
        String certNum = "CERT-REC-2026-9081";
        String evidenceHash = HashUtil.sha256("CERT:" + certNum + "|DELL-XPS-9530|ECOCYCLE-94812");

        Certificate cert1 = new Certificate();
        cert1.setRequest(req1);
        cert1.setCertificateType("RECYCLING");
        cert1.setCertificateNumber(certNum);
        cert1.setIssuedAt(LocalDateTime.now().minusDays(2));
        cert1.setEvidenceHash(evidenceHash);
        cert1.setIssuerName(p1.getName());
        cert1.setIssuerAuthRef(p1.getAuthorizationReference());
        cert1.setEnvironmentalImpactSummary("100% of non-working electronic waste diverted from municipal landfill. 840g high-grade aluminum and copper extracted for circular metallurgy. 2 reusable working semiconductor modules (RAM & SSD) returned to certified repair supply chain.");
        certificateRepository.save(cert1);

        ledgerService.appendEntry(dell, "CERTIFICATE_ISSUED", certNum,
                "{\"event\":\"CERTIFICATE_ISSUED\",\"certNumber\":\"" + certNum + "\",\"type\":\"RECYCLING\",\"evidenceHash\":\"" + evidenceHash + "\",\"issuer\":\"EcoCycle Materials\"}",
                p1.getName());

        // 6. Product 4: iPhone 15 Pro Max (Brand New, Active Warranty, ready for interactive demo)
        Product iphone = new Product();
        iphone.setProductName("Apple iPhone 15 Pro Max 256GB");
        iphone.setBrand("Apple");
        iphone.setModel("iPhone 15 Pro Max (Natural Titanium)");
        iphone.setCategory("Smartphone");
        iphone.setSerialNumber("F2LLK099MD67");
        iphone.setOwner(customerAlex);
        iphone.setQrToken("REC-IPH-15PRO");
        iphone.setLifecycleStatus("REGISTERED");
        iphone.setPurchaseDate(LocalDate.now().minusDays(15));
        iphone.setInvoiceRef("INV-APL-2026-88219");
        iphone.setImageUrl("https://images.unsplash.com/photo-1695048133142-1a20484d2569?auto=format&fit=crop&w=600&q=80");
        iphone = productRepository.save(iphone);

        Warranty w4 = new Warranty();
        w4.setProduct(iphone);
        w4.setPurchaseDate(iphone.getPurchaseDate());
        w4.setDurationMonths(12);
        w4.setExpiryDate(iphone.getPurchaseDate().plusMonths(12));
        w4.setStatus("ACTIVE");
        w4.setCoverageDetails("Apple Official 1-Year Limited Warranty (Global Hardware Coverage)");
        warrantyRepository.save(w4);

        ledgerService.appendEntry(iphone, "REGISTRATION", "GENESIS",
                "{\"event\":\"PRODUCT_REGISTRATION\",\"serial\":\"F2LLK099MD67\",\"model\":\"iPhone 15 Pro Max\",\"owner\":\"Alex Johnson\",\"purchase\":\"" + iphone.getPurchaseDate() + "\"}",
                "APPLE_OFFICIAL_REGISTRAR");
    }
}
