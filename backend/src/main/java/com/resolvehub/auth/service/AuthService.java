
package com.resolvehub.auth.service;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;

import org.springframework.security.core.Authentication;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.resolvehub.auth.dto.LoginRequest;
import com.resolvehub.auth.dto.LoginResponse;
import com.resolvehub.auth.dto.UserResponse;

import com.resolvehub.security.jwt.JwtService;
import com.resolvehub.security.principal.UserPrincipal;

import com.resolvehub.user.entity.User;
import com.resolvehub.user.repository.UserRepository;

@Service
public class AuthService {

    private final AuthenticationManager authenticationManager;
    private final UserRepository userRepository;
    private final JwtService jwtService;

    public AuthService(
            AuthenticationManager authenticationManager,
            UserRepository userRepository,
            JwtService jwtService) {

        this.authenticationManager = authenticationManager;
        this.userRepository = userRepository;
        this.jwtService = jwtService;
    }

    @Transactional(readOnly = true)
    public LoginResponse login(LoginRequest request) {

        Authentication authentication =
                authenticationManager.authenticate(
                        UsernamePasswordAuthenticationToken
                                .unauthenticated(
                                        request.email(),
                                        request.password()
                                )
                );

        User user = userRepository
                .findByEmailIgnoreCase(authentication.getName())
                .filter(User::isActive)
                .orElseThrow(() ->
                        new BadCredentialsException(
                                "Invalid credentials"
                        )
                );

        UserPrincipal principal =
                UserPrincipal.from(user);

        String accessToken =
                jwtService.generateAccessToken(principal);

        return new LoginResponse(
                accessToken,
                jwtService.getAccessTokenTtlSeconds(),
                UserResponse.from(principal)
        );
    }

    public UserResponse getCurrentUser(
            UserPrincipal principal) {

        return UserResponse.from(principal);
    }
}
