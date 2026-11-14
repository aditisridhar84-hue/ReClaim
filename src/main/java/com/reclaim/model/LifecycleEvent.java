package com.reclaim.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "lifecycle_events")
public class LifecycleEvent {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "request_id", nullable = false)
    private LifecycleRequest request;

    @Column(name = "event_type", nullable = false)
    private String eventType; 
    // SUBMITTED, ACCEPTED, COLLECTED, DIAGNOSED, COMPONENTS_RECOVERED, PROCESSED, COMPLETED

    @Column(name = "actor_name")
    private String actorName;

    @Column(name = "actor_role")
    private String actorRole;

    @Column(name = "event_time", nullable = false)
    private LocalDateTime eventTime = LocalDateTime.now();

    @Column(length = 1000)
    private String notes;

    @Column(name = "evidence_ref")
    private String evidenceRef;

    public LifecycleEvent() {}

    public LifecycleEvent(LifecycleRequest request, String eventType, String actorName, String actorRole, String notes, String evidenceRef) {
        this.request = request;
        this.eventType = eventType;
        this.actorName = actorName;
        this.actorRole = actorRole;
        this.notes = notes;
        this.evidenceRef = evidenceRef;
        this.eventTime = LocalDateTime.now();
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public LifecycleRequest getRequest() { return request; }
    public void setRequest(LifecycleRequest request) { this.request = request; }

    public String getEventType() { return eventType; }
    public void setEventType(String eventType) { this.eventType = eventType; }

    public String getActorName() { return actorName; }
    public void setActorName(String actorName) { this.actorName = actorName; }

    public String getActorRole() { return actorRole; }
    public void setActorRole(String actorRole) { this.actorRole = actorRole; }

    public LocalDateTime getEventTime() { return eventTime; }
    public void setEventTime(LocalDateTime eventTime) { this.eventTime = eventTime; }

    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }

    public String getEvidenceRef() { return evidenceRef; }
    public void setEvidenceRef(String evidenceRef) { this.evidenceRef = evidenceRef; }
}
