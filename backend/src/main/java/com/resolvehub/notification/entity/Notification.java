package com.resolvehub.notification.entity;

import java.time.LocalDateTime;
import java.time.ZoneOffset;

import jakarta.persistence.*;

import com.resolvehub.user.entity.User;
import com.resolvehub.ticket.entity.Ticket;
import com.resolvehub.audit.entity.AuditEvent;

@Entity
@Table(name = "notifications")
public class Notification {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "recipient_id",
            nullable = false, updatable = false)
    private User recipient;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "ticket_id", updatable = false)
    private Ticket ticket;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "audit_event_id",
            nullable = false, updatable = false)
    private AuditEvent auditEvent;

    @Column(nullable = false, length = 300, updatable = false)
    private String message;

    @Column(name = "read_at")
    private LocalDateTime readAt;

    @Column(name = "created_at",
            nullable = false, updatable = false)
    private LocalDateTime createdAt;

    protected Notification() {
    }

    public Notification(
            User recipient,
            Ticket ticket,
            AuditEvent auditEvent,
            String message) {

        this.recipient = recipient;
        this.ticket = ticket;
        this.auditEvent = auditEvent;
        this.message = message;
    }

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now(ZoneOffset.UTC);
    }

    public void markAsRead() {
        if (readAt == null) {
            readAt = LocalDateTime.now(ZoneOffset.UTC);
        }
    }

    public Long getId() {
        return id;
    }

    public User getRecipient() {
        return recipient;
    }

    public Ticket getTicket() {
        return ticket;
    }

    public AuditEvent getAuditEvent() {
        return auditEvent;
    }

    public String getMessage() {
        return message;
    }

    public LocalDateTime getReadAt() {
        return readAt;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public boolean isRead() {
        return readAt != null;
    }
}