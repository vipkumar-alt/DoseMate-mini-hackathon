package com.dosemate.schedule;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.List;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class ScheduleResponse {
    private String id;
    private String medicationId;
    private String userId;
    private MedicationScheduleEntity.ScheduleType scheduleType;
    private List<String> localTimes;
    private List<Integer> weekdays;
    private Integer intervalHours;
    private String intervalStartLocal;
    private String timezone;
    private boolean reminderEnabled;
    private int responseWindowMinutes;
    private boolean active;
    private int version;
    private Instant createdAt;
    private Instant updatedAt;
}
