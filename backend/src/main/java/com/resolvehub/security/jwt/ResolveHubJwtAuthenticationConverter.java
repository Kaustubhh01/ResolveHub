
package com.resolvehub.security.jwt;

import org.springframework.core.convert.converter.Converter;

import org.springframework.security.authentication.AbstractAuthenticationToken;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.InvalidBearerTokenException;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;

import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import com.resolvehub.security.principal.UserPrincipal;
import com.resolvehub.user.entity.User;
import com.resolvehub.user.repository.UserRepository;

@Component
public class ResolveHubJwtAuthenticationConverter
        implements Converter<Jwt, AbstractAuthenticationToken> {

    private final UserRepository userRepository;

    public ResolveHubJwtAuthenticationConverter(
            UserRepository userRepository) {

        this.userRepository = userRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public AbstractAuthenticationToken convert(Jwt jwt) {

        Long userId;

        try {

            userId = Long.parseLong(jwt.getSubject());

            if (userId <= 0) {
                throw new NumberFormatException();
            }

        } catch (NumberFormatException ex) {

            throw new InvalidBearerTokenException(
                    "Invalid access token."
            );
        }

        User user = userRepository.findById(userId)
                .filter(User::isActive)
                .orElseThrow(() ->
                        new InvalidBearerTokenException(
                                "Invalid access token."
                        )
                );

        UserPrincipal principal = UserPrincipal.from(user);

        return new ResolveHubJwtAuthenticationToken(
                jwt,
                principal
        );
    }

    private static final class ResolveHubJwtAuthenticationToken
            extends JwtAuthenticationToken {

        private final UserPrincipal principal;

        private ResolveHubJwtAuthenticationToken(
                Jwt jwt,
                UserPrincipal principal) {

            super(
                    jwt,
                    principal.authorities(),
                    principal.getName()
            );

            this.principal = principal;
        }

        @Override
        public UserPrincipal getPrincipal() {
            return principal;
        }
    }
}
