
package com.resolvehub.integration;

import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.UUID;

import jakarta.persistence.EntityManager;

import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import com.resolvehub.user.entity.Role;
import com.resolvehub.user.entity.User;
import com.resolvehub.user.repository.UserRepository;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class UtcTimestampIntegrationTests {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Autowired
    private EntityManager entityManager;

    @Test
    void storesAndReadsUtcTimestampsCorrectly() {

        // Ensure we are using the local test database.
        String database = jdbcTemplate.queryForObject(
                "SELECT DATABASE()", String.class);

        assertEquals("resolvehub_test", database);

        // Capture UTC time before persistence.
        LocalDateTime before =
                LocalDateTime.now(ZoneOffset.UTC);

        User user = new User();

        user.setEmail(
                "utc-" + UUID.randomUUID() + "@resolvehub.test");

        user.setFullName("UTC Integration Test");
        user.setPasswordHash("test-only-hash");
        user.setRole(Role.EMPLOYEE);
        user.setActive(true);

        userRepository.saveAndFlush(user);

        LocalDateTime after =
                LocalDateTime.now(ZoneOffset.UTC);

        // Read the stored timestamp directly from MySQL.
        String rawCreatedAt = jdbcTemplate.queryForObject(
                """
                SELECT DATE_FORMAT(
                    created_at,
                    '%Y-%m-%dT%H:%i:%s.%f'
                )
                FROM users
                WHERE id = ?
                """,
                String.class,
                user.getId()
        );

        assertNotNull(rawCreatedAt);

        LocalDateTime storedCreatedAt =
                LocalDateTime.parse(rawCreatedAt);

        // Allow a small tolerance for timestamp precision.
        assertFalse(
                storedCreatedAt.isBefore(before.minusSeconds(1)),
                "Stored timestamp is earlier than expected UTC time"
        );

        assertFalse(
                storedCreatedAt.isAfter(after.plusSeconds(1)),
                "Stored timestamp is later than expected UTC time"
        );

        // Clear the persistence context and reload from MySQL.
        Long userId = user.getId();

        entityManager.clear();

        User reloadedUser = userRepository.findById(userId)
                .orElseThrow();

        assertEquals(
                storedCreatedAt,
                reloadedUser.getCreatedAt()
        );

        assertEquals(
                reloadedUser.getCreatedAt(),
                reloadedUser.getUpdatedAt()
        );

        System.out.println("Expected UTC time: " + before);
        System.out.println("Stored MySQL UTC time: " + storedCreatedAt);
        System.out.println("Reloaded Java UTC time: "
                + reloadedUser.getCreatedAt());
    }
}
