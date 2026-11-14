package com.reclaim.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "lifecycle_requests")
public class LifecycleRequest {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "product_id", nullable = false)
    private Product product;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "owner_id", nullable = false)
    private User owner;

    @Column(name = "option_type", nullable = false)
    private String optionType; 
    // REPAIR_REFURBISH, DONATE, COMPONENT_RECOVERY, EWASTE_RECYCLING, MANUFACTURER_TAKEBACK

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "partner_id", nullable = false)
    private LifecyclePartner partner;

    @Column(name = "pickup_or_dropoff", nullable = false)
    private String pickupOrDropoff = "PICKUP"; // PICKUP, DROPOFF

    @Column(nullable = false)
    private String status = "SUBMITTED"; 
    // DRAFT, SUBMITTED, ACCEPTED, COLLECTED, PROCESSING, COMPLETED, CANCELLED, REJECTED

    @Column(length = 1000)
    private String notes;

    @Column(name = "pickup_address")
    private String pickupAddress;

    @Column(name = "scheduled_date")
    private String scheduledDate;

    @Column(name = "requested_at")
    private LocalDateTime requestedAt = LocalDateTime.now();

    @Column(name = "updated_at")
    private LocalDateTime updatedAt = LocalDateTime.now();

    public LifecycleRequest() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Product getProduct() { return product; }
    public void setProduct(Product product) { this.product = product; }

    public User getOwner() { return owner; }
    public void setOwner(User owner) { this.owner = owner; }

    public String getOptionType() { return optionType; }
    public void setOptionType(String optionType) { this.optionType = optionType; }

    public LifecyclePartner getPartner() { return partner; }
    public void setPartner(LifecyclePartner partner) { this.partner = partner; }

    public String getPickupOrDropoff() { return pickupOrDropoff; }
    public void setPickupOrDropoff(String pickupOrDropoff) { this.pickupOrDropoff = pickupOrDropoff; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }

    public String getPickupAddress() { return pickupAddress; }
    public void setPickupAddress(String pickupAddress) { this.pickupAddress = pickupAddress; }

    public String getScheduledDate() { return scheduledDate; }
    public void setScheduledDate(String scheduledDate) { this.scheduledDate = scheduledDate; }

    public LocalDateTime getRequestedAt() { return requestedAt; }
    public void setRequestedAt(LocalDateTime requestedAt) { this.requestedAt = requestedAt; }

    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
}
