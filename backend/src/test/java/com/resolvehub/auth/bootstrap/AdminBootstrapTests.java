
package com.resolvehub.auth.bootstrap;

import java.util.Optional;

import jakarta.validation.Validation;
import jakarta.validation.ValidatorFactory;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.mockito.ArgumentCaptor;

import org.springframework.boot.DefaultApplicationArguments;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.resolvehub.user.entity.Role;
import com.resolvehub.user.entity.User;
import com.resolvehub.user.repository.UserRepository;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class AdminBootstrapTests {

    private static final String EMAIL =
            "admin@resolvehub.test";

    private static final String PASSWORD =
            "ResolveHub-Test-Password@123";

    private static final String HASH =
            "mock-encoded-password";

    private static ValidatorFactory validatorFactory;

    private UserRepository userRepository;
    private PasswordEncoder passwordEncoder;

    @BeforeAll
    static void initializeValidator() {
        validatorFactory =
                Validation.buildDefaultValidatorFactory();
    }

    @AfterAll
    static void closeValidator() {
        validatorFactory.close();
    }

    @BeforeEach
    void setUp() {
        userRepository = mock(UserRepository.class);
        passwordEncoder = mock(PasswordEncoder.class);
    }

    private AdminBootstrap bootstrap(
            String email, String password) {

        return new AdminBootstrap(
                userRepository,
                passwordEncoder,
                validatorFactory.getValidator(),
                email,
                password
        );
    }

    @Test
    void createsInitialAdministrator() {

        when(userRepository.findByEmailIgnoreCase(EMAIL))
                .thenReturn(Optional.empty());

        when(userRepository.existsByRole(Role.ADMIN))
                .thenReturn(false);

        when(passwordEncoder.encode(PASSWORD))
                .thenReturn(HASH);

        bootstrap(" ADMIN@RESOLVEHUB.TEST ", PASSWORD)
                .run(new DefaultApplicationArguments());

        ArgumentCaptor<User> captor =
                ArgumentCaptor.forClass(User.class);

        verify(userRepository).saveAndFlush(captor.capture());

        User admin = captor.getValue();

        assertEquals(EMAIL, admin.getEmail());
        assertEquals("ResolveHub Administrator",
                admin.getFullName());
        assertEquals(Role.ADMIN, admin.getRole());
        assertEquals(HASH, admin.getPasswordHash());
        assertNotEquals(PASSWORD, admin.getPasswordHash());
        assertTrue(admin.isActive());
        assertNull(admin.getTeam());

        verify(passwordEncoder).encode(PASSWORD);
    }

    @Test
    void skipsExistingActiveAdministrator() {

        User admin = new User();
        admin.setRole(Role.ADMIN);
        admin.setActive(true);

        when(userRepository.findByEmailIgnoreCase(EMAIL))
                .thenReturn(Optional.of(admin));

        bootstrap(EMAIL, PASSWORD)
                .run(new DefaultApplicationArguments());

        verify(userRepository, never())
                .saveAndFlush(any(User.class));

        verifyNoInteractions(passwordEncoder);
    }

    @Test
    void rejectsExistingNonAdministrator() {

        User employee = new User();
        employee.setRole(Role.EMPLOYEE);

        when(userRepository.findByEmailIgnoreCase(EMAIL))
                .thenReturn(Optional.of(employee));

        assertThrows(IllegalStateException.class,
                () -> bootstrap(EMAIL, PASSWORD)
                        .run(new DefaultApplicationArguments()));

        verify(userRepository, never())
                .saveAndFlush(any(User.class));

        verifyNoInteractions(passwordEncoder);
    }

    @Test
    void rejectsInactiveAdministrator() {

        User admin = new User();
        admin.setRole(Role.ADMIN);
        admin.setActive(false);

        when(userRepository.findByEmailIgnoreCase(EMAIL))
                .thenReturn(Optional.of(admin));

        assertThrows(IllegalStateException.class,
                () -> bootstrap(EMAIL, PASSWORD)
                        .run(new DefaultApplicationArguments()));

        verify(userRepository, never())
                .saveAndFlush(any(User.class));

        verifyNoInteractions(passwordEncoder);
    }

    @Test
    void rejectsSecondAdministrator() {

        when(userRepository.findByEmailIgnoreCase(EMAIL))
                .thenReturn(Optional.empty());

        when(userRepository.existsByRole(Role.ADMIN))
                .thenReturn(true);

        assertThrows(IllegalStateException.class,
                () -> bootstrap(EMAIL, PASSWORD)
                        .run(new DefaultApplicationArguments()));

        verify(userRepository, never())
                .saveAndFlush(any(User.class));

        verifyNoInteractions(passwordEncoder);
    }

    @Test
    void rejectsInvalidEmail() {

        assertThrows(IllegalStateException.class,
                () -> bootstrap("invalid-email", PASSWORD)
                        .run(new DefaultApplicationArguments()));

        verifyNoInteractions(userRepository, passwordEncoder);
    }

    @Test
    void rejectsShortPassword() {

        when(userRepository.findByEmailIgnoreCase(EMAIL))
                .thenReturn(Optional.empty());

        when(userRepository.existsByRole(Role.ADMIN))
                .thenReturn(false);

        assertThrows(IllegalStateException.class,
                () -> bootstrap(EMAIL, "short")
                        .run(new DefaultApplicationArguments()));

        verify(userRepository, never())
                .saveAndFlush(any(User.class));

        verifyNoInteractions(passwordEncoder);
    }
}
