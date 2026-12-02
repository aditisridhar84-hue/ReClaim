package com.reclaim.controller;

import com.reclaim.dto.LifecycleMilestoneDto;
import com.reclaim.dto.LifecycleRequestCreateDto;
import com.reclaim.model.Certificate;
import com.reclaim.model.LifecycleEvent;
import com.reclaim.model.LifecyclePartner;
import com.reclaim.model.LifecycleRequest;
import com.reclaim.service.LifecycleService;
import com.reclaim.service.UserService;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@RestController
@RequestMapping("/api")
@CrossOrigin(origins = "*")
public class LifecycleController {

    @Autowired
    private LifecycleService lifecycleService;

    @Autowired
    private UserService userService;

    @GetMapping("/lifecycle/partners")
    public ResponseEntity<List<LifecyclePartner>> getPartners(
            @RequestParam(required = false) String type) {
        if (type != null && !type.trim().isEmpty()) {
            return ResponseEntity.ok(lifecycleService.getPartnersByType(type));
        }
        return ResponseEntity.ok(lifecycleService.getAllPartners());
    }

    @GetMapping("/lifecycle/options")
    public ResponseEntity<List<Map<String, Object>>> getOptions() {
        List<Map<String, Object>> options = new ArrayList<>();

        Map<String, Object> opt1 = new LinkedHashMap<>();
        opt1.put("code", "REPAIR_REFURBISH");
        opt1.put("title", "Repair or Refurbish");
        opt1.put("badge", "Extend Life");
        opt1.put("description", "Owner requests comprehensive diagnosis or reconditioning. Authorized refurbishment partner assesses device, replaces degraded parts, and returns it to active utility.");
        opt1.put("recommendedPartnerType", "REFURBISHER");
        options.add(opt1);

        Map<String, Object> opt2 = new LinkedHashMap<>();
        opt2.put("code", "DONATE");
        opt2.put("title", "Donate to Education / NGO");
        opt2.put("badge", "Social Impact");
        opt2.put("description", "Device is routed to vetted non-profit partners for refurbishment and donation to schools or digital literacy centers.");
        opt2.put("recommendedPartnerType", "NGO");
        options.add(opt2);

        Map<String, Object> opt3 = new LinkedHashMap<>();
        opt3.put("code", "COMPONENT_RECOVERY");
        opt3.put("title", "Component Recovery & Harvesting");
        opt3.put("badge", "Circular Economy");
        opt3.put("description", "A qualified technician harvests reusable semiconductors (RAM, SSDs, working panels, logic chips) for certified repair inventory, and routes remnants to safe smelting.");
        opt3.put("recommendedPartnerType", "EWASTE_RECYCLER");
        options.add(opt3);

        Map<String, Object> opt4 = new LinkedHashMap<>();
        opt4.put("code", "EWASTE_RECYCLING");
        opt4.put("title", "Authorized Zero-Landfill E-Waste Recycling");
        opt4.put("badge", "Responsible Disposal");
        opt4.put("description", "Device undergoes safe disassembly, hazardous chemical neutralization, and 99%+ precious material recovery under strict R2v3 / e-Stewards standards.");
        opt4.put("recommendedPartnerType", "EWASTE_RECYCLER");
        options.add(opt4);

        Map<String, Object> opt5 = new LinkedHashMap<>();
        opt5.put("code", "MANUFACTURER_TAKEBACK");
        opt5.put("title", "Manufacturer Extended Producer Take-Back");
        opt5.put("badge", "EPR Compliance");
        opt5.put("description", "Direct brand authorized take-back program honoring national Extended Producer Responsibility (EPR) mandates.");
        opt5.put("recommendedPartnerType", "MANUFACTURER_TAKEBACK");
        options.add(opt5);

        return ResponseEntity.ok(options);
    }

