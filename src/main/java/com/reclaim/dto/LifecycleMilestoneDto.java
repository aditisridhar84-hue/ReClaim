package com.reclaim.dto;

import java.util.ArrayList;
import java.util.List;

public class LifecycleMilestoneDto {
    private Long requestId;
    private String eventType; 
    // ACCEPTED, COLLECTED, RECEIVED, DIAGNOSED, COMPONENTS_RECOVERED, PROCESSED, COMPLETED
    private String actorName;
    private String actorRole;
    private String notes;
    private String evidenceRef;
    private List<RecoveredComponentDto> recoveredComponents = new ArrayList<>();

    public LifecycleMilestoneDto() {}

    public Long getRequestId() { return requestId; }
    public void setRequestId(Long requestId) { this.requestId = requestId; }

    public String getEventType() { return eventType; }
    public void setEventType(String eventType) { this.eventType = eventType; }

    public String getActorName() { return actorName; }
    public void setActorName(String actorName) { this.actorName = actorName; }

    public String getActorRole() { return actorRole; }
    public void setActorRole(String actorRole) { this.actorRole = actorRole; }

    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }

    public String getEvidenceRef() { return evidenceRef; }
    public void setEvidenceRef(String evidenceRef) { this.evidenceRef = evidenceRef; }

    public List<RecoveredComponentDto> getRecoveredComponents() { return recoveredComponents; }
    public void setRecoveredComponents(List<RecoveredComponentDto> recoveredComponents) { this.recoveredComponents = recoveredComponents; }
}
