package com.dosemate.dose;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.UuidGenerator;

import java.time.Instant;

@Entity
@Table(name = "dose_status_events")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class DoseStatusEventEntity {

    @Id
    @UuidGenerator
    @Column(name = "id", length = 36, columnDefinition = "CHAR(36)", nullable = false, updatable = false)
    private String id;

    @Column(name = "dose_occurrence_id", nullable = false, length = 36, columnDefinition = "CHAR(36)")
    private String doseOccurrenceId;

    @Column(name = "user_id", nullable = false, length = 36, columnDefinition = "CHAR(36)")
    private String userId;

    @Enumerated(EnumType.STRING)
    @Column(name = "previous_status", length = 15)
    private DoseOccurrenceEntity.DoseStatus previousStatus;

    @Enumerated(EnumType.STRING)
    @Column(name = "new_status", nullable = false, length = 15)
    private DoseOccurrenceEntity.DoseStatus newStatus;

    @Column(name = "event_time_utc", nullable = false)
    @Builder.Default
    private Instant eventTimeUtc = Instant.now();

    @Enumerated(EnumType.STRING)
    @Column(name = "source", nullable = false, length = 20)
    private DoseOccurrenceEntity.ResponseSource source;

    @Column(name = "idempotency_key", unique = true, length = 255)
    private String idempotencyKey;

    @Column(name = "correction_reason", columnDefinition = "TEXT")
    private String correctionReason;
}
