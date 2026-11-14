package com.reclaim.dto;

public class LifecycleRequestCreateDto {
    private Long productId;
    private Long ownerId;
    private String optionType; // REPAIR_REFURBISH, DONATE, COMPONENT_RECOVERY, EWASTE_RECYCLING, MANUFACTURER_TAKEBACK
    private Long partnerId;
    private String pickupOrDropoff = "PICKUP"; // PICKUP, DROPOFF
    private String pickupAddress;
    private String notes;

    public LifecycleRequestCreateDto() {}

    public Long getProductId() { return productId; }
    public void setProductId(Long productId) { this.productId = productId; }

    public Long getOwnerId() { return ownerId; }
    public void setOwnerId(Long ownerId) { this.ownerId = ownerId; }

    public String getOptionType() { return optionType; }
    public void setOptionType(String optionType) { this.optionType = optionType; }

    public Long getPartnerId() { return partnerId; }
    public void setPartnerId(Long partnerId) { this.partnerId = partnerId; }

    public String getPickupOrDropoff() { return pickupOrDropoff; }
    public void setPickupOrDropoff(String pickupOrDropoff) { this.pickupOrDropoff = pickupOrDropoff; }

    public String getPickupAddress() { return pickupAddress; }
    public void setPickupAddress(String pickupAddress) { this.pickupAddress = pickupAddress; }

    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }
}
