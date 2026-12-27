
package com.resolvehub.common.exception;

public class LoginRateLimitException
        extends RuntimeException {

    private static final long serialVersionUID = 1L;

    private final long retryAfterSeconds;

    public LoginRateLimitException(long retryAfterSeconds) {

        super("Too many login attempts");

        this.retryAfterSeconds = retryAfterSeconds;
    }

    public long getRetryAfterSeconds() {
        return retryAfterSeconds;
    }
}
