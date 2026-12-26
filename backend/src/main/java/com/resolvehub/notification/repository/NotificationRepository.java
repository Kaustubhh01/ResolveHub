package com.resolvehub.notification.repository;

import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import com.resolvehub.notification.entity.Notification;

public interface NotificationRepository
        extends JpaRepository<Notification, Long> {

    Page<Notification> findAllByRecipient_IdOrderByCreatedAtDescIdDesc(
            Long recipientId, Pageable pageable);

    Page<Notification>
        findAllByRecipient_IdAndReadAtIsNullOrderByCreatedAtDescIdDesc(
            Long recipientId, Pageable pageable);

    Optional<Notification> findByIdAndRecipient_Id(
            Long id, Long recipientId);

    long countByRecipient_IdAndReadAtIsNull(
            Long recipientId);

    boolean existsByRecipient_IdAndAuditEvent_Id(
            Long recipientId, Long auditEventId);
}