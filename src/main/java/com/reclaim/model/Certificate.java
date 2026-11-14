package com.reclaim.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "certificates")
public class Certificate {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "request_id", nullable = false, unique = true)
    private LifecycleRequest request;

    @Column(name = "certificate_type", nullable = false)
    private String certificateType; // RECYCLING, DONATION, REFURBISHMENT, TAKEBACK

    @Column(name = "certificate_number", nullable = false, unique = true)
    private String certificateNumber;

    @Column(name = "issued_at", nullable = false)
    private LocalDateTime issuedAt = LocalDateTime.now();

    @Column(name = "evidence_hash", nullable = false)
    private String evidenceHash;

    @Column(name = "issuer_name", nullable = false)
    private String issuerName;

    @Column(name = "issuer_auth_ref")
    private String issuerAuthRef;

    @Column(name = "environmental_impact_summary", length = 2000)
    private String environmentalImpactSummary;

    public Certificate() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public LifecycleRequest getRequest() { return request; }
    public void setRequest(LifecycleRequest request) { this.request = request; }

    public String getCertificateType() { return certificateType; }
    public void setCertificateType(String certificateType) { this.certificateType = certificateType; }

    public String getCertificateNumber() { return certificateNumber; }
    public void setCertificateNumber(String certificateNumber) { this.certificateNumber = certificateNumber; }

    public LocalDateTime getIssuedAt() { return issuedAt; }
    public void setIssuedAt(LocalDateTime issuedAt) { this.issuedAt = issuedAt; }

    public String getEvidenceHash() { return evidenceHash; }
    public void setEvidenceHash(String evidenceHash) { this.evidenceHash = evidenceHash; }

    public String getIssuerName() { return issuerName; }
    public void setIssuerName(String issuerName) { this.issuerName = issuerName; }

    public String getIssuerAuthRef() { return issuerAuthRef; }
    public void setIssuerAuthRef(String issuerAuthRef) { this.issuerAuthRef = issuerAuthRef; }

    public String getEnvironmentalImpactSummary() { return environmentalImpactSummary; }
    public void setEnvironmentalImpactSummary(String environmentalImpactSummary) { this.environmentalImpactSummary = environmentalImpactSummary; }
}
