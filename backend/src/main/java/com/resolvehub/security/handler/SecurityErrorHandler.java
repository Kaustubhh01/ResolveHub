
package com.resolvehub.security.handler;

import java.io.IOException;
import java.nio.charset.StandardCharsets;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.oauth2.core.OAuth2AuthenticationException;

import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.security.web.access.AccessDeniedHandler;

import org.springframework.stereotype.Component;

import tools.jackson.databind.json.JsonMapper;

import com.resolvehub.common.exception.ApiError;

@Component
public class SecurityErrorHandler
        implements AuthenticationEntryPoint, AccessDeniedHandler {

    private final JsonMapper jsonMapper;

    public SecurityErrorHandler(JsonMapper jsonMapper) {
        this.jsonMapper = jsonMapper;
    }

    @Override
    public void commence(
            HttpServletRequest request,
            HttpServletResponse response,
            AuthenticationException exception)
            throws IOException {

        if (exception instanceof OAuth2AuthenticationException oauthError) {

            String errorCode =
                    oauthError.getError().getErrorCode();

            if ("invalid_request".equals(errorCode)) {

                response.setHeader(
                        HttpHeaders.WWW_AUTHENTICATE,
                        "Bearer error=\"invalid_request\""
                );

                writeResponse(
                        response,
                        HttpServletResponse.SC_BAD_REQUEST,
                        ApiError.of(
                                "INVALID_REQUEST",
                                "Invalid authentication request",
                                request
                        )
                );

                return;
            }

            if ("invalid_token".equals(errorCode)) {

                response.setHeader(
                        HttpHeaders.WWW_AUTHENTICATE,
                        "Bearer error=\"invalid_token\""
                );

                writeResponse(
                        response,
                        HttpServletResponse.SC_UNAUTHORIZED,
                        ApiError.of(
                                "INVALID_TOKEN",
                                "Invalid or expired access token",
                                request
                        )
                );

                return;
            }
        }

        response.setHeader(
                HttpHeaders.WWW_AUTHENTICATE,
                "Bearer"
        );

        writeResponse(
                response,
                HttpServletResponse.SC_UNAUTHORIZED,
                ApiError.of(
                        "UNAUTHORIZED",
                        "Authentication required",
                        request
                )
        );
    }

    @Override
    public void handle(
            HttpServletRequest request,
            HttpServletResponse response,
            AccessDeniedException exception)
            throws IOException {

        writeResponse(
                response,
                HttpServletResponse.SC_FORBIDDEN,
                ApiError.of(
                        "ACCESS_DENIED",
                        "Access denied",
                        request
                )
        );
    }

    private void writeResponse(
            HttpServletResponse response,
            int status,
            ApiError error)
            throws IOException {

        response.setStatus(status);

        response.setContentType(
                MediaType.APPLICATION_JSON_VALUE
        );

        response.setCharacterEncoding(
                StandardCharsets.UTF_8.name()
        );

        response.setHeader(
                HttpHeaders.CACHE_CONTROL,
                "no-store"
        );

        jsonMapper.writeValue(
                response.getOutputStream(),
                error
        );
    }
}
