package com.moniq.api.shared.adapters.in.web;

import java.time.Instant;

public final class ApiEnvelope {

    private ApiEnvelope() {
    }

    public static <T> SuccessResponse<T> success(T data) {
        return new SuccessResponse<>(data, Meta.fromContext());
    }

    public static ErrorResponse error(String code, String message, Object details) {
        return new ErrorResponse(new ErrorBody(code, message, details), Meta.fromContext());
    }

    public record SuccessResponse<T>(
            T data,
            Meta meta
    ) {
    }

    public record ErrorResponse(
            ErrorBody error,
            Meta meta
    ) {
    }

    public record ErrorBody(
            String code,
            String message,
            Object details
    ) {
    }

    public record Meta(
            String requestId,
            Instant timestamp
    ) {
        private static Meta fromContext() {
            return new Meta(RequestContext.getRequestId(), Instant.now());
        }
    }
}
