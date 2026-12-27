
package com.resolvehub.security.config;

import java.util.Optional;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.resolvehub.security.principal.ResolveHubUserDetailsService;
import com.resolvehub.user.entity.Role;
import com.resolvehub.user.entity.User;
import com.resolvehub.user.repository.UserRepository;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class AuthenticationConfigTests {

    private static final String EMAIL =
            "admin@resolvehub.test";

    private static final String PASSWORD =
            "ResolveHub-Test-Password@123";

    private static PasswordEncoder passwordEncoder;
    private static String passwordHash;

    private UserRepository userRepository;
    private AuthenticationManager authenticationManager;

    @BeforeAll
    static void initializePasswordEncoder() {

        passwordEncoder =
                new PasswordConfig().passwordEncoder();

        passwordHash = passwordEncoder.encode(PASSWORD);
    }

    @BeforeEach
    void setUp() {

        userRepository = mock(UserRepository.class);

        ResolveHubUserDetailsService userDetailsService =
                new ResolveHubUserDetailsService(
                        userRepository
                );

        authenticationManager =
                new AuthenticationConfig()
                        .authenticationManager(
                                userDetailsService,
                                passwordEncoder
                        );
    }

    private void registerMockUser(boolean active) {

        User user = new User();

        user.setEmail(EMAIL);
        user.setFullName("Test Administrator");
        user.setPasswordHash(passwordHash);
        user.setRole(Role.ADMIN);
        user.setActive(active);

        when(userRepository.findByEmailIgnoreCase(EMAIL))
                .thenReturn(Optional.of(user));
    }

    private Authentication authenticate(
            String email, String password) {

        return authenticationManager.authenticate(
                UsernamePasswordAuthenticationToken
                        .unauthenticated(email, password)
        );
    }

    @Test
    void authenticatesValidCredentials() {

        registerMockUser(true);

        Authentication result =
                authenticate(EMAIL, PASSWORD);

        assertTrue(result.isAuthenticated());
        assertEquals(EMAIL, result.getName());

        assertTrue(
                result.getAuthorities().stream()
                        .anyMatch(authority ->
                                authority.getAuthority()
                                        .equals("ROLE_ADMIN"))
        );
    }

    @Test
    void normalizesEmailBeforeAuthentication() {

        registerMockUser(true);

        Authentication result = authenticate(
                " ADMIN@RESOLVEHUB.TEST ",
                PASSWORD
        );

        assertTrue(result.isAuthenticated());

        verify(userRepository)
                .findByEmailIgnoreCase(EMAIL);
    }

    @Test
    void rejectsIncorrectPassword() {

        registerMockUser(true);

        assertThrows(
                BadCredentialsException.class,
                () -> authenticate(EMAIL, "incorrect-password")
        );
    }

    @Test
    void rejectsUnknownUser() {

        when(userRepository.findByEmailIgnoreCase(EMAIL))
                .thenReturn(Optional.empty());

        assertThrows(
                BadCredentialsException.class,
                () -> authenticate(EMAIL, PASSWORD)
        );
    }

    @Test
    void rejectsInactiveUser() {

        registerMockUser(false);

        assertThrows(
                DisabledException.class,
                () -> authenticate(EMAIL, PASSWORD)
        );
    }

    @Test
    void erasesCredentialsAfterAuthentication() {

        registerMockUser(true);

        Authentication result =
                authenticate(EMAIL, PASSWORD);

        assertTrue(result.isAuthenticated());
        assertNull(result.getCredentials());

        UserDetails principal =
                (UserDetails) result.getPrincipal();

        assertNull(principal.getPassword());
    }
}
