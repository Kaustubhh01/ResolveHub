
package com.resolvehub.security.config;

import java.time.Duration;
import java.time.Instant;
import java.util.Base64;
import java.util.List;
import java.util.Objects;

import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import org.springframework.security.oauth2.core.DelegatingOAuth2TokenValidator;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;

import org.springframework.security.oauth2.jwt.JwtClaimNames;
import org.springframework.security.oauth2.jwt.JwtClaimValidator;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtIssuerValidator;
import org.springframework.security.oauth2.jwt.JwtTimestampValidator;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.security.oauth2.jwt.NimbusJwtEncoder;

@Configuration
public class JwtConfig {

    @Bean
    public SecretKey jwtSigningKey(
            @Value("${resolvehub.security.jwt.secret}")
            String encodedSecret) {

        if (encodedSecret.isBlank()) {
            throw new IllegalStateException(
                    "JWT signing secret is required."
            );
        }

        byte[] keyBytes;

        try {
            keyBytes = Base64.getDecoder()
                    .decode(encodedSecret);
        } catch (IllegalArgumentException ex) {
            throw new IllegalStateException(
                    "JWT signing secret must be valid Base64."
            );
        }

        if (keyBytes.length < 32) {
            throw new IllegalStateException(
                    "JWT signing secret must be at least 256 bits."
            );
        }

        return new SecretKeySpec(
                keyBytes,
                "HmacSHA256"
        );
    }

    @Bean
    public JwtEncoder jwtEncoder(SecretKey jwtSigningKey) {

        return NimbusJwtEncoder
                .withSecretKey(jwtSigningKey)
                .algorithm(MacAlgorithm.HS256)
                .build();
    }

    @Bean
    public JwtDecoder jwtDecoder(
            SecretKey jwtSigningKey,
            @Value("${resolvehub.security.jwt.issuer}")
            String issuer,
            @Value("${resolvehub.security.jwt.audience}")
            String audience) {

        NimbusJwtDecoder decoder =
                NimbusJwtDecoder
                        .withSecretKey(jwtSigningKey)
                        .macAlgorithm(MacAlgorithm.HS256)
                        .build();

        JwtTimestampValidator timestampValidator =
                new JwtTimestampValidator(Duration.ZERO);

        JwtIssuerValidator issuerValidator =
                new JwtIssuerValidator(issuer);

        JwtClaimValidator<List<String>> audienceValidator =
                new JwtClaimValidator<>(
                        JwtClaimNames.AUD,
                        audiences -> audiences != null
                                && audiences.contains(audience)
                );

        JwtClaimValidator<Instant> expirationValidator =
                new JwtClaimValidator<>(
                        JwtClaimNames.EXP,
                        Objects::nonNull
                );

        JwtClaimValidator<Instant> issuedAtValidator =
                new JwtClaimValidator<>(
                        JwtClaimNames.IAT,
                        issuedAt -> issuedAt != null
                                && !issuedAt.isAfter(Instant.now())
                );

        JwtClaimValidator<String> subjectValidator =
                new JwtClaimValidator<>(
                        JwtClaimNames.SUB,
                        subject -> subject != null
                                && subject.matches("[1-9][0-9]{0,18}")
                );

        decoder.setJwtValidator(
                new DelegatingOAuth2TokenValidator<>(
                        timestampValidator,
                        issuerValidator,
                        audienceValidator,
                        expirationValidator,
                        issuedAtValidator,
                        subjectValidator
                )
        );

        return decoder;
    }
}
