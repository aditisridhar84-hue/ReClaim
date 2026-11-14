package com.reclaim.service;

import com.reclaim.dto.LifecycleMilestoneDto;
import com.reclaim.dto.LifecycleRequestCreateDto;
import com.reclaim.dto.RecoveredComponentDto;
import com.reclaim.model.*;
import com.reclaim.repository.*;
import com.reclaim.util.HashUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
public class LifecycleService {

    @Autowired
    private LifecycleRequestRepository requestRepository;

    @Autowired
    private LifecyclePartnerRepository partnerRepository;

    @Autowired
    private LifecycleEventRepository eventRepository;

    @Autowired
    private RecoveredComponentRepository recoveredComponentRepository;

    @Autowired
    private CertificateRepository certificateRepository;

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private LedgerService ledgerService;

    @Transactional
    public LifecycleRequest createRequest(LifecycleRequestCreateDto dto) {
        Product product = productRepository.findById(dto.getProductId())
                .orElseThrow(() -> new RuntimeException("Product not found"));

        User owner = (dto.getOwnerId() != null)
                ? userRepository.findById(dto.getOwnerId()).orElse(product.getOwner())
                : product.getOwner();

        LifecyclePartner partner = partnerRepository.findById(dto.getPartnerId())
                .orElseThrow(() -> new RuntimeException("Partner not found"));

        LifecycleRequest request = new LifecycleRequest();
        request.setProduct(product);
        request.setOwner(owner);
        request.setOptionType(dto.getOptionType());
        request.setPartner(partner);
        request.setPickupOrDropoff(dto.getPickupOrDropoff());
        request.setPickupAddress(dto.getPickupAddress());
        request.setNotes(dto.getNotes());
        request.setStatus("SUBMITTED");
        request.setRequestedAt(LocalDateTime.now());
        request.setUpdatedAt(LocalDateTime.now());

        request = requestRepository.save(request);

        product.setLifecycleStatus("IN_LIFECYCLE");
        productRepository.save(product);

        // Record Initial Event
        LifecycleEvent event = new LifecycleEvent(
                request,
                "SUBMITTED",
                owner.getName(),
                "PRODUCT_OWNER",
                "Owner initiated " + dto.getOptionType() + " request via ReClaim Circular Hub.",
                "INIT-" + request.getId()
        );
        eventRepository.save(event);

        // Append to ledger
        String payload = String.format(
                "{\"event\":\"LIFECYCLE_REQUEST_CREATED\",\"requestId\":%d,\"productId\":%d,\"optionType\":\"%s\",\"partner\":\"%s\",\"logistics\":\"%s\"}",
                request.getId(),
                product.getId(),
                request.getOptionType(),
                partner.getName(),
                request.getPickupOrDropoff()
        );
        ledgerService.appendEntry(product, "LIFECYCLE_REQUEST", request.getId().toString(), payload, owner.getName());

        return request;
    }

    @Transactional
    public LifecycleRequest acceptRequest(Long requestId, String scheduledDate) {
        LifecycleRequest request = requestRepository.findById(requestId)
                .orElseThrow(() -> new RuntimeException("Request not found"));

        request.setStatus("ACCEPTED");
        request.setScheduledDate(scheduledDate);
        request.setUpdatedAt(LocalDateTime.now());
        request = requestRepository.save(request);

        LifecycleEvent event = new LifecycleEvent(
                request,
                "ACCEPTED",
                request.getPartner().getName(),
                "CIRCULAR_PARTNER",
                "Partner accepted request. Scheduled logistics for: " + (scheduledDate != null ? scheduledDate : "TBD"),
                "ACCEPT-" + request.getId()
        );
        eventRepository.save(event);

        String payload = String.format(
                "{\"event\":\"LIFECYCLE_ACCEPTED\",\"requestId\":%d,\"partner\":\"%s\",\"scheduled\":\"%s\"}",
                request.getId(),
                request.getPartner().getName(),
                request.getScheduledDate()
        );
        ledgerService.appendEntry(request.getProduct(), "LIFECYCLE_ACCEPTED", request.getId().toString(), payload, request.getPartner().getName());

        return request;
    }

    @Transactional
    public LifecycleEvent addMilestone(LifecycleMilestoneDto dto) {
        LifecycleRequest request = requestRepository.findById(dto.getRequestId())
                .orElseThrow(() -> new RuntimeException("Request not found"));

        LifecycleEvent event = new LifecycleEvent(
                request,
                dto.getEventType(),
                dto.getActorName() != null ? dto.getActorName() : request.getPartner().getName(),
                dto.getActorRole() != null ? dto.getActorRole() : "VERIFIED_PARTNER",
                dto.getNotes(),
                dto.getEvidenceRef()
        );
        event = eventRepository.save(event);

        // Save recovered components if any
        if (dto.getRecoveredComponents() != null) {
            for (RecoveredComponentDto cDto : dto.getRecoveredComponents()) {
                RecoveredComponent rc = new RecoveredComponent(
                        event,
                        cDto.getComponentName(),
                        cDto.getPartSerial(),
                        cDto.getCondition(),
                        cDto.getDisposition()
                );
                recoveredComponentRepository.save(rc);
            }
        }

        // Update Request status based on milestone event
        if ("COLLECTED".equalsIgnoreCase(dto.getEventType()) || "RECEIVED".equalsIgnoreCase(dto.getEventType())) {
            request.setStatus("COLLECTED");
        } else if ("PROCESSING".equalsIgnoreCase(dto.getEventType()) || "COMPONENTS_RECOVERED".equalsIgnoreCase(dto.getEventType())) {
            request.setStatus("PROCESSING");
        }
        request.setUpdatedAt(LocalDateTime.now());
        requestRepository.save(request);

        String payload = String.format(
                "{\"event\":\"LIFECYCLE_MILESTONE\",\"requestId\":%d,\"type\":\"%s\",\"notes\":\"%s\",\"actor\":\"%s\"}",
                request.getId(),
                dto.getEventType(),
                dto.getNotes(),
                event.getActorName()
        );
        ledgerService.appendEntry(request.getProduct(), "LIFECYCLE_" + dto.getEventType(), event.getId().toString(), payload, event.getActorName());

        return event;
    }

