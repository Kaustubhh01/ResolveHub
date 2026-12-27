
package com.resolvehub.security.jwt;

import java.time.Duration;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Arrays;
import java.util.List;

import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.springframework.security.oauth2.jose.jws.MacAlgorithm;

import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.security.oauth2.jwt.JwtException;

import com.resolvehub.security.config.JwtConfig;
import com.resolvehub.security.principal.UserPrincipal;
import com.resolvehub.user.entity.Role;

import static org.junit.jupiter.api.Assertions.*;

class JwtServiceTests {

    private static final String TEST_SECRET =
            "AAECAwQFBgcICQoLDA0ODxAREhMUFRYXGBkaGxwdHh8=";

    private static final String ISSUER =
            "resolvehub-test";

    private static final String AUDIENCE =
            "resolvehub-test-api";

    private JwtConfig jwtConfig;
    private JwtEncoder jwtEncoder;
    private JwtDecoder jwtDecoder;
    private JwtService jwtService;
    private UserPrincipal principal;

    @BeforeEach
    void setUp() {

        jwtConfig = new JwtConfig();

        SecretKey signingKey =
                jwtConfig.jwtSigningKey(TEST_SECRET);

        jwtEncoder = jwtConfig.jwtEncoder(signingKey);

        jwtDecoder = jwtConfig.jwtDecoder(
                signingKey,
                ISSUER,
                AUDIENCE
        );

        jwtService = new JwtService(
                jwtEncoder,
                ISSUER,
                AUDIENCE,
                1800
        );

        principal = new UserPrincipal(
                1L,
                "admin@resolvehub.test",
                "Test Administrator",
                Role.ADMIN,
                null
        );
    }

    private String sign(JwtClaimsSet claims) {

        JwsHeader header = JwsHeader
                .with(MacAlgorithm.HS256)
                .type("JWT")
                .build();

        return jwtEncoder.encode(
                JwtEncoderParameters.from(header, claims)
        ).getTokenValue();
    }

    private JwtClaimsSet.Builder standardClaims() {

        Instant now = Instant.now()
                .truncatedTo(ChronoUnit.SECONDS);

        return JwtClaimsSet.builder()
                .issuer(ISSUER)
                .audience(List.of(AUDIENCE))
                .subject("1")
                .issuedAt(now)
                .notBefore(now);
    }

    @Test
    void generatesAndValidatesAccessToken() {

        String token =
                jwtService.generateAccessToken(principal);

        Jwt decoded = jwtDecoder.decode(token);

        assertEquals("1", decoded.getSubject());

        assertEquals(
                ISSUER,
                decoded.getClaimAsString("iss")
        );

        assertTrue(
                decoded.getAudience().contains(AUDIENCE)
        );

        assertEquals(
                1800,
                Duration.between(
                        decoded.getIssuedAt(),
                        decoded.getExpiresAt()
                ).toSeconds()
        );

        assertEquals("HS256",
                decoded.getHeaders().get("alg"));

        assertNotNull(decoded.getId());

        assertFalse(decoded.getClaims().containsKey("email"));
        assertFalse(decoded.getClaims().containsKey("role"));
        assertFalse(decoded.getClaims().containsKey("password"));
        assertFalse(decoded.getClaims().containsKey("passwordHash"));

        assertEquals(1800,
                jwtService.getAccessTokenTtlSeconds());
    }

    @Test
    void generatesUniqueTokens() {

        String first =
                jwtService.generateAccessToken(principal);

        String second =
                jwtService.generateAccessToken(principal);

        assertNotEquals(first, second);

        assertNotEquals(
                jwtDecoder.decode(first).getId(),
                jwtDecoder.decode(second).getId()
        );
    }

