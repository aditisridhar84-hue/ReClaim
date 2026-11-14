package com.reclaim.dto;

import com.reclaim.model.*;
import java.util.List;

public class ProductPassportDto {
    private Product product;
    private Warranty warranty;
    private List<Repair> repairs;
    private List<Dispute> disputes;
    private List<LifecycleRequest> lifecycleRequests;
    private List<Certificate> certificates;
    private List<LedgerEntry> ledgerEntries;
    private LedgerVerificationResult verification;
    private boolean buyerMode;
    private long daysWarrantyRemaining;
    private boolean underWarranty;
    private String maskedOwnerName;
    private String maskedOwnerEmail;

    public ProductPassportDto() {}

    public Product getProduct() { return product; }
    public void setProduct(Product product) { this.product = product; }

    public Warranty getWarranty() { return warranty; }
    public void setWarranty(Warranty warranty) { this.warranty = warranty; }

    public List<Repair> getRepairs() { return repairs; }
    public void setRepairs(List<Repair> repairs) { this.repairs = repairs; }

    public List<Dispute> getDisputes() { return disputes; }
    public void setDisputes(List<Dispute> disputes) { this.disputes = disputes; }

    public List<LifecycleRequest> getLifecycleRequests() { return lifecycleRequests; }
    public void setLifecycleRequests(List<LifecycleRequest> lifecycleRequests) { this.lifecycleRequests = lifecycleRequests; }

    public List<Certificate> getCertificates() { return certificates; }
    public void setCertificates(List<Certificate> certificates) { this.certificates = certificates; }

    public List<LedgerEntry> getLedgerEntries() { return ledgerEntries; }
    public void setLedgerEntries(List<LedgerEntry> ledgerEntries) { this.ledgerEntries = ledgerEntries; }

    public LedgerVerificationResult getVerification() { return verification; }
    public void setVerification(LedgerVerificationResult verification) { this.verification = verification; }

    public boolean isBuyerMode() { return buyerMode; }
    public void setBuyerMode(boolean buyerMode) { this.buyerMode = buyerMode; }

    public long getDaysWarrantyRemaining() { return daysWarrantyRemaining; }
    public void setDaysWarrantyRemaining(long daysWarrantyRemaining) { this.daysWarrantyRemaining = daysWarrantyRemaining; }

    public boolean isUnderWarranty() { return underWarranty; }
    public void setUnderWarranty(boolean underWarranty) { this.underWarranty = underWarranty; }

    public String getMaskedOwnerName() { return maskedOwnerName; }
    public void setMaskedOwnerName(String maskedOwnerName) { this.maskedOwnerName = maskedOwnerName; }

    public String getMaskedOwnerEmail() { return maskedOwnerEmail; }
    public void setMaskedOwnerEmail(String maskedOwnerEmail) { this.maskedOwnerEmail = maskedOwnerEmail; }
}
