package com.resolvehub;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;

@SpringBootTest
@ActiveProfiles("test")
class BackendApplicationTests {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Test
    void contextLoads() {

        String databaseName = jdbcTemplate.queryForObject(
                "SELECT DATABASE()", String.class);

        assertEquals("resolvehub_test", databaseName);
    }

    @Test
    void flywayMigrationsAreSuccessful() {

        Integer successfulMigrations = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM flyway_schema_history "
                + "WHERE success = 1",
                Integer.class);

        assertEquals(4, successfulMigrations);
    }
}