    @Test
    void rejectsExpiredToken() {

        Instant now = Instant.now();

        JwtClaimsSet claims = JwtClaimsSet.builder()
                .issuer(ISSUER)
                .audience(List.of(AUDIENCE))
                .subject("1")
                .issuedAt(now.minusSeconds(120))
                .notBefore(now.minusSeconds(120))
                .expiresAt(now.minusSeconds(60))
                .build();

        assertThrows(
                JwtException.class,
                () -> jwtDecoder.decode(sign(claims))
        );
    }

    @Test
    void rejectsTamperedToken() {

        String token =
                jwtService.generateAccessToken(principal);

        String[] parts = token.split("\\.");

        String signature = parts[2];

        String modifiedSignature =
                (signature.charAt(0) == 'A' ? "B" : "A")
                        + signature.substring(1);

        String tamperedToken = parts[0] + "."
                + parts[1] + "."
                + modifiedSignature;

        assertThrows(
                JwtException.class,
                () -> jwtDecoder.decode(tamperedToken)
        );
    }

    @Test
    void rejectsTokenSignedWithDifferentKey() {

        byte[] differentKeyBytes = new byte[32];

        Arrays.fill(differentKeyBytes, (byte) 0xA5);

        SecretKey differentKey = new SecretKeySpec(
                differentKeyBytes,
                "HmacSHA256"
        );

        JwtEncoder differentEncoder =
                jwtConfig.jwtEncoder(differentKey);

        JwtService differentService = new JwtService(
                differentEncoder,
                ISSUER,
                AUDIENCE,
                1800
        );

        String token =
                differentService.generateAccessToken(principal);

        assertThrows(
                JwtException.class,
                () -> jwtDecoder.decode(token)
        );
    }

    @Test
    void rejectsIncorrectIssuer() {

        JwtService wrongIssuerService = new JwtService(
                jwtEncoder,
                "incorrect-issuer",
                AUDIENCE,
                1800
        );

        String token =
                wrongIssuerService.generateAccessToken(principal);

        assertThrows(
                JwtException.class,
                () -> jwtDecoder.decode(token)
        );
    }

    @Test
    void rejectsIncorrectAudience() {

        JwtService wrongAudienceService = new JwtService(
                jwtEncoder,
                ISSUER,
                "incorrect-audience",
                1800
        );

        String token =
                wrongAudienceService.generateAccessToken(principal);

        assertThrows(
                JwtException.class,
                () -> jwtDecoder.decode(token)
        );
    }

    @Test
    void rejectsMissingExpiration() {

        JwtClaimsSet claims =
                standardClaims().build();

        String token = sign(claims);

        assertThrows(
                JwtException.class,
                () -> jwtDecoder.decode(token)
        );
    }

    @Test
    void rejectsFutureIssuedAt() {

        Instant future = Instant.now().plusSeconds(120);

        JwtClaimsSet claims = JwtClaimsSet.builder()
                .issuer(ISSUER)
                .audience(List.of(AUDIENCE))
                .subject("1")
                .issuedAt(future)
                .expiresAt(future.plusSeconds(1800))
                .build();

        assertThrows(
                JwtException.class,
                () -> jwtDecoder.decode(sign(claims))
        );
    }

    @Test
    void rejectsInvalidSubject() {

        JwtClaimsSet claims = standardClaims()
                .subject("invalid-user-id")
                .expiresAt(Instant.now().plusSeconds(1800))
                .build();

        assertThrows(
                JwtException.class,
                () -> jwtDecoder.decode(sign(claims))
        );
    }

    @Test
    void rejectsMalformedToken() {

        assertThrows(
                JwtException.class,
                () -> jwtDecoder.decode("not-a-valid-jwt")
        );
    }

    @Test
    void rejectsInvalidSigningSecrets() {

        assertThrows(
                IllegalStateException.class,
                () -> jwtConfig.jwtSigningKey("")
        );

        assertThrows(
                IllegalStateException.class,
                () -> jwtConfig.jwtSigningKey("invalid@@@")
        );

        assertThrows(
                IllegalStateException.class,
                () -> jwtConfig.jwtSigningKey("YWJj")
        );
    }
}
