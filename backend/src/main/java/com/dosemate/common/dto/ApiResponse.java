package com.dosemate.common.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.Map;

/**
 * Uniform API response envelope.
 *
 * <p>All endpoints return one of:
 * <ul>
 *   <li>{@code ApiResponse.ok(data)} — success with a payload</li>
 *   <li>{@code ApiResponse.ok()} — success with no payload (e.g. DELETE)</li>
 *   <li>{@code ApiResponse.error(...)} — failure with a code and message</li>
 *   <li>{@code ApiResponse.validationError(...)} — failure with field-level errors</li>
 * </ul>
 *
 * @param <T> type of the {@code data} field
 */
@Getter
@NoArgsConstructor(access = AccessLevel.PRIVATE)
@AllArgsConstructor(access = AccessLevel.PRIVATE)
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ApiResponse<T> {

    private boolean success;
    private T data;
    private String code;
    private String message;
    private Map<String, String> fieldErrors;
    private String requestId;
    private Instant timestamp;

    // ── Success ───────────────────────────────────────────────────────────

    /** Success response with a data payload. */
    public static <T> ApiResponse<T> ok(T data) {
        return new ApiResponse<>(true, data, null, null, null, null, Instant.now());
    }

    /** Success response with no data (e.g. for DELETE / action endpoints). */
    public static ApiResponse<Void> ok() {
        return new ApiResponse<>(true, null, null, null, null, null, Instant.now());
    }

    /** Success response with a message (e.g. "Invitation sent"). */
    public static <T> ApiResponse<T> ok(T data, String message) {
        return new ApiResponse<>(true, data, null, message, null, null, Instant.now());
    }

    // ── Error ─────────────────────────────────────────────────────────────

    /** Error response with a code and message. */
    public static <T> ApiResponse<T> error(String code, String message, String requestId) {
        return new ApiResponse<>(false, null, code, message, null, requestId, Instant.now());
    }

    /** Validation error response with field-level details. */
    public static <T> ApiResponse<T> validationError(
            String code, String message,
            Map<String, String> fieldErrors,
            String requestId) {
        return new ApiResponse<>(false, null, code, message, fieldErrors, requestId, Instant.now());
    }
}
