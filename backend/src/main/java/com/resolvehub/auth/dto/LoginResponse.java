
package com.resolvehub.auth.dto;

public record LoginResponse(
        String accessToken,
        long expiresIn,
        UserResponse user
) {

    @Override
    public String toString() {
        return "LoginResponse[accessToken=REDACTED, expiresIn="
                + expiresIn + "]";
    }
}
