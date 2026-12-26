package com.resolvehub.sla.entity;

import java.time.LocalDateTime;

import jakarta.persistence.*;

import com.resolvehub.ticket.entity.Ticket;

@Entity
@Table(name = "ticket_sla_cycles")
public class TicketSlaCycle {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "ticket_id", nullable = false)
    private Ticket ticket;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "policy_id", nullable = false)
    private SlaPolicy policy;

    @Column(name = "cycle_no", nullable = false)
    private int cycleNo;

    @Column(name = "target_minutes", nullable = false)
    private int targetMinutes;

    @Column(name = "started_at", nullable = false)
    private LocalDateTime startedAt;

    @Column(name = "due_at", nullable = false)
    private LocalDateTime dueAt;

    @Column(name = "breached_at")
    private LocalDateTime breachedAt;

    @Column(name = "finished_at")
    private LocalDateTime finishedAt;

    public TicketSlaCycle() {
    }

    public Long getId() {
        return id;
    }

    public Ticket getTicket() {
        return ticket;
    }

    public void setTicket(Ticket ticket) {
        this.ticket = ticket;
    }

    public SlaPolicy getPolicy() {
        return policy;
    }

    public void setPolicy(SlaPolicy policy) {
        this.policy = policy;
    }

    public int getCycleNo() {
        return cycleNo;
    }

    public void setCycleNo(int cycleNo) {
        this.cycleNo = cycleNo;
    }

    public int getTargetMinutes() {
        return targetMinutes;
    }

    public void setTargetMinutes(int targetMinutes) {
        this.targetMinutes = targetMinutes;
    }

    public LocalDateTime getStartedAt() {
        return startedAt;
    }

    public void setStartedAt(LocalDateTime startedAt) {
        this.startedAt = startedAt;
    }

    public LocalDateTime getDueAt() {
        return dueAt;
    }

    public void setDueAt(LocalDateTime dueAt) {
        this.dueAt = dueAt;
    }

    public LocalDateTime getBreachedAt() {
        return breachedAt;
    }

    public void setBreachedAt(LocalDateTime breachedAt) {
        this.breachedAt = breachedAt;
    }

    public LocalDateTime getFinishedAt() {
        return finishedAt;
    }

    public void setFinishedAt(LocalDateTime finishedAt) {
        this.finishedAt = finishedAt;
    }
}