    @PostMapping("/products/{id}/lifecycle-requests")
    public ResponseEntity<LifecycleRequest> createRequest(
            @PathVariable Long id,
            @RequestBody LifecycleRequestCreateDto dto,
            HttpSession session) {
        AuthController.enforceRoleIfAuthenticated(session, userService, "CUSTOMER");
        dto.setProductId(id);
        LifecycleRequest req = lifecycleService.createRequest(dto);
        return new ResponseEntity<>(req, HttpStatus.CREATED);
    }

    @GetMapping("/lifecycle-requests")
    public ResponseEntity<List<LifecycleRequest>> getAllRequests(
            @RequestParam(required = false) Long ownerId,
            @RequestParam(required = false) Long partnerId) {
        if (ownerId != null) return ResponseEntity.ok(lifecycleService.getRequestsByOwner(ownerId));
        if (partnerId != null) return ResponseEntity.ok(lifecycleService.getRequestsByPartner(partnerId));
        return ResponseEntity.ok(lifecycleService.getAllRequests());
    }

    @GetMapping("/lifecycle-requests/{id}")
    public ResponseEntity<Map<String, Object>> getRequestDetails(@PathVariable Long id) {
        LifecycleRequest request = lifecycleService.getRequestById(id)
                .orElseThrow(() -> new RuntimeException("Request not found"));

        List<LifecycleEvent> events = lifecycleService.getEventsByRequestId(id);
        Certificate cert = lifecycleService.getCertificateByRequestId(id).orElse(null);

        Map<String, Object> response = new LinkedHashMap<>();
        response.put("request", request);
        response.put("events", events);
        response.put("certificate", cert);

        return ResponseEntity.ok(response);
    }

    @PatchMapping("/lifecycle-requests/{id}/accept")
    public ResponseEntity<LifecycleRequest> acceptRequest(
            @PathVariable Long id,
            @RequestBody(required = false) Map<String, String> body,
            HttpSession session) {
        AuthController.enforceRoleIfAuthenticated(session, userService, "LIFECYCLE_PARTNER");
        String scheduledDate = (body != null) ? body.get("scheduledDate") : null;
        LifecycleRequest updated = lifecycleService.acceptRequest(id, scheduledDate);
        return ResponseEntity.ok(updated);
    }

    @PostMapping("/lifecycle-requests/{id}/events")
    public ResponseEntity<LifecycleEvent> addMilestoneEvent(
            @PathVariable Long id,
            @RequestBody LifecycleMilestoneDto dto,
            HttpSession session) {
        AuthController.enforceRoleIfAuthenticated(session, userService, "LIFECYCLE_PARTNER");
        dto.setRequestId(id);
        LifecycleEvent event = lifecycleService.addMilestone(dto);
        return new ResponseEntity<>(event, HttpStatus.CREATED);
    }

    @PostMapping("/lifecycle-requests/{id}/certificate")
    public ResponseEntity<Certificate> issueCertificate(
            @PathVariable Long id,
            @RequestBody(required = false) Map<String, String> body,
            HttpSession session) {
        AuthController.enforceRoleIfAuthenticated(session, userService, "LIFECYCLE_PARTNER");
        String issuerName = (body != null) ? body.get("issuerName") : null;
        String issuerAuthRef = (body != null) ? body.get("issuerAuthRef") : null;
        String summary = (body != null) ? body.get("summary") : null;

        Certificate cert = lifecycleService.issueCertificate(id, issuerName, issuerAuthRef, summary);
        return new ResponseEntity<>(cert, HttpStatus.CREATED);
    }

    @GetMapping("/lifecycle-requests/{id}/certificate")
    public ResponseEntity<Certificate> getCertificate(@PathVariable Long id) {
        return lifecycleService.getCertificateByRequestId(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/certificates/{certNumber}")
    public ResponseEntity<Certificate> getCertificateByNumber(@PathVariable String certNumber) {
        return lifecycleService.getCertificateByNumber(certNumber)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
}
