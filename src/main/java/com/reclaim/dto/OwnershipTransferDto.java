package com.reclaim.dto;

public class OwnershipTransferDto {
    private Long productId;
    private Long fromUserId;
    private String toEmail;

    public OwnershipTransferDto() {}

    public Long getProductId() { return productId; }
    public void setProductId(Long productId) { this.productId = productId; }

    public Long getFromUserId() { return fromUserId; }
    public void setFromUserId(Long fromUserId) { this.fromUserId = fromUserId; }

    public String getToEmail() { return toEmail; }
    public void setToEmail(String toEmail) { this.toEmail = toEmail; }
}
