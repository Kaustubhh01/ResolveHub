
package com.resolvehub.auth.dto;

import com.resolvehub.security.principal.UserPrincipal;
import com.resolvehub.user.entity.Role;

public record UserResponse(
        Long id,
        String email,
        String fullName,
        Role role,
        Long teamId
) {

    public static UserResponse from(UserPrincipal principal) {

        return new UserResponse(
                principal.id(),
                principal.email(),
                principal.fullName(),
                principal.role(),
                principal.teamId()
        );
    }
}
