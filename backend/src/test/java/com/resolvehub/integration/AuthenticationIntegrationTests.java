package com.resolvehub.integration;

import static org.hamcrest.Matchers.containsString;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicInteger;

import jakarta.persistence.EntityManager;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.transaction.annotation.Transactional;

import com.resolvehub.user.entity.Role;
import com.resolvehub.user.entity.User;
import com.resolvehub.user.repository.UserRepository;

import tools.jackson.databind.json.JsonMapper;

@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:mysql://localhost:3306/resolvehub_test",
        "spring.flyway.url=jdbc:mysql://localhost:3306/resolvehub_test"
})
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
public class AuthenticationIntegrationTests {

    private static final String LOGIN_URL =
            "/api/v1/auth/login";

    private static final String ME_URL =
            "/api/v1/auth/me";

    // Fictional credentials for automated tests only.
    private static final String TEST_PASSWORD =
            "ResolveHub-Integration-Test!2026";

    private static final AtomicInteger IP_SEQUENCE =
            new AtomicInteger();

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Autowired
    private EntityManager entityManager;

    @Autowired
    private JsonMapper jsonMapper;

    private String testEmail;

    private String clientIp;

    @BeforeEach
    void setUp() {

        // Safety check: never create test users in development
        // or production databases.
        String database = jdbcTemplate.queryForObject(
                "SELECT DATABASE()",
                String.class
        );

        assertEquals(
                "resolvehub_test",
                database,
                "Authentication tests must run against resolvehub_test"
        );

        testEmail = "auth-" + UUID.randomUUID()
                + "@resolvehub.test";

        clientIp = "192.0.2."
                + IP_SEQUENCE.incrementAndGet();
    }

    private User createUser(boolean active) {

        User user = new User();

        user.setEmail(testEmail);
        user.setFullName("Authentication Test User");
        user.setPasswordHash(
                passwordEncoder.encode(TEST_PASSWORD)
        );
        user.setRole(Role.ADMIN);
        user.setActive(active);

        return userRepository.saveAndFlush(user);
    }

