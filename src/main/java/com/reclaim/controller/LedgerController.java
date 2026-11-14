package com.reclaim.controller;

import com.reclaim.dto.LedgerVerificationResult;
import com.reclaim.model.LedgerEntry;
import com.reclaim.service.LedgerService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
@CrossOrigin(origins = "*")
public class LedgerController {

    @Autowired
    private LedgerService ledgerService;

    @GetMapping("/products/{id}/verify")
    public ResponseEntity<LedgerVerificationResult> verifyLedger(@PathVariable Long id) {
        LedgerVerificationResult result = ledgerService.verifyLedger(id);
        return ResponseEntity.ok(result);
    }

    @PostMapping("/products/{id}/tamper")
    public ResponseEntity<Map<String, Object>> simulateTamper(@PathVariable Long id) {
        boolean success = ledgerService.simulateTamper(id);
        return ResponseEntity.ok(Map.of(
                "success", success,
                "message", "Simulated unauthorized modification injected into product's historical block! Run integrity verification to detect it."
        ));
    }

    @PostMapping("/products/{id}/restore")
    public ResponseEntity<Map<String, Object>> restoreTamper(@PathVariable Long id) {
        boolean success = ledgerService.restoreTamper(id);
        return ResponseEntity.ok(Map.of(
                "success", success,
                "message", "Original payload restored. Ledger is back to pristine verified state."
        ));
    }

    @GetMapping("/products/{id}/ledger")
    public ResponseEntity<List<LedgerEntry>> getProductLedger(@PathVariable Long id) {
        return ResponseEntity.ok(ledgerService.getEntriesByProduct(id));
    }

    @GetMapping("/ledger/all")
    public ResponseEntity<List<LedgerEntry>> getAllLedgerEntries() {
        return ResponseEntity.ok(ledgerService.getAllEntries());
    }
}
