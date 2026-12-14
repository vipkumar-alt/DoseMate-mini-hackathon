package com.dosemate.common.exception;

import lombok.Getter;
import org.springframework.http.HttpStatus;

/**
 * Application-specific runtime exception.
 *
 * <p>Throw this instead of generic exceptions throughout the service layer.
 * The {@link GlobalExceptionHandler} maps these to structured API error responses.
 *
 * <p>Example usage:
 * <pre>{@code
 *   throw new AppException(ErrorCode.MEDICATION_NOT_FOUND);
 *   throw new AppException(ErrorCode.FORBIDDEN, "Cannot access another user's medication");
 * }</pre>
 */
@Getter
public class AppException extends RuntimeException {

    private final ErrorCode errorCode;
    private final HttpStatus status;

    /**
     * Create an exception with the default message from the error code.
     */
    public AppException(ErrorCode errorCode) {
        super(errorCode.getMessage());
        this.errorCode = errorCode;
        this.status = errorCode.getStatus();
    }

    /**
     * Create an exception with a custom detail message (not exposed to clients
     * in production — use for internal logging only if the message is sensitive).
     */
    public AppException(ErrorCode errorCode, String detail) {
        super(detail);
        this.errorCode = errorCode;
        this.status = errorCode.getStatus();
    }

    /**
     * Create an exception wrapping a cause.
     */
    public AppException(ErrorCode errorCode, Throwable cause) {
        super(errorCode.getMessage(), cause);
        this.errorCode = errorCode;
        this.status = errorCode.getStatus();
    }
}
