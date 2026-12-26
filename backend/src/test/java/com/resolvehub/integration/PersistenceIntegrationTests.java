package com.resolvehub.integration;

import static org.junit.jupiter.api.Assertions.*;

import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.Map;
import java.util.UUID;

import jakarta.persistence.EntityManager;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.domain.PageRequest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import com.resolvehub.team.entity.Team;
import com.resolvehub.team.repository.TeamRepository;

import com.resolvehub.user.entity.User;
import com.resolvehub.user.entity.Role;
import com.resolvehub.user.repository.UserRepository;

import com.resolvehub.category.entity.Category;
import com.resolvehub.category.repository.CategoryRepository;

import com.resolvehub.sla.entity.Priority;
import com.resolvehub.sla.entity.SlaPolicy;
import com.resolvehub.sla.entity.TicketSlaCycle;
import com.resolvehub.sla.repository.SlaPolicyRepository;
import com.resolvehub.sla.repository.TicketSlaCycleRepository;

import com.resolvehub.ticket.entity.*;
import com.resolvehub.ticket.repository.*;

import com.resolvehub.audit.entity.AuditEvent;
import com.resolvehub.audit.repository.AuditEventRepository;

import com.resolvehub.notification.entity.Notification;
import com.resolvehub.notification.repository.NotificationRepository;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class PersistenceIntegrationTests {

    @Autowired
    private TeamRepository teamRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private CategoryRepository categoryRepository;

    @Autowired
    private SlaPolicyRepository slaPolicyRepository;

    @Autowired
    private TicketRepository ticketRepository;

    @Autowired
    private TicketSlaCycleRepository cycleRepository;

    @Autowired
    private TicketCommentRepository commentRepository;

    @Autowired
    private AuditEventRepository auditRepository;

    @Autowired
    private NotificationRepository notificationRepository;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Autowired
    private EntityManager entityManager;

    @Test
    void completeTicketPersistenceWorkflow() {

        // Verify test database isolation
        String expectedDatabase = System.getProperty(
                "resolvehub.test.database", "resolvehub_test");

        String actualDatabase = jdbcTemplate.queryForObject(
                "SELECT DATABASE()", String.class);

        assertTrue(
                "resolvehub_test".equals(expectedDatabase)
                || "resolvehub_cloud_test".equals(expectedDatabase));

        assertEquals(expectedDatabase, actualDatabase);

        String suffix = UUID.randomUUID().toString();

        // 1. Create team
        Team team = new Team();
        team.setName("Test IT Support " + suffix);
        team = teamRepository.save(team);

        // 2. Create requester
        User employee = new User();
        employee.setEmail("employee-" + suffix + "@example.com");
        employee.setFullName("Test Employee");
        employee.setRole(Role.EMPLOYEE);
        employee.setPasswordHash("test-only-invalid-hash");
        employee = userRepository.save(employee);

        // Create support agent
        User agent = new User();
        agent.setEmail("agent-" + suffix + "@example.com");
        agent.setFullName("Test Agent");
        agent.setRole(Role.AGENT);
        agent.setPasswordHash("test-only-invalid-hash");
        agent.setTeam(team);
        agent = userRepository.save(agent);

        // 3. Create category
        Category category = new Category();
        category.setName("Hardware " + suffix);
        category.setDefaultTeam(team);
        category = categoryRepository.save(category);

        // 4. Retrieve SLA policy
        SlaPolicy policy = slaPolicyRepository
                .findByPriority(Priority.P1)
                .orElseThrow();

        assertEquals(240, policy.getTargetMinutes());

        // 5. Create ticket
        Ticket ticket = new Ticket();
        ticket.setRequester(employee);
        ticket.setCategory(category);
        ticket.setTeam(team);
        ticket.setTitle("Test network issue");
        ticket.setDescription("Unable to access network");
        ticket.setImpact(Impact.HIGH);
        ticket.setUrgency(Urgency.HIGH);
        ticket.setPriority(Priority.P1);
        ticket.setStatus(TicketStatus.OPEN);
        ticket = ticketRepository.save(ticket);

        // Assign agent
        ticket.setAssignee(agent);
        ticket.setStatus(TicketStatus.ASSIGNED);
        ticket = ticketRepository.save(ticket);

        // 6. Create SLA cycle
        LocalDateTime now = LocalDateTime.now(ZoneOffset.UTC);

        TicketSlaCycle cycle = new TicketSlaCycle();
        cycle.setTicket(ticket);
        cycle.setPolicy(policy);
        cycle.setCycleNo(1);
        cycle.setTargetMinutes(policy.getTargetMinutes());
        cycle.setStartedAt(now);
        cycle.setDueAt(now.plusMinutes(policy.getTargetMinutes()));

        cycleRepository.save(cycle);

        // 7. Create public and internal comments
        commentRepository.save(new TicketComment(
                ticket, employee,
                "Please investigate the issue.",
                CommentVisibility.PUBLIC));

        commentRepository.save(new TicketComment(
                ticket, agent,
                "Internal investigation started.",
                CommentVisibility.INTERNAL));

        // 8. Create audit event with JSON metadata
        AuditEvent event = new AuditEvent(
                ticket,
                agent,
                "TICKET_ASSIGNED",
                "TICKET",
                ticket.getId(),
                Map.of("status", "ASSIGNED"),
                "TEST_ASSIGNMENT:" + suffix);

        event = auditRepository.save(event);

        // 9. Create notification
        Notification notification = new Notification(
                agent,
                ticket,
                event,
                "A ticket has been assigned to you.");

        notification = notificationRepository.save(notification);

        // Force SQL execution and clear cached entities
        entityManager.flush();
        entityManager.clear();

        // Verify actual database retrieval
        assertTrue(teamRepository
                .findByNameIgnoreCase(team.getName())
                .isPresent());

        assertTrue(userRepository
                .findByEmailIgnoreCase(employee.getEmail())
                .isPresent());

        assertEquals(team.getId(),
                categoryRepository.findById(category.getId())
                        .orElseThrow()
                        .getDefaultTeam().getId());

        Ticket savedTicket = ticketRepository
                .findByIdAndRequester_Id(
                        ticket.getId(), employee.getId())
                .orElseThrow();

        assertEquals(TicketStatus.ASSIGNED,
                savedTicket.getStatus());

        assertEquals(agent.getId(),
                savedTicket.getAssignee().getId());

        assertNotNull(savedTicket.getVersion());

        assertTrue(cycleRepository
                .findByTicket_IdAndFinishedAtIsNull(ticket.getId())
                .isPresent());

        assertEquals(2L,
                commentRepository.countByTicket_Id(ticket.getId()));

        assertEquals(1L,
                commentRepository
                    .findAllByTicket_IdAndVisibilityOrderByCreatedAtAscIdAsc(
                        ticket.getId(),
                        CommentVisibility.PUBLIC,
                        PageRequest.of(0, 10))
                    .getTotalElements());

        AuditEvent savedEvent = auditRepository
                .findByEventKey(event.getEventKey())
                .orElseThrow();

        assertEquals("ASSIGNED",
                savedEvent.getMetadata().get("status"));

        assertEquals(1L,
                notificationRepository
                    .countByRecipient_IdAndReadAtIsNull(agent.getId()));

        Notification savedNotification = notificationRepository
                .findByIdAndRecipient_Id(
                        notification.getId(), agent.getId())
                .orElseThrow();

        assertFalse(savedNotification.isRead());

        savedNotification.markAsRead();
        notificationRepository.save(savedNotification);

        entityManager.flush();
        entityManager.clear();

        assertEquals(0L,
                notificationRepository
                    .countByRecipient_IdAndReadAtIsNull(agent.getId()));

        assertTrue(notificationRepository
                .findById(notification.getId())
                .orElseThrow()
                .isRead());
    }
}