    @Transactional
    public Certificate issueCertificate(Long requestId, String issuerName, String issuerAuthRef, String summary) {
        LifecycleRequest request = requestRepository.findById(requestId)
                .orElseThrow(() -> new RuntimeException("Request not found"));

        Optional<Certificate> existing = certificateRepository.findByRequestId(requestId);
        if (existing.isPresent()) {
            return existing.get();
        }

        request.setStatus("COMPLETED");
        request.setUpdatedAt(LocalDateTime.now());
        requestRepository.save(request);

        // Update product status
        Product product = request.getProduct();
        String certType = "RECYCLING";
        if ("DONATE".equalsIgnoreCase(request.getOptionType())) {
            product.setLifecycleStatus("DONATED");
            certType = "DONATION";
        } else if ("REPAIR_REFURBISH".equalsIgnoreCase(request.getOptionType())) {
            product.setLifecycleStatus("REFURBISHED");
            certType = "REFURBISHMENT";
        } else if ("MANUFACTURER_TAKEBACK".equalsIgnoreCase(request.getOptionType())) {
            product.setLifecycleStatus("RETURNED");
            certType = "TAKEBACK";
        } else {
            product.setLifecycleStatus("RECYCLED");
            certType = "RECYCLING";
        }
        productRepository.save(product);

        String certNum = "CERT-" + certType.substring(0, 3) + "-" + 
                UUID.randomUUID().toString().substring(0, 8).toUpperCase();

        // Calculate evidence hash
        String rawEvidence = String.format("CERT:%s|REQ:%d|PROD:%s|SN:%s|PARTNER:%s|TIME:%s",
                certNum, request.getId(), product.getProductName(), product.getSerialNumber(),
                request.getPartner().getName(), LocalDateTime.now());
        String evidenceHash = HashUtil.sha256(rawEvidence);

        Certificate cert = new Certificate();
        cert.setRequest(request);
        cert.setCertificateType(certType);
        cert.setCertificateNumber(certNum);
        cert.setIssuedAt(LocalDateTime.now());
        cert.setEvidenceHash(evidenceHash);
        cert.setIssuerName(issuerName != null ? issuerName : request.getPartner().getName());
        cert.setIssuerAuthRef(issuerAuthRef != null ? issuerAuthRef : request.getPartner().getAuthorizationReference());
        cert.setEnvironmentalImpactSummary(summary != null ? summary : 
                "Electronic device verified and processed according to strict zero-landfill e-Stewards / R2v3 circular recovery guidelines.");

        cert = certificateRepository.save(cert);

        // Record terminal event
        LifecycleEvent termEvent = new LifecycleEvent(
                request,
                "COMPLETED",
                cert.getIssuerName(),
                "AUTHORIZED_ISSUER",
                "Outcome Certificate issued: " + cert.getCertificateNumber() + ". Hash: " + evidenceHash,
                cert.getCertificateNumber()
        );
        eventRepository.save(termEvent);

        // Append to ledger
        String payload = String.format(
                "{\"event\":\"CERTIFICATE_ISSUED\",\"certificateNumber\":\"%s\",\"type\":\"%s\",\"evidenceHash\":\"%s\",\"issuer\":\"%s\",\"authRef\":\"%s\"}",
                cert.getCertificateNumber(),
                cert.getCertificateType(),
                cert.getEvidenceHash(),
                cert.getIssuerName(),
                cert.getIssuerAuthRef()
        );
        ledgerService.appendEntry(product, "CERTIFICATE_ISSUED", cert.getCertificateNumber(), payload, cert.getIssuerName());

        return cert;
    }

    public List<LifecyclePartner> getAllPartners() {
        return partnerRepository.findAll();
    }

    public List<LifecyclePartner> getPartnersByType(String type) {
        return partnerRepository.findByPartnerType(type);
    }

    public List<LifecycleRequest> getAllRequests() {
        return requestRepository.findAll();
    }

    public List<LifecycleRequest> getRequestsByOwner(Long ownerId) {
        return requestRepository.findByOwnerIdOrderByRequestedAtDesc(ownerId);
    }

    public List<LifecycleRequest> getRequestsByPartner(Long partnerId) {
        return requestRepository.findByPartnerIdOrderByRequestedAtDesc(partnerId);
    }

    public Optional<LifecycleRequest> getRequestById(Long id) {
        return requestRepository.findById(id);
    }

    public List<LifecycleEvent> getEventsByRequestId(Long requestId) {
        return eventRepository.findByRequestIdOrderByEventTimeAsc(requestId);
    }

    public Optional<Certificate> getCertificateByRequestId(Long requestId) {
        return certificateRepository.findByRequestId(requestId);
    }

    public Optional<Certificate> getCertificateByNumber(String certNumber) {
        return certificateRepository.findByCertificateNumber(certNumber);
    }
}
