package com.reclaim.dto;

import java.util.ArrayList;
import java.util.List;

public class LedgerVerificationResult {
    private boolean valid;
    private int totalBlocks;
    private Integer tamperedBlockIndex;
    private String statusMessage;
    private String verificationTimestamp;
    private List<BlockDetailDto> blocks = new ArrayList<>();

    public LedgerVerificationResult() {}

    public LedgerVerificationResult(boolean valid, int totalBlocks, Integer tamperedBlockIndex, String statusMessage) {
        this.valid = valid;
        this.totalBlocks = totalBlocks;
        this.tamperedBlockIndex = tamperedBlockIndex;
        this.statusMessage = statusMessage;
    }

    public boolean isValid() { return valid; }
    public void setValid(boolean valid) { this.valid = valid; }

    public int getTotalBlocks() { return totalBlocks; }
    public void setTotalBlocks(int totalBlocks) { this.totalBlocks = totalBlocks; }

    public Integer getTamperedBlockIndex() { return tamperedBlockIndex; }
    public void setTamperedBlockIndex(Integer tamperedBlockIndex) { this.tamperedBlockIndex = tamperedBlockIndex; }

    public String getStatusMessage() { return statusMessage; }
    public void setStatusMessage(String statusMessage) { this.statusMessage = statusMessage; }

    public String getVerificationTimestamp() { return verificationTimestamp; }
    public void setVerificationTimestamp(String verificationTimestamp) { this.verificationTimestamp = verificationTimestamp; }

    public List<BlockDetailDto> getBlocks() { return blocks; }
    public void setBlocks(List<BlockDetailDto> blocks) { this.blocks = blocks; }
}
