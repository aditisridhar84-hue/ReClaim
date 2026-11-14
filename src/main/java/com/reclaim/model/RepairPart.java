package com.reclaim.model;

import com.fasterxml.jackson.annotation.JsonBackReference;
import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity
@Table(name = "repair_parts")
public class RepairPart {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "repair_id", nullable = false)
    @JsonBackReference
    private Repair repair;

    @Column(name = "part_name", nullable = false)
    private String partName;

    @Column(name = "part_serial")
    private String partSerial;

    @Column(name = "part_condition", nullable = false)
    private String condition = "NEW_OEM"; // NEW_OEM, REFURBISHED_OEM, COMPATIBLE_THIRD_PARTY

    private BigDecimal cost = BigDecimal.ZERO;

    public RepairPart() {}

    public RepairPart(String partName, String partSerial, String condition, BigDecimal cost) {
        this.partName = partName;
        this.partSerial = partSerial;
        this.condition = condition;
        this.cost = cost;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Repair getRepair() { return repair; }
    public void setRepair(Repair repair) { this.repair = repair; }

    public String getPartName() { return partName; }
    public void setPartName(String partName) { this.partName = partName; }

    public String getPartSerial() { return partSerial; }
    public void setPartSerial(String partSerial) { this.partSerial = partSerial; }

    public String getCondition() { return condition; }
    public void setCondition(String condition) { this.condition = condition; }

    public BigDecimal getCost() { return cost; }
    public void setCost(BigDecimal cost) { this.cost = cost; }
}
