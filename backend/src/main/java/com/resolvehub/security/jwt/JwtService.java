
package com.resolvehub.security.jwt;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;

import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;

import org.springframework.stereotype.Service;

import com.resolvehub.security.principal.UserPrincipal;

@Service
public class JwtService {

    private final JwtEncoder jwtEncoder;
    private final String issuer;
    private final String audience;
    private final long accessTokenTtlSeconds;

    public JwtService(
            JwtEncoder jwtEncoder,
            @Value("${resolvehub.security.jwt.issuer}")
            String issuer,
            @Value("${resolvehub.security.jwt.audience}")
            String audience,
            @Value("${resolvehub.security.jwt.access-token-ttl-seconds}")
            long accessTokenTtlSeconds) {

        if (issuer.isBlank() || audience.isBlank()) {
            throw new IllegalStateException(
                    "JWT issuer and audience are required."
            );
        }

        if (accessTokenTtlSeconds <= 0
                || accessTokenTtlSeconds > 1800) {

            throw new IllegalStateException(
                    "JWT lifetime must be between 1 and 1800 seconds."
            );
        }

        this.jwtEncoder = jwtEncoder;
        this.issuer = issuer;
        this.audience = audience;
        this.accessTokenTtlSeconds = accessTokenTtlSeconds;
    }

    public String generateAccessToken(UserPrincipal principal) {

        Objects.requireNonNull(principal, "User principal is required");

        if (principal.id() <= 0) {
            throw new IllegalArgumentException(
                    "A valid user ID is required."
            );
        }

        Instant now = Instant.now()
                .truncatedTo(ChronoUnit.SECONDS);

        JwtClaimsSet claims = JwtClaimsSet.builder()
                .issuer(issuer)
                .subject(principal.id().toString())
                .audience(List.of(audience))
                .issuedAt(now)
                .notBefore(now)
                .expiresAt(
                        now.plusSeconds(accessTokenTtlSeconds)
                )
                .id(UUID.randomUUID().toString())
                .build();

        JwsHeader header = JwsHeader
                .with(MacAlgorithm.HS256)
                .type("JWT")
                .build();

        return jwtEncoder.encode(
                JwtEncoderParameters.from(header, claims)
        ).getTokenValue();
    }

    public long getAccessTokenTtlSeconds() {
        return accessTokenTtlSeconds;
    }
}
