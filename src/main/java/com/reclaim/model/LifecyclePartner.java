package com.reclaim.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "lifecycle_partners")
public class LifecyclePartner {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    @Column(name = "partner_type", nullable = false)
    private String partnerType; // REFURBISHER, NGO, EWASTE_RECYCLER, MANUFACTURER_TAKEBACK

    @Column(name = "authorization_reference", nullable = false)
    private String authorizationReference; // e.g. "R2v3-CERT-9082", "E-STEWARDS-2024", "NGO-REG-Karnataka-411"

    private String contact;
    private String email;
    private String address;

    @Column(nullable = false)
    private String status = "ACTIVE"; // ACTIVE, PENDING, SUSPENDED

    @Column(length = 1000)
    private String description;

    @Column(name = "created_at")
    private LocalDateTime createdAt = LocalDateTime.now();

    public LifecyclePartner() {}

    public LifecyclePartner(String name, String partnerType, String authorizationReference, String contact, String email, String address, String description) {
        this.name = name;
        this.partnerType = partnerType;
        this.authorizationReference = authorizationReference;
        this.contact = contact;
        this.email = email;
        this.address = address;
        this.description = description;
        this.status = "ACTIVE";
        this.createdAt = LocalDateTime.now();
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getPartnerType() { return partnerType; }
    public void setPartnerType(String partnerType) { this.partnerType = partnerType; }

    public String getAuthorizationReference() { return authorizationReference; }
    public void setAuthorizationReference(String authorizationReference) { this.authorizationReference = authorizationReference; }

    public String getContact() { return contact; }
    public void setContact(String contact) { this.contact = contact; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}
