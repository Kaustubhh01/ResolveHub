
package com.resolvehub.security.ratelimit;

import java.time.Duration;
import java.util.concurrent.atomic.AtomicLong;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.resolvehub.common.exception.LoginRateLimitException;

import static org.junit.jupiter.api.Assertions.*;

class LoginRateLimiterTests {

    private AtomicLong clock;
    private LoginRateLimiter rateLimiter;

    @BeforeEach
    void setUp() {

        clock = new AtomicLong(0);

        rateLimiter = new LoginRateLimiter(
                clock::get
        );
    }

    @Test
    void allowsFiveAccountAttemptsAndRejectsSixth() {

        for (int i = 0; i < 5; i++) {

            assertDoesNotThrow(() ->
                    rateLimiter.checkAllowed(
                            "127.0.0.1",
                            "admin@resolvehub.test"
                    )
            );
        }

        assertThrows(
                LoginRateLimitException.class,
                () -> rateLimiter.checkAllowed(
                        "127.0.0.1",
                        "admin@resolvehub.test"
                )
        );
    }

    @Test
    void normalizesEmailAcrossDifferentIpAddresses() {

        for (int i = 1; i <= 5; i++) {

            rateLimiter.checkAllowed(
                    "192.0.2." + i,
                    " ADMIN@RESOLVEHUB.TEST "
            );
        }

        assertThrows(
                LoginRateLimitException.class,
                () -> rateLimiter.checkAllowed(
                        "192.0.2.6",
                        "admin@resolvehub.test"
                )
        );
    }

    @Test
    void rejectsExcessiveAttemptsFromSingleIp() {

        for (int i = 0; i < 15; i++) {

            rateLimiter.checkAllowed(
                    "127.0.0.1",
                    "user" + i + "@resolvehub.test"
            );
        }

        assertThrows(
                LoginRateLimitException.class,
                () -> rateLimiter.checkAllowed(
                        "127.0.0.1",
                        "another@resolvehub.test"
                )
        );
    }

    @Test
    void enforcesGlobalLimitAcrossMultipleAccountsAndIps() {

        for (int i = 1; i <= 60; i++) {

            rateLimiter.checkAllowed(
                    "192.0.2." + i,
                    "user" + i + "@resolvehub.test"
            );
        }

        assertThrows(
                LoginRateLimitException.class,
                () -> rateLimiter.checkAllowed(
                        "192.0.2.61",
                        "another@resolvehub.test"
                )
        );
    }

    @Test
    void resetsLimitsAfterWindowExpires() {

        for (int i = 0; i < 5; i++) {

            rateLimiter.checkAllowed(
                    "127.0.0.1",
                    "admin@resolvehub.test"
            );
        }

        assertThrows(
                LoginRateLimitException.class,
                () -> rateLimiter.checkAllowed(
                        "127.0.0.1",
                        "admin@resolvehub.test"
                )
        );

        clock.addAndGet(
                Duration.ofSeconds(60).toNanos()
        );

        assertDoesNotThrow(() ->
                rateLimiter.checkAllowed(
                        "127.0.0.1",
                        "admin@resolvehub.test"
                )
        );
    }

    @Test
    void calculatesRetryAfterSecondsCorrectly() {

        for (int i = 0; i < 5; i++) {

            rateLimiter.checkAllowed(
                    "127.0.0.1",
                    "admin@resolvehub.test"
            );
        }

        clock.addAndGet(
                Duration.ofSeconds(15).toNanos()
        );

        LoginRateLimitException exception =
                assertThrows(
                        LoginRateLimitException.class,
                        () -> rateLimiter.checkAllowed(
                                "127.0.0.1",
                                "admin@resolvehub.test"
                        )
                );

        assertEquals(
                45,
                exception.getRetryAfterSeconds()
        );
    }

    @Test
    void rejectedAttemptsDoNotConsumeOtherAccountQuota() {

        for (int i = 0; i < 5; i++) {

            rateLimiter.checkAllowed(
                    "127.0.0.1",
                    "admin@resolvehub.test"
            );
        }

        for (int i = 0; i < 100; i++) {

            assertThrows(
                    LoginRateLimitException.class,
                    () -> rateLimiter.checkAllowed(
                            "127.0.0.1",
                            "admin@resolvehub.test"
                    )
            );
        }

        assertDoesNotThrow(() ->
                rateLimiter.checkAllowed(
                        "127.0.0.1",
                        "employee@resolvehub.test"
                )
        );
    }
}
