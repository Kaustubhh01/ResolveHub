
package com.resolvehub.common.exception;

import java.util.Map;
import java.util.UUID;

import jakarta.servlet.http.HttpServletRequest;

public record ApiError(
        String code,
        String message,
        Map<String, String> fieldErrors,
        String traceId
) {

    private static final String TRACE_ID_ATTRIBUTE =
            ApiError.class.getName() + ".traceId";

    public ApiError {
        fieldErrors = Map.copyOf(fieldErrors);
    }

    public static ApiError of(
            String code,
            String message,
            HttpServletRequest request) {

        return of(
                code,
                message,
                Map.of(),
                request
        );
    }

    public static ApiError of(
            String code,
            String message,
            Map<String, String> fieldErrors,
            HttpServletRequest request) {

        String traceId =
                (String) request.getAttribute(
                        TRACE_ID_ATTRIBUTE
                );

        if (traceId == null) {

            traceId = UUID.randomUUID().toString();

            request.setAttribute(
                    TRACE_ID_ATTRIBUTE,
                    traceId
            );
        }

        return new ApiError(
                code,
                message,
                fieldErrors,
                traceId
        );
    }
}
