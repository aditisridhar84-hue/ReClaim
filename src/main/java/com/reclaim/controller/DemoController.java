package com.reclaim.controller;

import com.reclaim.config.DataInitializer;
import com.reclaim.model.*;
import com.reclaim.repository.*;
import com.reclaim.service.LedgerService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@RestController
@RequestMapping("/api/demo")
@CrossOrigin(origins = "*")
public class DemoController {

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private RepairRepository repairRepository;

    @Autowired
    private DisputeRepository disputeRepository;

    @Autowired
    private LifecycleRequestRepository requestRepository;

    @Autowired
    private CertificateRepository certificateRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private DataInitializer dataInitializer;

    @Autowired
    private LedgerEntryRepository ledgerEntryRepository;

    @Autowired
    private LifecyclePartnerRepository partnerRepository;

    @Autowired
    private LifecycleEventRepository lifecycleEventRepository;

    @Autowired
    private RecoveredComponentRepository recoveredComponentRepository;

    @Autowired
    private OwnershipTransferRepository ownershipTransferRepository;

    @Autowired
    private WarrantyRepository warrantyRepository;

    @GetMapping("/state")
    public ResponseEntity<Map<String, Object>> getDemoState() {
        Map<String, Object> state = new LinkedHashMap<>();
        state.put("totalProducts", productRepository.count());
        state.put("totalRepairs", repairRepository.count());
        state.put("totalDisputes", disputeRepository.count());
        state.put("totalLifecycleRequests", requestRepository.count());
        state.put("totalCertificates", certificateRepository.count());
        state.put("totalLedgerBlocks", ledgerEntryRepository.count());
        state.put("users", userRepository.findAll());
        state.put("products", productRepository.findAll());
        return ResponseEntity.ok(state);
    }

    @PostMapping("/reset")
    public ResponseEntity<Map<String, Object>> resetDemo() {
        // Clear all tables in child-to-parent order
        recoveredComponentRepository.deleteAll();
        lifecycleEventRepository.deleteAll();
        certificateRepository.deleteAll();
        disputeRepository.deleteAll();
        repairRepository.deleteAll();
        requestRepository.deleteAll();
        ownershipTransferRepository.deleteAll();
        ledgerEntryRepository.deleteAll();
        warrantyRepository.deleteAll();
        productRepository.deleteAll();
        partnerRepository.deleteAll();
        userRepository.deleteAll();

        // Re-seed pristine data
        dataInitializer.seedAllData();

        return ResponseEntity.ok(Map.of(
                "success", true,
                "message", "Demo database reset to pristine factory showcase state!"
        ));
    }
}
