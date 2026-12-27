
package com.resolvehub.security.ratelimit;

import java.time.Duration;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.function.LongSupplier;

import org.springframework.stereotype.Component;

import com.resolvehub.common.exception.LoginRateLimitException;

@Component
public class LoginRateLimiter {

    private static final int ACCOUNT_LIMIT = 5;
    private static final int IP_LIMIT = 15;
    private static final int GLOBAL_LIMIT = 60;

    private static final long WINDOW_NANOS =
            Duration.ofSeconds(60).toNanos();

    private final Map<String, Integer> accountAttempts =
            new HashMap<>();

    private final Map<String, Integer> ipAttempts =
            new HashMap<>();

    private final LongSupplier nanoTime;

    private long windowStarted;
    private int globalAttempts;

    public LoginRateLimiter() {
        this(System::nanoTime);
    }

    LoginRateLimiter(LongSupplier nanoTime) {

        this.nanoTime = nanoTime;

        this.windowStarted = nanoTime.getAsLong();
    }

    public synchronized void checkAllowed(
            String ipAddress,
            String email) {

        long now = nanoTime.getAsLong();

        long elapsed = now - windowStarted;

        if (elapsed >= WINDOW_NANOS) {

            accountAttempts.clear();
            ipAttempts.clear();

            globalAttempts = 0;
            windowStarted = now;

            elapsed = 0;
        }

        String normalizedEmail =
                email.strip().toLowerCase(Locale.ROOT);

        int accountCount = accountAttempts.getOrDefault(
                normalizedEmail,
                0
        );

        int ipCount = ipAttempts.getOrDefault(
                ipAddress,
                0
        );

        if (accountCount >= ACCOUNT_LIMIT
                || ipCount >= IP_LIMIT
                || globalAttempts >= GLOBAL_LIMIT) {

            long remainingNanos = WINDOW_NANOS - elapsed;

            long retryAfterSeconds = Math.max(
                    1,
                    (remainingNanos + 999_999_999L)
                            / 1_000_000_000L
            );

            throw new LoginRateLimitException(
                    retryAfterSeconds
            );
        }

        accountAttempts.put(
                normalizedEmail,
                accountCount + 1
        );

        ipAttempts.put(
                ipAddress,
                ipCount + 1
        );

        globalAttempts++;
    }
}
