package com.reclaim.dto;

import java.math.BigDecimal;

public class RepairPartDto {
    private String partName;
    private String partSerial;
    private String condition = "NEW_OEM"; // NEW_OEM, REFURBISHED_OEM, COMPATIBLE_THIRD_PARTY
    private BigDecimal cost = BigDecimal.ZERO;

    public RepairPartDto() {}

    public RepairPartDto(String partName, String partSerial, String condition, BigDecimal cost) {
        this.partName = partName;
        this.partSerial = partSerial;
        this.condition = condition;
        this.cost = cost;
    }

    public String getPartName() { return partName; }
    public void setPartName(String partName) { this.partName = partName; }

    public String getPartSerial() { return partSerial; }
    public void setPartSerial(String partSerial) { this.partSerial = partSerial; }

    public String getCondition() { return condition; }
    public void setCondition(String condition) { this.condition = condition; }

    public BigDecimal getCost() { return cost; }
    public void setCost(BigDecimal cost) { this.cost = cost; }
}
