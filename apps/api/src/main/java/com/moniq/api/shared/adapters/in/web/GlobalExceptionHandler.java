package com.moniq.api.shared.adapters.in.web;

import com.moniq.api.shared.application.DomainException;
import com.moniq.api.shared.application.Exceptions;
import jakarta.validation.ConstraintViolationException;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authorization.AuthorizationDeniedException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.LinkedHashMap;
import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(DomainException.class)
    public ResponseEntity<ApiEnvelope.ErrorResponse> handleDomainException(DomainException exception) {
        return ResponseEntity.status(exception.getStatus())
                .body(ApiEnvelope.error(exception.getCode(), exception.getMessage(), exception.getDetails()));
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiEnvelope.ErrorResponse> handleMethodArgumentNotValid(MethodArgumentNotValidException exception) {
        Map<String, String> details = new LinkedHashMap<>();
        for (FieldError fieldError : exception.getBindingResult().getFieldErrors()) {
            details.put(fieldError.getField(), fieldError.getDefaultMessage());
        }

        DomainException domainException = Exceptions.validation("Validation failed", details);
        return ResponseEntity.status(domainException.getStatus())
                .body(ApiEnvelope.error(domainException.getCode(), domainException.getMessage(), domainException.getDetails()));
    }

    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<ApiEnvelope.ErrorResponse> handleConstraintViolation(ConstraintViolationException exception) {
        DomainException domainException = Exceptions.validation("Validation failed", exception.getMessage());
        return ResponseEntity.status(domainException.getStatus())
                .body(ApiEnvelope.error(domainException.getCode(), domainException.getMessage(), domainException.getDetails()));
    }

    @ExceptionHandler({AccessDeniedException.class, AuthorizationDeniedException.class})
    public ResponseEntity<ApiEnvelope.ErrorResponse> handleAccessDenied(Exception exception) {
        DomainException domainException = Exceptions.forbidden("You do not have permission for this action");
        return ResponseEntity.status(domainException.getStatus())
                .body(ApiEnvelope.error(domainException.getCode(), domainException.getMessage(), exception.getMessage()));
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiEnvelope.ErrorResponse> handleUnexpectedException(Exception exception) {
        DomainException domainException = new DomainException(
                "INTERNAL_ERROR",
                "Unexpected server error",
                org.springframework.http.HttpStatus.INTERNAL_SERVER_ERROR
        );
        return ResponseEntity.status(domainException.getStatus())
                .body(ApiEnvelope.error(domainException.getCode(), domainException.getMessage(), exception.getMessage()));
    }
}
