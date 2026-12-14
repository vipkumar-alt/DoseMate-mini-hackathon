package com.dosemate.dose;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.UuidGenerator;

import java.time.Instant;
import java.time.LocalDate;

@Entity
@Table(name = "dose_occurrences")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class DoseOccurrenceEntity {

    public enum DoseStatus {
        SCHEDULED, SNOOZED, TAKEN, SKIPPED, MISSED
    }

    public enum ResponseSource {
        APP, NOTIFICATION, CAREGIVER, SYSTEM
    }

    @Id
    @UuidGenerator
    @Column(name = "id", length = 36, columnDefinition = "CHAR(36)", nullable = false, updatable = false)
    private String id;

    @Column(name = "schedule_id", nullable = false, length = 36, columnDefinition = "CHAR(36)")
    private String scheduleId;

    @Column(name = "medication_id", nullable = false, length = 36, columnDefinition = "CHAR(36)")
    private String medicationId;

    @Column(name = "user_id", nullable = false, length = 36, columnDefinition = "CHAR(36)")
    private String userId;

    @Column(name = "due_at_utc", nullable = false)
    private Instant dueAtUtc;

    @Column(name = "local_due_date", nullable = false)
    private LocalDate localDueDate;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 15)
    @Builder.Default
    private DoseStatus status = DoseStatus.SCHEDULED;

    @Column(name = "snoozed_until_utc")
    private Instant snoozedUntilUtc;

    @Column(name = "responded_at_utc")
    private Instant respondedAtUtc;

    @Enumerated(EnumType.STRING)
    @Column(name = "response_source", length = 20)
    private ResponseSource responseSource;

    @Column(name = "schedule_version", nullable = false)
    @Builder.Default
    private int scheduleVersion = 1;

    @Column(name = "created_at", nullable = false, updatable = false)
    @Builder.Default
    private Instant createdAt = Instant.now();

    @Column(name = "updated_at", nullable = false)
    @Builder.Default
    private Instant updatedAt = Instant.now();

    @PreUpdate
    public void preUpdate() {
        this.updatedAt = Instant.now();
    }
}
