package com.dosemate.dose;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.time.LocalDate;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class DoseOccurrenceResponse {
    private String id;
    private String scheduleId;
    private String medicationId;
    private String medicationName;
    private String dosageValue;
    private String dosageUnit;
    private String userId;
    private Instant dueAtUtc;
    private LocalDate localDueDate;
    private DoseOccurrenceEntity.DoseStatus status;
    private Instant snoozedUntilUtc;
    private Instant respondedAtUtc;
    private DoseOccurrenceEntity.ResponseSource responseSource;
    private Instant createdAt;
    private Instant updatedAt;
}
