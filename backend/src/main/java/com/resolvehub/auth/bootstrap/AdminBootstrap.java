
package com.resolvehub.auth.bootstrap;

import java.util.Locale;
import java.util.Optional;

import jakarta.validation.Validator;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import com.resolvehub.user.entity.Role;
import com.resolvehub.user.entity.User;
import com.resolvehub.user.repository.UserRepository;

@Component
@Profile("!test")
@ConditionalOnProperty(
        prefix = "resolvehub.bootstrap.admin",
        name = "enabled",
        havingValue = "true",
        matchIfMissing = false
)
public class AdminBootstrap implements ApplicationRunner {

    private static final Logger log =
            LoggerFactory.getLogger(AdminBootstrap.class);

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final Validator validator;

    private final String email;
    private final String password;

    public AdminBootstrap(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder,
            Validator validator,
            @Value("${resolvehub.bootstrap.admin.email:}")
            String email,
            @Value("${resolvehub.bootstrap.admin.password:}")
            String password) {

        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.validator = validator;
        this.email = email;
        this.password = password;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments args) {

        String normalizedEmail =
                email.strip().toLowerCase(Locale.ROOT);

        if (!validator.validate(
                new AdminEmail(normalizedEmail)).isEmpty()) {

            throw new IllegalStateException(
                    "A valid bootstrap administrator email is required."
            );
        }

        Optional<User> existingUser =
                userRepository.findByEmailIgnoreCase(normalizedEmail);

        if (existingUser.isPresent()) {

            User user = existingUser.get();

            if (user.getRole() == Role.ADMIN && user.isActive()) {

                log.info("Administrator already exists. Bootstrap skipped.");
                return;
            }

            throw new IllegalStateException(
                    "Bootstrap email belongs to an incompatible account."
            );
        }

        if (userRepository.existsByRole(Role.ADMIN)) {

            throw new IllegalStateException(
                    "An administrator already exists."
            );
        }

        if (password.isBlank()
                || password.length() < 15
                || password.length() > 128) {

            throw new IllegalStateException(
                    "Bootstrap password must contain 15 to 128 characters."
            );
        }

        User admin = new User();

        admin.setEmail(normalizedEmail);
        admin.setFullName("ResolveHub Administrator");
        admin.setPasswordHash(passwordEncoder.encode(password));
        admin.setRole(Role.ADMIN);
        admin.setActive(true);

        userRepository.saveAndFlush(admin);

        log.info("Initial administrator account created successfully.");
    }

    private record AdminEmail(
            @NotBlank
            @Email
            @Size(max = 254)
            String email
    ) {
    }
}
