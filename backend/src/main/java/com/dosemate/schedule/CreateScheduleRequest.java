package com.dosemate.schedule;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.List;

@Data
public class CreateScheduleRequest {

    @NotNull
    private MedicationScheduleEntity.ScheduleType scheduleType;

    @NotEmpty
    private List<String> localTimes; // e.g. ["08:00", "20:00"]

    private List<Integer> weekdays;  // 1=Mon … 7=Sun, only for WEEKDAYS

    private Integer intervalHours;   // only for INTERVAL

    private String intervalStartLocal; // e.g. "08:00", only for INTERVAL

    @NotNull
    private String timezone;         // IANA timezone

    private boolean reminderEnabled = true;

    private int responseWindowMinutes = 60;

    private Integer expectedVersion; // for optimistic concurrency on updates
}
