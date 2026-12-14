package com.dosemate.notification;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.UuidGenerator;

import java.time.Instant;

@Entity
@Table(name = "notification_attempts")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class NotificationAttemptEntity {

    @Id
    @UuidGenerator
    @Column(name = "id", length = 36, columnDefinition = "CHAR(36)", nullable = false, updatable = false)
    private String id;

    @Column(name = "user_id", nullable = false, length = 36, columnDefinition = "CHAR(36)")
    private String userId;

    @Column(name = "dose_occurrence_id", length = 36, columnDefinition = "CHAR(36)")
    private String doseOccurrenceId;

    @Column(name = "type", nullable = false, length = 50)
    private String type; // REMINDER, MISSED_DOSE, REFILL, CAREGIVER_ALERT

    @Column(name = "channel", nullable = false, length = 50)
    private String channel; // PUSH, EMAIL

    @Column(name = "recipient_reference", length = 500)
    private String recipientReference;

    @Column(name = "scheduled_at_utc")
    private Instant scheduledAtUtc;

    @Column(name = "attempted_at_utc")
    private Instant attemptedAtUtc;

    @Column(name = "delivery_status", nullable = false, length = 50)
    @Builder.Default
    private String deliveryStatus = "PENDING"; // PENDING, DELIVERED, FAILED

    @Column(name = "provider_message_id", length = 255)
    private String providerMessageId;

    @Column(name = "retry_count", nullable = false)
    @Builder.Default
    private int retryCount = 0;

    @Column(name = "failure_code", length = 100)
    private String failureCode;

    @Column(name = "created_at", nullable = false, updatable = false)
    @Builder.Default
    private Instant createdAt = Instant.now();
}
