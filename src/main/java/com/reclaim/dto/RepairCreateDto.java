package com.reclaim.dto;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

public class RepairCreateDto {
    private Long productId;
    private Long repairCentreId;
    private String issue;
    private String diagnosis;
    private String action;
    private String technicianName = "Certified Lead Technician";
    private BigDecimal cost = BigDecimal.ZERO;
    private String evidenceRef;
    private List<RepairPartDto> parts = new ArrayList<>();

    public RepairCreateDto() {}

    public Long getProductId() { return productId; }
    public void setProductId(Long productId) { this.productId = productId; }

    public Long getRepairCentreId() { return repairCentreId; }
    public void setRepairCentreId(Long repairCentreId) { this.repairCentreId = repairCentreId; }

    public String getIssue() { return issue; }
    public void setIssue(String issue) { this.issue = issue; }

    public String getDiagnosis() { return diagnosis; }
    public void setDiagnosis(String diagnosis) { this.diagnosis = diagnosis; }

    public String getAction() { return action; }
    public void setAction(String action) { this.action = action; }

    public String getTechnicianName() { return technicianName; }
    public void setTechnicianName(String technicianName) { this.technicianName = technicianName; }

    public BigDecimal getCost() { return cost; }
    public void setCost(BigDecimal cost) { this.cost = cost; }

    public String getEvidenceRef() { return evidenceRef; }
    public void setEvidenceRef(String evidenceRef) { this.evidenceRef = evidenceRef; }

    public List<RepairPartDto> getParts() { return parts; }
    public void setParts(List<RepairPartDto> parts) { this.parts = parts; }
}
