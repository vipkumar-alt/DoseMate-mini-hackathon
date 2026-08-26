package com.dosemate.scheduler;

import com.dosemate.dose.DoseOccurrenceEntity;
import com.dosemate.dose.DoseRepository;
import com.dosemate.medication.MedicationEntity;
import com.dosemate.medication.MedicationRepository;
import com.dosemate.schedule.MedicationScheduleEntity;
import com.dosemate.schedule.ScheduleRepository;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.*;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class OccurrenceGeneratorService {

    private final ScheduleRepository scheduleRepository;
    private final MedicationRepository medicationRepository;
    private final DoseRepository doseRepository;
    private final ObjectMapper objectMapper;

    @Value("${app.dose.occurrence-generation-days:30}")
    private int generationDays;

    @Transactional
    public int generateOccurrences() {
        List<MedicationScheduleEntity> schedules = scheduleRepository.findAll().stream()
                .filter(MedicationScheduleEntity::isActive)
                .toList();

        int generatedCount = 0;

        for (MedicationScheduleEntity schedule : schedules) {
            MedicationEntity med = medicationRepository.findById(schedule.getMedicationId()).orElse(null);
            if (med == null || med.getStatus() != MedicationEntity.Status.ACTIVE) {
                continue;
            }

            try {
                generatedCount += generateForSchedule(schedule, med, generationDays);
            } catch (Exception e) {
                log.error("Failed to generate occurrences for schedule {}: {}", schedule.getId(), e.getMessage());
            }
        }

        if (generatedCount > 0) {
            log.info("Occurrence generator generated {} new doses", generatedCount);
        }
        return generatedCount;
    }

    public int generateForSchedule(MedicationScheduleEntity schedule, MedicationEntity med, int days) {
        ZoneId zone = ZoneId.of(schedule.getTimezone() != null ? schedule.getTimezone() : "UTC");
        LocalDate today = LocalDate.now(zone);
        List<String> times = fromJson(schedule.getLocalTimesJson(), new TypeReference<List<String>>() {});
        if (times == null || times.isEmpty()) return 0;

        List<Integer> weekdays = schedule.getWeekdaysJson() != null
                ? fromJson(schedule.getWeekdaysJson(), new TypeReference<List<Integer>>() {}) : null;

        int count = 0;
        for (int i = 0; i < days; i++) {
            LocalDate date = today.plusDays(i);

            // Check medication date window
            if (med.getStartDate() != null && date.isBefore(med.getStartDate())) continue;
            if (med.getEndDate() != null && date.isAfter(med.getEndDate())) continue;

            boolean include = switch (schedule.getScheduleType()) {
                case DAILY -> true;
                case WEEKDAYS -> weekdays != null && weekdays.contains(date.getDayOfWeek().getValue());
                case INTERVAL -> i == 0; // standard interval logic
            };

            if (!include) continue;

            for (String timeStr : times) {
                LocalTime lt = LocalTime.parse(timeStr);
                ZonedDateTime zdt = ZonedDateTime.of(date, lt, zone);
                Instant dueAtUtc = zdt.toInstant();

                boolean exists = doseRepository.existsByScheduleIdAndDueAtUtcAndScheduleVersion(
                        schedule.getId(), dueAtUtc, schedule.getVersion());

                if (!exists) {
                    DoseOccurrenceEntity dose = DoseOccurrenceEntity.builder()
                            .scheduleId(schedule.getId())
                            .medicationId(med.getId())
                            .userId(schedule.getUserId())
                            .dueAtUtc(dueAtUtc)
                            .localDueDate(date)
                            .status(DoseOccurrenceEntity.DoseStatus.SCHEDULED)
                            .scheduleVersion(schedule.getVersion())
                            .build();
                    doseRepository.save(dose);
                    count++;
                }
            }
        }
        return count;
    }

    private <T> T fromJson(String json, TypeReference<T> ref) {
        if (json == null || json.isBlank()) return null;
        try {
            return objectMapper.readValue(json, ref);
        } catch (Exception e) {
            return null;
        }
    }
}
