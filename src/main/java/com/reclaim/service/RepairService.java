package com.reclaim.service;

import com.reclaim.dto.DisputeCreateDto;
import com.reclaim.dto.RepairCreateDto;
import com.reclaim.dto.RepairPartDto;
import com.reclaim.model.*;
import com.reclaim.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class RepairService {

    @Autowired
    private RepairRepository repairRepository;

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private DisputeRepository disputeRepository;

    @Autowired
    private LedgerService ledgerService;

    @Transactional
    public Repair createRepair(RepairCreateDto dto) {
        Product product = productRepository.findById(dto.getProductId())
                .orElseThrow(() -> new RuntimeException("Product not found with id: " + dto.getProductId()));

        User repairCentre;
        if (dto.getRepairCentreId() != null) {
            repairCentre = userRepository.findById(dto.getRepairCentreId())
                    .orElseGet(() -> getDefaultRepairCentre());
        } else {
            repairCentre = getDefaultRepairCentre();
        }

        Repair repair = new Repair();
        repair.setProduct(product);
        repair.setRepairCentre(repairCentre);
        repair.setIssue(dto.getIssue());
        repair.setDiagnosis(dto.getDiagnosis());
        repair.setAction(dto.getAction());
        repair.setTechnicianName(dto.getTechnicianName());
        repair.setCost(dto.getCost());
        repair.setEvidenceRef(dto.getEvidenceRef());
        repair.setRepairDate(LocalDate.now());
        repair.setStatus("LOGGED");

        if (dto.getParts() != null) {
            for (RepairPartDto partDto : dto.getParts()) {
                RepairPart part = new RepairPart();
                part.setPartName(partDto.getPartName());
                part.setPartSerial(partDto.getPartSerial());
                part.setCondition(partDto.getCondition());
                part.setCost(partDto.getCost());
                repair.addPart(part);
            }
        }

        repair = repairRepository.save(repair);

        product.setLifecycleStatus("REPAIRED");
        productRepository.save(product);

        // Build canonical payload for ledger
        StringBuilder partsJson = new StringBuilder("[");
        for (int i = 0; i < repair.getParts().size(); i++) {
            RepairPart p = repair.getParts().get(i);
            if (i > 0) partsJson.append(",");
            partsJson.append(String.format("{\"name\":\"%s\",\"serial\":\"%s\",\"condition\":\"%s\"}",
                    p.getPartName(), p.getPartSerial(), p.getCondition()));
        }
        partsJson.append("]");

        String payload = String.format(
                "{\"event\":\"REPAIR_LOGGED\",\"repairId\":%d,\"productId\":%d,\"centre\":\"%s\",\"technician\":\"%s\",\"issue\":\"%s\",\"diagnosis\":\"%s\",\"action\":\"%s\",\"parts\":%s,\"cost\":%s,\"date\":\"%s\"}",
                repair.getId(),
                product.getId(),
                repairCentre.getName(),
                repair.getTechnicianName(),
                repair.getIssue(),
                repair.getDiagnosis(),
                repair.getAction(),
                partsJson.toString(),
                repair.getCost().toString(),
                repair.getRepairDate()
        );

        ledgerService.appendEntry(product, "REPAIR_LOGGED", repair.getId().toString(), payload, repairCentre.getName());

        return repair;
    }

    @Transactional
    public Repair confirmRepair(Long repairId, Long customerId) {
        Repair repair = repairRepository.findById(repairId)
                .orElseThrow(() -> new RuntimeException("Repair not found with id: " + repairId));

        repair.setStatus("CONFIRMED");
        repair = repairRepository.save(repair);

        User customer = (customerId != null) 
                ? userRepository.findById(customerId).orElse(repair.getProduct().getOwner())
                : repair.getProduct().getOwner();

        String payload = String.format(
                "{\"event\":\"REPAIR_CONFIRMED\",\"repairId\":%d,\"productId\":%d,\"customer\":\"%s\",\"timestamp\":\"%s\",\"status\":\"APPROVED_BY_CUSTOMER\"}",
                repair.getId(),
                repair.getProduct().getId(),
                customer.getName(),
                LocalDateTime.now()
        );

        ledgerService.appendEntry(repair.getProduct(), "REPAIR_CONFIRMED", repair.getId().toString(), payload, customer.getName());
        return repair;
    }

    @Transactional
    public Dispute raiseDispute(DisputeCreateDto dto) {
        Repair repair = repairRepository.findById(dto.getRepairId())
                .orElseThrow(() -> new RuntimeException("Repair not found with id: " + dto.getRepairId()));

        User customer = (dto.getCustomerId() != null)
                ? userRepository.findById(dto.getCustomerId()).orElse(repair.getProduct().getOwner())
                : repair.getProduct().getOwner();

        repair.setStatus("DISPUTED");
        repairRepository.save(repair);

        Product product = repair.getProduct();
        product.setLifecycleStatus("DISPUTED");
        productRepository.save(product);

        Dispute dispute = new Dispute();
        dispute.setRepair(repair);
        dispute.setCustomer(customer);
        dispute.setReason(dto.getReason());
        dispute.setEvidenceRef(dto.getEvidenceRef());
        dispute.setStatus("OPEN");
        dispute = disputeRepository.save(dispute);

        String payload = String.format(
                "{\"event\":\"REPAIR_DISPUTED\",\"disputeId\":%d,\"repairId\":%d,\"productId\":%d,\"customer\":\"%s\",\"reason\":\"%s\",\"timestamp\":\"%s\"}",
                dispute.getId(),
                repair.getId(),
                product.getId(),
                customer.getName(),
                dispute.getReason(),
                LocalDateTime.now()
        );

        ledgerService.appendEntry(product, "REPAIR_DISPUTED", dispute.getId().toString(), payload, customer.getName());
        return dispute;
    }

    @Transactional
    public Dispute resolveDispute(Long disputeId, String response, String status) {
        Dispute dispute = disputeRepository.findById(disputeId)
                .orElseThrow(() -> new RuntimeException("Dispute not found"));

        dispute.setStatus(status != null ? status : "RESOLVED");
        dispute.setResponse(response);
        dispute.setResolvedAt(LocalDateTime.now());
        dispute = disputeRepository.save(dispute);

        Repair repair = dispute.getRepair();
        repair.setStatus("RESOLVED");
        repairRepository.save(repair);

        Product product = repair.getProduct();
        product.setLifecycleStatus("ACTIVE");
        productRepository.save(product);

        String payload = String.format(
                "{\"event\":\"DISPUTE_RESOLVED\",\"disputeId\":%d,\"repairId\":%d,\"status\":\"%s\",\"response\":\"%s\",\"timestamp\":\"%s\"}",
                dispute.getId(),
                repair.getId(),
                dispute.getStatus(),
                dispute.getResponse(),
                dispute.getResolvedAt()
        );

        ledgerService.appendEntry(product, "DISPUTE_RESOLVED", dispute.getId().toString(), payload, "ADMIN_MEDIATOR");
        return dispute;
    }

    public List<Repair> getRepairsByProduct(Long productId) {
        return repairRepository.findByProductIdOrderByRepairDateDesc(productId);
    }

    public List<Repair> getAllRepairs() {
        return repairRepository.findAll();
    }

    public List<Dispute> getAllDisputes() {
        return disputeRepository.findAll();
    }

    private User getDefaultRepairCentre() {
        return userRepository.findByRole("REPAIR_CENTRE").stream().findFirst()
                .orElseGet(() -> {
                    User rc = new User("Apex Authorized Repair Hub", "apex@repairs.com", "$2a$10$demo", "REPAIR_CENTRE", "ACTIVE");
                    return userRepository.save(rc);
                });
    }
}
