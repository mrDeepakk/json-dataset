package com.deepak.datasetengine.exception;

import lombok.Getter;
import org.springframework.http.HttpStatus;

/**
 * Application-level exception carrying an HTTP status and a descriptive
 * message.
 * Caught centrally by {@link GlobalExceptionHandler}.
 */
@Getter
public class CustomException extends RuntimeException {

    private final HttpStatus status;

    public CustomException(HttpStatus status, String message) {
        super(message);
        this.status = status;
    }

    public CustomException(HttpStatus status, String message, Throwable cause) {
        super(message, cause);
        this.status = status;
    }
}
