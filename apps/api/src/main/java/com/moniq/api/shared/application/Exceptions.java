package com.moniq.api.shared.application;

import org.springframework.http.HttpStatus;

public final class Exceptions {

    private Exceptions() {
    }

    public static DomainException notFound(String message) {
        return new DomainException("NOT_FOUND", message, HttpStatus.NOT_FOUND);
    }

    public static DomainException validation(String message, Object details) {
        return new DomainException("VALIDATION_ERROR", message, HttpStatus.BAD_REQUEST, details);
    }

    public static DomainException forbidden(String message) {
        return new DomainException("FORBIDDEN", message, HttpStatus.FORBIDDEN);
    }

    public static DomainException conflict(String message) {
        return new DomainException("CONFLICT", message, HttpStatus.CONFLICT);
    }

    public static DomainException unauthorized(String message) {
        return new DomainException("UNAUTHORIZED", message, HttpStatus.UNAUTHORIZED);
    }
}
