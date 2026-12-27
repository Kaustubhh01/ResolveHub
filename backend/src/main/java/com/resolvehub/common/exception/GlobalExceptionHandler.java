
package com.resolvehub.common.exception;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;

import jakarta.servlet.http.HttpServletRequest;

import org.springframework.http.HttpHeaders;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.springframework.http.CacheControl;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.AccountStatusException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.AuthenticationCredentialsNotFoundException;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

import org.springframework.web.ErrorResponse;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log =
            LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiError> handleValidation(
            MethodArgumentNotValidException ex,
            HttpServletRequest request) {

        Map<String, String> fieldErrors =
                new LinkedHashMap<>();

        ex.getBindingResult()
                .getFieldErrors()
                .forEach(error ->
                        fieldErrors.putIfAbsent(
                                error.getField(),
                                Objects.toString(
                                        error.getDefaultMessage(),
                                        "Invalid value"
                                )
                        )
                );

        ApiError error = ApiError.of(
                "VALIDATION_ERROR",
                "Request validation failed",
                fieldErrors,
                request
        );

        return response(HttpStatus.BAD_REQUEST, error);
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ApiError> handleMalformedJson(
            HttpMessageNotReadableException ex,
            HttpServletRequest request) {

        ApiError error = ApiError.of(
                "INVALID_REQUEST",
                "Malformed or missing request body",
                request
        );

        return response(HttpStatus.BAD_REQUEST, error);
    }

    @ExceptionHandler({
            BadCredentialsException.class,
            UsernameNotFoundException.class,
            AccountStatusException.class
    })
    public ResponseEntity<ApiError> handleInvalidCredentials(
            HttpServletRequest request) {

        ApiError error = ApiError.of(
                "INVALID_CREDENTIALS",
                "Invalid email or password",
                request
        );

        return response(HttpStatus.UNAUTHORIZED, error);
    }

    @ExceptionHandler(
            AuthenticationCredentialsNotFoundException.class
    )
    public ResponseEntity<ApiError> handleMissingAuthentication(
            HttpServletRequest request) {

        ApiError error = ApiError.of(
                "UNAUTHORIZED",
                "Authentication required",
                request
        );

        return response(HttpStatus.UNAUTHORIZED, error);
    }

    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<ApiError> handleAccessDenied(
            HttpServletRequest request) {

        ApiError error = ApiError.of(
                "ACCESS_DENIED",
                "Access denied",
                request
        );

        return response(HttpStatus.FORBIDDEN, error);
    }

@ExceptionHandler(LoginRateLimitException.class)
public ResponseEntity<ApiError> handleRateLimit(
        LoginRateLimitException ex,
        HttpServletRequest request) {

    ApiError error = ApiError.of(
            "RATE_LIMIT_EXCEEDED",
            "Too many login attempts. Try again later.",
            request
    );

    return ResponseEntity
            .status(HttpStatus.TOO_MANY_REQUESTS)
            .header(
                    HttpHeaders.RETRY_AFTER,
                    Long.toString(ex.getRetryAfterSeconds())
            )
            .contentType(MediaType.APPLICATION_JSON)
            .cacheControl(CacheControl.noStore())
            .body(error);
}

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiError> handleUnexpectedException(
            Exception ex,
            HttpServletRequest request) {

        if (ex instanceof ErrorResponse mvcError
                && mvcError.getStatusCode().is4xxClientError()) {

            ApiError error = ApiError.of(
                    "REQUEST_ERROR",
                    "Request could not be processed",
                    request
            );

            return ResponseEntity
                    .status(mvcError.getStatusCode())
                    .headers(mvcError.getHeaders())
                    .contentType(MediaType.APPLICATION_JSON)
                    .cacheControl(CacheControl.noStore())
                    .body(error);
        }

        ApiError error = ApiError.of(
                "INTERNAL_ERROR",
                "An unexpected error occurred",
                request
        );

        log.error(
                "Unexpected request failure. traceId={}, type={}",
                error.traceId(),
                ex.getClass().getSimpleName()
        );

        return response(
                HttpStatus.INTERNAL_SERVER_ERROR,
                error
        );
    }

    private ResponseEntity<ApiError> response(
            HttpStatus status,
            ApiError error) {

        return ResponseEntity.status(status)
                .contentType(MediaType.APPLICATION_JSON)
                .cacheControl(CacheControl.noStore())
                .body(error);
    }
}
