package com.resolvehub.audit.entity;

import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

import jakarta.persistence.*;

import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import com.resolvehub.ticket.entity.Ticket;
import com.resolvehub.user.entity.User;

@Entity
@Table(name = "audit_events")
public class AuditEvent {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "ticket_id", updatable = false)
    private Ticket ticket;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "actor_id", updatable = false)
    private User actor;

    @Column(name = "event_type", nullable = false,
            length = 40, updatable = false)
    private String eventType;

    @Column(name = "target_type", nullable = false,
            length = 30, updatable = false)
    private String targetType;

    @Column(name = "target_id", nullable = false,
            updatable = false)
    private Long targetId;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(nullable = false, columnDefinition = "JSON",
            updatable = false)
    private Map<String, Object> metadata = new LinkedHashMap<>();

    @Column(name = "event_key", unique = true,
            length = 150, updatable = false)
    private String eventKey;

    @Column(name = "created_at", nullable = false,
            updatable = false)
    private LocalDateTime createdAt;

    protected AuditEvent() {
    }

    public AuditEvent(
            Ticket ticket,
            User actor,
            String eventType,
            String targetType,
            Long targetId,
            Map<String, Object> metadata,
            String eventKey) {

        this.ticket = ticket;
        this.actor = actor;
        this.eventType = eventType;
        this.targetType = targetType;
        this.targetId = targetId;
        this.metadata = new LinkedHashMap<>(metadata);
        this.eventKey = eventKey;
    }

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now(ZoneOffset.UTC);
    }

    public Long getId() {
        return id;
    }

    public Ticket getTicket() {
        return ticket;
    }

    public User getActor() {
        return actor;
    }

    public String getEventType() {
        return eventType;
    }

    public String getTargetType() {
        return targetType;
    }

    public Long getTargetId() {
        return targetId;
    }

    public Map<String, Object> getMetadata() {
        return Collections.unmodifiableMap(metadata);
    }

    public String getEventKey() {
        return eventKey;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
}