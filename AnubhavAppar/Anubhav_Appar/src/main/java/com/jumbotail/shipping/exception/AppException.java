package com.jumbotail.shipping.exception;

import org.springframework.http.HttpStatus;

/**
 * AppException – represents an operational (expected) error with an HTTP status.
 *
 * Separating operational errors from unexpected runtime exceptions lets the
 * GlobalExceptionHandler return clean JSON error responses for the former,
 * while unexpected exceptions still result in a generic 500.
 */
public class AppException extends RuntimeException {

    private final HttpStatus status;

    public AppException(String message, HttpStatus status) {
        super(message);
        this.status = status;
    }

    public HttpStatus getStatus() {
        return status;
    }

    // ── Factory helpers for common cases ───────────────────────────────────

    public static AppException notFound(String message) {
        return new AppException(message, HttpStatus.NOT_FOUND);
    }

    public static AppException badRequest(String message) {
        return new AppException(message, HttpStatus.BAD_REQUEST);
    }

    public static AppException serviceUnavailable(String message) {
        return new AppException(message, HttpStatus.SERVICE_UNAVAILABLE);
    }
}
