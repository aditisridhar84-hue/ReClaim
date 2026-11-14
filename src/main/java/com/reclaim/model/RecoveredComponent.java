package com.reclaim.model;

import jakarta.persistence.*;

@Entity
@Table(name = "recovered_components")
public class RecoveredComponent {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "lifecycle_event_id", nullable = false)
    private LifecycleEvent lifecycleEvent;

    @Column(name = "component_name", nullable = false)
    private String componentName;

    @Column(name = "part_serial")
    private String partSerial;

    @Column(name = "component_condition", nullable = false)
    private String condition; // TESTED_WORKING, SALVAGEABLE, RECYCLED_MATERIAL, HAZARDOUS_NEUTRALIZED

    @Column(nullable = false)
    private String disposition; // INVENTORY_SPARE, RESOLD_REFURBISHED, RECYCLED_SMELTED, DONATED

    public RecoveredComponent() {}

    public RecoveredComponent(LifecycleEvent lifecycleEvent, String componentName, String partSerial, String condition, String disposition) {
        this.lifecycleEvent = lifecycleEvent;
        this.componentName = componentName;
        this.partSerial = partSerial;
        this.condition = condition;
        this.disposition = disposition;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public LifecycleEvent getLifecycleEvent() { return lifecycleEvent; }
    public void setLifecycleEvent(LifecycleEvent lifecycleEvent) { this.lifecycleEvent = lifecycleEvent; }

    public String getComponentName() { return componentName; }
    public void setComponentName(String componentName) { this.componentName = componentName; }

    public String getPartSerial() { return partSerial; }
    public void setPartSerial(String partSerial) { this.partSerial = partSerial; }

    public String getCondition() { return condition; }
    public void setCondition(String condition) { this.condition = condition; }

    public String getDisposition() { return disposition; }
    public void setDisposition(String disposition) { this.disposition = disposition; }
}
