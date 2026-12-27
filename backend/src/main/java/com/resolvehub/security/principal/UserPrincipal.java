
package com.resolvehub.security.principal;

import java.security.Principal;
import java.util.List;
import java.util.Objects;

import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;

import com.resolvehub.user.entity.Role;
import com.resolvehub.user.entity.User;

public record UserPrincipal(
        Long id,
        String email,
        String fullName,
        Role role,
        Long teamId
) implements Principal {

    public UserPrincipal {
        Objects.requireNonNull(id, "User ID is required");
        Objects.requireNonNull(email, "Email is required");
        Objects.requireNonNull(fullName, "Full name is required");
        Objects.requireNonNull(role, "Role is required");
    }

    public static UserPrincipal from(User user) {

        Objects.requireNonNull(user, "User is required");

        return new UserPrincipal(
                user.getId(),
                user.getEmail(),
                user.getFullName(),
                user.getRole(),
                user.getTeam() == null
                        ? null
                        : user.getTeam().getId()
        );
    }

    @Override
    public String getName() {
        return email;
    }

    public List<GrantedAuthority> authorities() {

        return List.of(
                new SimpleGrantedAuthority(
                        "ROLE_" + role.name()
                )
        );
    }
}
