package com.reclaim.dto;

public class RecoveredComponentDto {
    private String componentName;
    private String partSerial;
    private String condition;
    private String disposition;

    public RecoveredComponentDto() {}

    public RecoveredComponentDto(String componentName, String partSerial, String condition, String disposition) {
        this.componentName = componentName;
        this.partSerial = partSerial;
        this.condition = condition;
        this.disposition = disposition;
    }

    public String getComponentName() { return componentName; }
    public void setComponentName(String componentName) { this.componentName = componentName; }

    public String getPartSerial() { return partSerial; }
    public void setPartSerial(String partSerial) { this.partSerial = partSerial; }

    public String getCondition() { return condition; }
    public void setCondition(String condition) { this.condition = condition; }

    public String getDisposition() { return disposition; }
    public void setDisposition(String disposition) { this.disposition = disposition; }
}
