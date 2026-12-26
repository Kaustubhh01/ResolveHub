package com.resolvehub.ticket.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import com.resolvehub.ticket.entity.TicketComment;
import com.resolvehub.ticket.entity.CommentVisibility;

public interface TicketCommentRepository
        extends JpaRepository<TicketComment, Long> {

    Page<TicketComment> findAllByTicket_IdOrderByCreatedAtAscIdAsc(
            Long ticketId, Pageable pageable);

    Page<TicketComment>
        findAllByTicket_IdAndVisibilityOrderByCreatedAtAscIdAsc(
            Long ticketId,
            CommentVisibility visibility,
            Pageable pageable);

    long countByTicket_Id(Long ticketId);
}