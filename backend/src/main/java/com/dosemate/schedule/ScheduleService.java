package com.dosemate.schedule;

import com.dosemate.common.exception.AppException;
import com.dosemate.common.exception.ErrorCode;
import com.dosemate.medication.MedicationService;
import com.dosemate.medication.MedicationEntity;
import com.dosemate.scheduler.OccurrenceGeneratorService;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.*;
import java.time.format.DateTimeFormatter;
import java.util.*;

@Service
@RequiredArgsConstructor
@Slf4j
public class ScheduleService {

    private final ScheduleRepository scheduleRepository;
    private final MedicationService medicationService;
    private final OccurrenceGeneratorService occurrenceGeneratorService;
    private final ObjectMapper objectMapper;

    @Transactional(readOnly = true)
    public List<ScheduleResponse> getSchedulesForMedication(String userId, String medicationId) {
        // Verify ownership
        medicationService.getOwnedMedication(userId, medicationId);
        return scheduleRepository.findAll()
            .stream()
            .filter(s -> medicationId.equals(s.getMedicationId()) && s.isActive())
            .map(this::toResponse)
            .toList();
    }

    @Transactional
    public ScheduleResponse createSchedule(String userId, String medicationId, CreateScheduleRequest request) {
        medicationService.getOwnedMedication(userId, medicationId);
        validateTimezone(request.getTimezone());

        MedicationScheduleEntity schedule = MedicationScheduleEntity.builder()
            .medicationId(medicationId)
            .userId(userId)
            .scheduleType(request.getScheduleType())
            .localTimesJson(toJson(request.getLocalTimes()))
            .weekdaysJson(request.getWeekdays() != null ? toJson(request.getWeekdays()) : null)
            .intervalHours(request.getIntervalHours())
            .intervalStartLocal(parseTime(request.getIntervalStartLocal()))
            .timezone(request.getTimezone())
            .reminderEnabled(request.isReminderEnabled())
            .responseWindowMinutes(request.getResponseWindowMinutes())
            .build();

        scheduleRepository.save(schedule);

        // Generate the first rolling window immediately. This makes a newly
        // confirmed medication visible on the dashboard without waiting for
        // the background generator (which runs every six hours).
        MedicationEntity medication = medicationService.getOwnedMedication(userId, medicationId);
        occurrenceGeneratorService.generateForSchedule(schedule, medication, 30);

        log.info("Schedule {} created for medication {}", schedule.getId(), medicationId);
        return toResponse(schedule);
    }

    @Transactional
    public ScheduleResponse updateSchedule(String userId, String scheduleId, CreateScheduleRequest request) {
        MedicationScheduleEntity existing = scheduleRepository.findByIdAndUserId(scheduleId, userId)
            .orElseThrow(() -> new AppException(ErrorCode.SCHEDULE_NOT_FOUND));

        if (request.getExpectedVersion() != null && existing.getVersion() != request.getExpectedVersion()) {
            throw new AppException(ErrorCode.SCHEDULE_VERSION_CONFLICT);
        }

        validateTimezone(request.getTimezone());
        existing.setScheduleType(request.getScheduleType());
        existing.setLocalTimesJson(toJson(request.getLocalTimes()));
        existing.setWeekdaysJson(request.getWeekdays() != null ? toJson(request.getWeekdays()) : null);
        existing.setIntervalHours(request.getIntervalHours());
        existing.setIntervalStartLocal(parseTime(request.getIntervalStartLocal()));
        existing.setTimezone(request.getTimezone());
        existing.setReminderEnabled(request.isReminderEnabled());
        existing.setResponseWindowMinutes(request.getResponseWindowMinutes());
        existing.setVersion(existing.getVersion() + 1);

        scheduleRepository.save(existing);
        return toResponse(existing);
    }

    @Transactional
    public void deactivateSchedule(String userId, String scheduleId) {
        MedicationScheduleEntity schedule = scheduleRepository.findByIdAndUserId(scheduleId, userId)
            .orElseThrow(() -> new AppException(ErrorCode.SCHEDULE_NOT_FOUND));
        schedule.setActive(false);
        scheduleRepository.save(schedule);
    }

    @Transactional(readOnly = true)
    public List<String> previewSchedule(CreateScheduleRequest request, int days) {
        validateTimezone(request.getTimezone());
        ZoneId zone = ZoneId.of(request.getTimezone());
        List<String> occurrences = new ArrayList<>();
        LocalDate today = LocalDate.now(zone);
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

        List<String> times = request.getLocalTimes();
        if (times == null || times.isEmpty()) return occurrences;

        for (int d = 0; d < days; d++) {
            LocalDate date = today.plusDays(d);
            boolean include = switch (request.getScheduleType()) {
                case DAILY -> true;
                case WEEKDAYS -> {
                    int dow = date.getDayOfWeek().getValue(); // 1=Mon
                    yield request.getWeekdays() != null && request.getWeekdays().contains(dow);
                }
                case INTERVAL -> d == 0; // simplified preview for interval
            };
            if (include) {
                for (String t : times) {
                    LocalDateTime ldt = LocalDateTime.of(date, LocalTime.parse(t));
                    occurrences.add(ldt.format(formatter));
                }
            }
        }
        return occurrences;
    }

    // ── helpers ──────────────────────────────────────────────────────────────

    public ScheduleResponse toResponse(MedicationScheduleEntity s) {
        return ScheduleResponse.builder()
            .id(s.getId())
            .medicationId(s.getMedicationId())
            .userId(s.getUserId())
            .scheduleType(s.getScheduleType())
            .localTimes(fromJson(s.getLocalTimesJson(), new TypeReference<List<String>>() {}))
            .weekdays(s.getWeekdaysJson() != null
                ? fromJson(s.getWeekdaysJson(), new TypeReference<List<Integer>>() {}) : null)
            .intervalHours(s.getIntervalHours())
            .intervalStartLocal(s.getIntervalStartLocal() != null
                ? s.getIntervalStartLocal().toString() : null)
            .timezone(s.getTimezone())
            .reminderEnabled(s.isReminderEnabled())
            .responseWindowMinutes(s.getResponseWindowMinutes())
            .active(s.isActive())
            .version(s.getVersion())
            .createdAt(s.getCreatedAt())
            .updatedAt(s.getUpdatedAt())
            .build();
    }

    private String toJson(Object value) {
        try {
            return objectMapper.writeValueAsString(value);
        } catch (JsonProcessingException e) {
            throw new AppException(ErrorCode.INTERNAL_ERROR);
        }
    }

    private <T> T fromJson(String json, TypeReference<T> type) {
        if (json == null) return null;
        try {
            return objectMapper.readValue(json, type);
        } catch (JsonProcessingException e) {
            return null;
        }
    }

    private LocalTime parseTime(String time) {
        if (time == null || time.isBlank()) return null;
        return LocalTime.parse(time);
    }

    private void validateTimezone(String tz) {
        try {
            ZoneId.of(tz);
        } catch (Exception e) {
            throw new AppException(ErrorCode.VALIDATION_FAILED, "Invalid timezone: " + tz);
        }
    }
}
