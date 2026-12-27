package com.resolvehub.security.config;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.password.PasswordEncoder;

class PasswordConfigTests {

    private final PasswordEncoder passwordEncoder =
            new PasswordConfig().passwordEncoder();

    private static final String TEST_PASSWORD =
            "ResolveHub-Test-Password@123";

    @Test
    void passwordsAreStoredAsHashes() {

        String encoded = passwordEncoder.encode(TEST_PASSWORD);

        assertNotEquals(TEST_PASSWORD, encoded);
        assertTrue(encoded.startsWith("{pbkdf2-sha256-v1}"));
        assertTrue(encoded.length() <= 255);
    }

    @Test
    void correctPasswordMatches() {

        String encoded = passwordEncoder.encode(TEST_PASSWORD);

        assertTrue(passwordEncoder.matches(TEST_PASSWORD, encoded));
    }

    @Test
    void incorrectPasswordDoesNotMatch() {

        String encoded = passwordEncoder.encode(TEST_PASSWORD);

        assertFalse(passwordEncoder.matches("WrongPassword", encoded));
    }

    @Test
    void samePasswordProducesDifferentHashes() {

        String firstHash = passwordEncoder.encode(TEST_PASSWORD);
        String secondHash = passwordEncoder.encode(TEST_PASSWORD);

        assertNotEquals(firstHash, secondHash);

        assertTrue(passwordEncoder.matches(TEST_PASSWORD, firstHash));
        assertTrue(passwordEncoder.matches(TEST_PASSWORD, secondHash));
    }
}