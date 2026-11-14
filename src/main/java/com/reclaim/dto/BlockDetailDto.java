package com.reclaim.dto;

import java.time.LocalDateTime;

public class BlockDetailDto {
    private Long blockIndex;
    private String eventType;
    private String eventReference;
    private String payloadHash;
    private String expectedPayloadHash;
    private String previousHash;
    private String expectedPreviousHash;
    private String currentHash;
    private String expectedCurrentHash;
    private boolean valid;
    private String errorMessage;
    private LocalDateTime timestamp;
    private String signerId;
    private String payloadSummary;

    public BlockDetailDto() {}

    public Long getBlockIndex() { return blockIndex; }
    public void setBlockIndex(Long blockIndex) { this.blockIndex = blockIndex; }

    public String getEventType() { return eventType; }
    public void setEventType(String eventType) { this.eventType = eventType; }

    public String getEventReference() { return eventReference; }
    public void setEventReference(String eventReference) { this.eventReference = eventReference; }

    public String getPayloadHash() { return payloadHash; }
    public void setPayloadHash(String payloadHash) { this.payloadHash = payloadHash; }

    public String getExpectedPayloadHash() { return expectedPayloadHash; }
    public void setExpectedPayloadHash(String expectedPayloadHash) { this.expectedPayloadHash = expectedPayloadHash; }

    public String getPreviousHash() { return previousHash; }
    public void setPreviousHash(String previousHash) { this.previousHash = previousHash; }

    public String getExpectedPreviousHash() { return expectedPreviousHash; }
    public void setExpectedPreviousHash(String expectedPreviousHash) { this.expectedPreviousHash = expectedPreviousHash; }

    public String getCurrentHash() { return currentHash; }
    public void setCurrentHash(String currentHash) { this.currentHash = currentHash; }

    public String getExpectedCurrentHash() { return expectedCurrentHash; }
    public void setExpectedCurrentHash(String expectedCurrentHash) { this.expectedCurrentHash = expectedCurrentHash; }

    public boolean isValid() { return valid; }
    public void setValid(boolean valid) { this.valid = valid; }

    public String getErrorMessage() { return errorMessage; }
    public void setErrorMessage(String errorMessage) { this.errorMessage = errorMessage; }

    public LocalDateTime getTimestamp() { return timestamp; }
    public void setTimestamp(LocalDateTime timestamp) { this.timestamp = timestamp; }

    public String getSignerId() { return signerId; }
    public void setSignerId(String signerId) { this.signerId = signerId; }

    public String getPayloadSummary() { return payloadSummary; }
    public void setPayloadSummary(String payloadSummary) { this.payloadSummary = payloadSummary; }
}
