package com.dosemate.common.exception;

import lombok.Getter;
import org.springframework.http.HttpStatus;

/**
 * Enumeration of application-level error codes.
 *
 * <p>Each code has a machine-readable code string, a human-readable message,
 * and an HTTP status. Use {@link AppException} to throw errors with these codes.
 */
@Getter
public enum ErrorCode {

    // ── Authentication ─────────────────────────────────────────────────────
    INVALID_CREDENTIALS("AUTH_001", "Invalid email or password", HttpStatus.UNAUTHORIZED),
    TOKEN_EXPIRED("AUTH_002", "Authentication token has expired", HttpStatus.UNAUTHORIZED),
    TOKEN_INVALID("AUTH_003", "Authentication token is invalid", HttpStatus.UNAUTHORIZED),
    TOKEN_MISSING("AUTH_004", "Authentication token is required", HttpStatus.UNAUTHORIZED),
    EMAIL_NOT_VERIFIED("AUTH_005", "Email address must be verified before this action", HttpStatus.FORBIDDEN),
    PASSWORD_RESET_TOKEN_INVALID("AUTH_006", "Password reset token is invalid or has expired", HttpStatus.BAD_REQUEST),

    // ── User ───────────────────────────────────────────────────────────────
    USER_NOT_FOUND("USER_001", "User not found", HttpStatus.NOT_FOUND),
    EMAIL_ALREADY_EXISTS("USER_002", "An account with this email already exists", HttpStatus.CONFLICT),

    // ── Medication ─────────────────────────────────────────────────────────
    MEDICATION_NOT_FOUND("MED_001", "Medication not found", HttpStatus.NOT_FOUND),
    MEDICATION_DATES_INVALID("MED_002", "Start date must not be after end date", HttpStatus.BAD_REQUEST),
    MEDICATION_NOT_ACTIVE("MED_003", "Medication is not in an active state", HttpStatus.CONFLICT),
    SCHEDULE_REQUIRED("MED_004", "At least one active schedule is required before enabling reminders", HttpStatus.BAD_REQUEST),

    // ── Schedule ───────────────────────────────────────────────────────────
    SCHEDULE_NOT_FOUND("SCHED_001", "Schedule not found", HttpStatus.NOT_FOUND),
    SCHEDULE_VERSION_CONFLICT("SCHED_002", "Schedule was modified by another request; please reload and retry", HttpStatus.CONFLICT),

    // ── Dose ───────────────────────────────────────────────────────────────
    DOSE_NOT_FOUND("DOSE_001", "Dose occurrence not found", HttpStatus.NOT_FOUND),
    DOSE_INVALID_TRANSITION("DOSE_002", "This state transition is not allowed for the current dose status", HttpStatus.UNPROCESSABLE_ENTITY),
    DOSE_ALREADY_FINALIZED("DOSE_003", "This dose has already been finalized (taken/skipped/missed)", HttpStatus.CONFLICT),
    DUPLICATE_IDEMPOTENCY_KEY("DOSE_004", "A dose event with this idempotency key already exists", HttpStatus.CONFLICT),

    // ── Caregiver ──────────────────────────────────────────────────────────
    INVITATION_NOT_FOUND("CG_001", "Invitation not found or has expired", HttpStatus.NOT_FOUND),
    CAREGIVER_ALREADY_ACTIVE("CG_002", "A caregiver relationship is already active", HttpStatus.CONFLICT),
    CAREGIVER_RELATIONSHIP_NOT_FOUND("CG_003", "Caregiver relationship not found", HttpStatus.NOT_FOUND),
    CAREGIVER_ACCESS_REVOKED("CG_004", "Caregiver access has been revoked", HttpStatus.FORBIDDEN),

    // ── Refill ─────────────────────────────────────────────────────────────
    REFILL_QUANTITY_INVALID("REFILL_001", "Refill quantity cannot be negative", HttpStatus.BAD_REQUEST),

    // ── Token ──────────────────────────────────────────────────────────────
    INVALID_TOKEN("AUTH_007", "The provided token is invalid or has expired", HttpStatus.UNAUTHORIZED),

    // ── Generic ────────────────────────────────────────────────────────────
    VALIDATION_FAILED("GEN_007", "Validation failed", HttpStatus.BAD_REQUEST),
    FORBIDDEN("GEN_001", "You do not have permission to access this resource", HttpStatus.FORBIDDEN),
    NOT_FOUND("GEN_002", "Resource not found", HttpStatus.NOT_FOUND),
    VALIDATION_ERROR("GEN_003", "Request validation failed", HttpStatus.BAD_REQUEST),
    CONFLICT("GEN_004", "A conflict occurred with the current state of the resource", HttpStatus.CONFLICT),
    INTERNAL_ERROR("GEN_005", "An unexpected error occurred. Please try again.", HttpStatus.INTERNAL_SERVER_ERROR),
    SERVICE_UNAVAILABLE("GEN_006", "Service is temporarily unavailable", HttpStatus.SERVICE_UNAVAILABLE);

    private final String code;
    private final String message;
    private final HttpStatus status;

    ErrorCode(String code, String message, HttpStatus status) {
        this.code = code;
        this.message = message;
        this.status = status;
    }
}
