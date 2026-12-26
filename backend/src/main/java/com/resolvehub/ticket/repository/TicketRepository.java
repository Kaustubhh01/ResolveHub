package com.resolvehub.ticket.repository;

import java.util.Collection;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import com.resolvehub.ticket.entity.Ticket;
import com.resolvehub.ticket.entity.TicketStatus;

public interface TicketRepository
        extends JpaRepository<Ticket, Long>,
                JpaSpecificationExecutor<Ticket> {

    Page<Ticket> findAllByRequester_Id(
            Long requesterId, Pageable pageable);

    Page<Ticket> findAllByAssignee_Id(
            Long assigneeId, Pageable pageable);

    Page<Ticket> findAllByTeam_Id(
            Long teamId, Pageable pageable);

    Optional<Ticket> findByIdAndRequester_Id(
            Long id, Long requesterId);

    Optional<Ticket> findByIdAndAssignee_Id(
            Long id, Long assigneeId);

    Optional<Ticket> findByIdAndTeam_Id(
            Long id, Long teamId);

    long countByStatus(TicketStatus status);

    long countByTeam_IdAndStatus(
            Long teamId, TicketStatus status);

    boolean existsByAssignee_IdAndStatusIn(
            Long assigneeId, Collection<TicketStatus> statuses);
}