    private ResultActions login(
            String email,
            String password) throws Exception {

        String requestBody =
                jsonMapper.writeValueAsString(
                        Map.of(
                                "email", email,
                                "password", password
                        )
                );

        return mockMvc.perform(
                post(LOGIN_URL)
                        .with(request -> {
                            request.setRemoteAddr(clientIp);
                            return request;
                        })
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody)
        );
    }

    private String loginAndGetToken() throws Exception {

        MvcResult result = login(
                testEmail,
                TEST_PASSWORD
        )
                .andExpect(status().isOk())
                .andExpect(
                        jsonPath("$.accessToken").isNotEmpty()
                )
                .andReturn();

        return jsonMapper.readTree(
                result.getResponse().getContentAsString()
        ).get("accessToken").asText();
    }

    // --------------------------------------------------
    // TEST 1: Public health endpoint
    // --------------------------------------------------

    @Test
    void allowsPublicHealthEndpoint() throws Exception {

        mockMvc.perform(get("/actuator/health"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("UP"));
    }

    // --------------------------------------------------
    // TEST 2: Successful login and current-user endpoint
    // --------------------------------------------------

    @Test
    void logsInAndReturnsCurrentUser() throws Exception {

        User user = createUser(true);

        MvcResult result = login(
                "  " + testEmail.toUpperCase(
                        java.util.Locale.ROOT
                ) + "  ",
                TEST_PASSWORD
        )
                .andExpect(status().isOk())
                .andExpect(
                        jsonPath("$.accessToken").isNotEmpty()
                )
                .andExpect(
                        jsonPath("$.expiresIn").value(1800)
                )
                .andExpect(
                        jsonPath("$.user.email").value(testEmail)
                )
                .andExpect(
                        jsonPath("$.user.role").value("ADMIN")
                )
                .andExpect(
                        jsonPath("$.user.passwordHash").doesNotExist()
                )
                .andExpect(
                        jsonPath("$.user.password").doesNotExist()
                )
                .andExpect(
                        header().string(
                                HttpHeaders.CACHE_CONTROL,
                                containsString("no-store")
                        )
                )
                .andReturn();

        String token = jsonMapper.readTree(
                result.getResponse().getContentAsString()
        ).get("accessToken").asText();

        assertFalse(token.isBlank());

        mockMvc.perform(
                get(ME_URL)
                        .header(
                                HttpHeaders.AUTHORIZATION,
                                "Bearer " + token
                        )
        )
                .andExpect(status().isOk())
                .andExpect(
                        jsonPath("$.id").value(
                                user.getId().intValue()
                        )
                )
                .andExpect(
                        jsonPath("$.email").value(testEmail)
                )
                .andExpect(
                        jsonPath("$.fullName")
                                .value("Authentication Test User")
                )
                .andExpect(
                        jsonPath("$.role").value("ADMIN")
                )
                .andExpect(
                        jsonPath("$.passwordHash").doesNotExist()
                )
                .andExpect(
                        jsonPath("$.password").doesNotExist()
                );
    }

    // --------------------------------------------------
    // TEST 3: Incorrect password
    // --------------------------------------------------

    @Test
    void rejectsIncorrectPassword() throws Exception {

        createUser(true);

        login(testEmail, "IncorrectPassword!2026")
                .andExpect(status().isUnauthorized())
                .andExpect(
                        jsonPath("$.code")
                                .value("INVALID_CREDENTIALS")
                )
                .andExpect(
                        jsonPath("$.message")
                                .value("Invalid email or password")
                )
                .andExpect(
                        jsonPath("$.traceId").isNotEmpty()
                );
    }

    // --------------------------------------------------
    // TEST 4: Unknown user
    // --------------------------------------------------

    @Test
    void rejectsUnknownUser() throws Exception {

        login(testEmail, TEST_PASSWORD)
                .andExpect(status().isUnauthorized())
                .andExpect(
                        jsonPath("$.code")
                                .value("INVALID_CREDENTIALS")
                )
                .andExpect(
                        jsonPath("$.message")
                                .value("Invalid email or password")
                );
    }

    // --------------------------------------------------
    // TEST 5: Inactive user
    // --------------------------------------------------

    @Test
    void rejectsInactiveUser() throws Exception {

        createUser(false);

        login(testEmail, TEST_PASSWORD)
                .andExpect(status().isUnauthorized())
                .andExpect(
                        jsonPath("$.code")
                                .value("INVALID_CREDENTIALS")
                )
                .andExpect(
                        jsonPath("$.message")
                                .value("Invalid email or password")
                );
    }

    // --------------------------------------------------
    // TEST 6: Request validation
    // --------------------------------------------------

    @Test
    void rejectsInvalidRequestFields() throws Exception {

        login("invalid-email", "")
                .andExpect(status().isBadRequest())
                .andExpect(
                        jsonPath("$.code")
                                .value("VALIDATION_ERROR")
                )
                .andExpect(
                        jsonPath("$.fieldErrors.email").exists()
                )
                .andExpect(
                        jsonPath("$.fieldErrors.password").exists()
                )
                .andExpect(
                        jsonPath("$.traceId").isNotEmpty()
                );
    }

    // --------------------------------------------------
    // TEST 7: Malformed JSON
    // --------------------------------------------------

    @Test
    void rejectsMalformedJson() throws Exception {

        mockMvc.perform(
                post(LOGIN_URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{invalid-json")
        )
                .andExpect(status().isBadRequest())
                .andExpect(
                        jsonPath("$.code")
                                .value("INVALID_REQUEST")
                );
    }

    // --------------------------------------------------
    // TEST 8: Missing access token
    // --------------------------------------------------

    @Test
    void rejectsMissingAccessToken() throws Exception {

        mockMvc.perform(get(ME_URL))
                .andExpect(status().isUnauthorized())
                .andExpect(
                        jsonPath("$.code").value("UNAUTHORIZED")
                )
                .andExpect(
                        header().string(
                                HttpHeaders.WWW_AUTHENTICATE,
                                containsString("Bearer")
                        )
                );
    }

    // --------------------------------------------------
    // TEST 9: Invalid access token
    // --------------------------------------------------

    @Test
    void rejectsInvalidAccessToken() throws Exception {

        mockMvc.perform(
                get(ME_URL)
                        .header(
                                HttpHeaders.AUTHORIZATION,
                                "Bearer invalid-jwt-token"
                        )
        )
                .andExpect(status().isUnauthorized())
                .andExpect(
                        jsonPath("$.code").value("INVALID_TOKEN")
                );
    }

    // --------------------------------------------------
    // TEST 10: Current role is loaded from the database
    // --------------------------------------------------

    @Test
    void reflectsRoleChangesAfterTokenIssuance()
            throws Exception {

        User user = createUser(true);

        String token = loginAndGetToken();

        user.setRole(Role.EMPLOYEE);

        userRepository.saveAndFlush(user);

        entityManager.clear();

        mockMvc.perform(
                get(ME_URL)
                        .header(
                                HttpHeaders.AUTHORIZATION,
                                "Bearer " + token
                        )
        )
                .andExpect(status().isOk())
                .andExpect(
                        jsonPath("$.role").value("EMPLOYEE")
                );
    }

    // --------------------------------------------------
    // TEST 11: Disabled account loses access
    // --------------------------------------------------

    @Test
    void rejectsTokenAfterAccountIsDisabled()
            throws Exception {

        User user = createUser(true);

        String token = loginAndGetToken();

        user.setActive(false);

        userRepository.saveAndFlush(user);

        entityManager.clear();

        mockMvc.perform(
                get(ME_URL)
                        .header(
                                HttpHeaders.AUTHORIZATION,
                                "Bearer " + token
                        )
        )
                .andExpect(status().isUnauthorized())
                .andExpect(
                        jsonPath("$.code").value("INVALID_TOKEN")
                );
    }

    // --------------------------------------------------
    // TEST 12: Login rate limiting
    // --------------------------------------------------

    @Test
    @DirtiesContext(
            methodMode = DirtiesContext.MethodMode.BEFORE_METHOD
    )
    void rejectsExcessiveLoginAttempts() throws Exception {

        for (int i = 0; i < 5; i++) {

            login(testEmail, TEST_PASSWORD)
                    .andExpect(status().isUnauthorized())
                    .andExpect(
                            jsonPath("$.code")
                                    .value("INVALID_CREDENTIALS")
                    );
        }

        MvcResult result = login(
                testEmail,
                TEST_PASSWORD
        )
                .andExpect(status().isTooManyRequests())
                .andExpect(
                        jsonPath("$.code")
                                .value("RATE_LIMIT_EXCEEDED")
                )
                .andExpect(
                        header().exists(HttpHeaders.RETRY_AFTER)
                )
                .andReturn();

        long retryAfter = Long.parseLong(
                result.getResponse()
                        .getHeader(HttpHeaders.RETRY_AFTER)
        );

        assertTrue(
                retryAfter >= 1 && retryAfter <= 60
        );
    }
}