package com.reclaim.controller;

import com.reclaim.dto.DisputeCreateDto;
import com.reclaim.dto.RepairCreateDto;
import com.reclaim.model.Dispute;
import com.reclaim.model.Repair;
import com.reclaim.service.RepairService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
@CrossOrigin(origins = "*")
public class RepairController {

    @Autowired
    private RepairService repairService;

    @PostMapping("/products/{id}/repairs")
    public ResponseEntity<Repair> createRepair(
            @PathVariable Long id,
            @RequestBody RepairCreateDto dto) {
        dto.setProductId(id);
        Repair repair = repairService.createRepair(dto);
        return new ResponseEntity<>(repair, HttpStatus.CREATED);
    }

    @GetMapping("/products/{id}/repairs")
    public ResponseEntity<List<Repair>> getRepairsByProduct(@PathVariable Long id) {
        return ResponseEntity.ok(repairService.getRepairsByProduct(id));
    }

    @GetMapping("/repairs")
    public ResponseEntity<List<Repair>> getAllRepairs() {
        return ResponseEntity.ok(repairService.getAllRepairs());
    }

    @PostMapping("/repairs/{id}/confirm")
    public ResponseEntity<Repair> confirmRepair(
            @PathVariable Long id,
            @RequestBody(required = false) Map<String, Long> payload) {
        Long customerId = (payload != null && payload.containsKey("customerId")) ? payload.get("customerId") : null;
        Repair repair = repairService.confirmRepair(id, customerId);
        return ResponseEntity.ok(repair);
    }

    @PostMapping("/repairs/{id}/disputes")
    public ResponseEntity<Dispute> raiseDispute(
            @PathVariable Long id,
            @RequestBody DisputeCreateDto dto) {
        dto.setRepairId(id);
        Dispute dispute = repairService.raiseDispute(dto);
        return new ResponseEntity<>(dispute, HttpStatus.CREATED);
    }

    @GetMapping("/disputes")
    public ResponseEntity<List<Dispute>> getAllDisputes() {
        return ResponseEntity.ok(repairService.getAllDisputes());
    }

    @PatchMapping("/disputes/{id}/resolve")
    public ResponseEntity<Dispute> resolveDispute(
            @PathVariable Long id,
            @RequestBody Map<String, String> body) {
        String response = body.getOrDefault("response", "Issue examined and resolved with customer.");
        String status = body.getOrDefault("status", "RESOLVED");
        Dispute resolved = repairService.resolveDispute(id, response, status);
        return ResponseEntity.ok(resolved);
    }
}
