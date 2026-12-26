package com.resolvehub.sla.repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import com.resolvehub.sla.entity.TicketSlaCycle;

public interface TicketSlaCycleRepository
        extends JpaRepository<TicketSlaCycle, Long> {

    Optional<TicketSlaCycle> findByTicket_IdAndFinishedAtIsNull(
            Long ticketId);

    Optional<TicketSlaCycle> findFirstByTicket_IdOrderByCycleNoDesc(
            Long ticketId);

    Page<TicketSlaCycle> findAllByTicket_IdOrderByCycleNoDesc(
            Long ticketId, Pageable pageable);

    List<TicketSlaCycle>
        findAllByFinishedAtIsNullAndBreachedAtIsNullAndDueAtLessThanEqual(
            LocalDateTime now, Pageable pageable);

    long countByBreachedAtIsNotNull();

    long countByFinishedAtIsNull();
}