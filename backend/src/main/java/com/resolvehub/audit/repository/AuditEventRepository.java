package com.resolvehub.audit.repository;

import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import com.resolvehub.audit.entity.AuditEvent;

public interface AuditEventRepository
        extends JpaRepository<AuditEvent, Long> {

    Page<AuditEvent> findAllByTicket_IdOrderByCreatedAtAscIdAsc(
            Long ticketId, Pageable pageable);

    Page<AuditEvent> findAllByOrderByCreatedAtDescIdDesc(
            Pageable pageable);

    Page<AuditEvent> findAllByActor_IdOrderByCreatedAtDescIdDesc(
            Long actorId, Pageable pageable);

    Page<AuditEvent> findAllByEventTypeOrderByCreatedAtDescIdDesc(
            String eventType, Pageable pageable);

    Optional<AuditEvent> findByEventKey(String eventKey);

    boolean existsByEventKey(String eventKey);
}