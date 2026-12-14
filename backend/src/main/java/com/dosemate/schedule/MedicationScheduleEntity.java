package com.dosemate.schedule;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.UuidGenerator;

import java.time.Instant;
import java.time.LocalTime;

@Entity
@Table(name = "medication_schedules")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class MedicationScheduleEntity {

    public enum ScheduleType {
        DAILY, WEEKDAYS, INTERVAL
    }

    @Id
    @UuidGenerator
    @Column(name = "id", length = 36, columnDefinition = "CHAR(36)", nullable = false, updatable = false)
    private String id;

    @Column(name = "medication_id", nullable = false, length = 36, columnDefinition = "CHAR(36)")
    private String medicationId;

    @Column(name = "user_id", nullable = false, length = 36, columnDefinition = "CHAR(36)")
    private String userId;

    @Enumerated(EnumType.STRING)
    @Column(name = "schedule_type", nullable = false, length = 20)
    private ScheduleType scheduleType;

    /**
     * JSON array of local times, e.g. ["08:00","20:00"].
     * Stored as a plain VARCHAR/TEXT column and serialized/deserialized manually.
     */
    @Column(name = "local_times", nullable = false, columnDefinition = "JSON")
    private String localTimesJson;

    /**
     * JSON array of weekday integers (1=Mon … 7=Sun).
     * Used when schedule_type = WEEKDAYS.
     */
    @Column(name = "weekdays", columnDefinition = "JSON")
    private String weekdaysJson;

    @Column(name = "interval_hours")
    private Integer intervalHours;

    @Column(name = "interval_start_local")
    private LocalTime intervalStartLocal;

    @Column(name = "timezone", nullable = false, length = 100)
    private String timezone;

    @Column(name = "reminder_enabled", nullable = false)
    @Builder.Default
    private boolean reminderEnabled = true;

    @Column(name = "response_window_minutes", nullable = false)
    @Builder.Default
    private int responseWindowMinutes = 60;

    @Column(name = "active", nullable = false)
    @Builder.Default
    private boolean active = true;

    @Column(name = "version", nullable = false)
    @Builder.Default
    private int version = 1;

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
