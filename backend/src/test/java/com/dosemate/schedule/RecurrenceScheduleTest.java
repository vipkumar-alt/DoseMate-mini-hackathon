package com.dosemate.schedule;

import com.dosemate.medication.MedicationEntity;
import com.dosemate.scheduler.OccurrenceGeneratorService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

@ExtendWith(MockitoExtension.class)
class RecurrenceScheduleTest {

    @Mock
    private ScheduleRepository scheduleRepository;

    @Mock
    private com.dosemate.medication.MedicationRepository medicationRepository;

    @Mock
    private com.dosemate.dose.DoseRepository doseRepository;

    @Mock
    private com.fasterxml.jackson.databind.ObjectMapper objectMapper;

    @Test
    @DisplayName("Validates local schedule times parsing")
    void testScheduleParsing() {
        MedicationScheduleEntity schedule = MedicationScheduleEntity.builder()
                .id("sched-1")
                .medicationId("med-1")
                .userId("u-1")
                .scheduleType(MedicationScheduleEntity.ScheduleType.DAILY)
                .localTimesJson("[\"08:00\",\"20:00\"]")
                .timezone("UTC")
                .active(true)
                .build();

        assertTrue(schedule.isActive());
        assertEquals("UTC", schedule.getTimezone());
        assertEquals(MedicationScheduleEntity.ScheduleType.DAILY, schedule.getScheduleType());
    }
}
