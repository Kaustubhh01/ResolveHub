package com.resolvehub.security.config;

import java.util.Map;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.DelegatingPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.crypto.password.Pbkdf2PasswordEncoder;

@Configuration
public class PasswordConfig {

    private static final String ENCODING_ID = "pbkdf2-sha256-v1";

    @Bean
    public PasswordEncoder passwordEncoder() {

        PasswordEncoder encoder = new Pbkdf2PasswordEncoder(
                "",
                16,
                600_000,
                Pbkdf2PasswordEncoder.SecretKeyFactoryAlgorithm
                        .PBKDF2WithHmacSHA256
        );

        return new DelegatingPasswordEncoder(
                ENCODING_ID,
                Map.of(ENCODING_ID, encoder)
        );
    }
}