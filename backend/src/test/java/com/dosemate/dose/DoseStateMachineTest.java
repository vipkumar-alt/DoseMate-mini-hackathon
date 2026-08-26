package com.dosemate.dose;

import com.dosemate.common.exception.AppException;
import com.dosemate.medication.MedicationEntity;
import com.dosemate.medication.MedicationRepository;
import com.dosemate.medication.MedicationService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class DoseStateMachineTest {

    @Mock
    private DoseRepository doseRepository;

    @Mock
    private DoseStatusEventRepository eventRepository;

    @Mock
    private MedicationRepository medicationRepository;

    @Mock
    private MedicationService medicationService;

    @InjectMocks
    private DoseService doseService;

    private DoseOccurrenceEntity scheduledDose;
    private MedicationEntity medication;

    @BeforeEach
    void setUp() {
        medication = MedicationEntity.builder()
                .id("med-1")
                .userId("user-1")
                .name("Metformin")
                .dosageValue("500")
                .dosageUnit("mg")
                .unitsPerDose(BigDecimal.ONE)
                .quantityRemaining(new BigDecimal("30"))
                .build();

        scheduledDose = DoseOccurrenceEntity.builder()
                .id("dose-1")
                .userId("user-1")
                .medicationId("med-1")
                .scheduleId("sched-1")
                .dueAtUtc(Instant.now())
                .localDueDate(LocalDate.now())
                .status(DoseOccurrenceEntity.DoseStatus.SCHEDULED)
                .build();
    }

    @Test
    @DisplayName("SCHEDULED -> TAKEN decreases refill quantity and sets respondedAt")
    void testMarkTaken() {
        when(doseRepository.findByIdAndUserId("dose-1", "user-1")).thenReturn(Optional.of(scheduledDose));
        when(medicationRepository.findById("med-1")).thenReturn(Optional.of(medication));
        when(doseRepository.save(any())).thenAnswer(i -> i.getArgument(0));

        DoseOccurrenceResponse response = doseService.markTaken("user-1", "dose-1", "key-123");

        assertNotNull(response);
        assertEquals(DoseOccurrenceEntity.DoseStatus.TAKEN, response.getStatus());
        verify(medicationService, times(1)).decrementQuantity("med-1", BigDecimal.ONE);
        verify(eventRepository, times(1)).save(any());
    }

    @Test
    @DisplayName("SCHEDULED -> SKIPPED does not change refill count")
    void testMarkSkipped() {
        when(doseRepository.findByIdAndUserId("dose-1", "user-1")).thenReturn(Optional.of(scheduledDose));
        when(medicationRepository.findById("med-1")).thenReturn(Optional.of(medication));
        when(doseRepository.save(any())).thenAnswer(i -> i.getArgument(0));

        DoseOccurrenceResponse response = doseService.markSkipped("user-1", "dose-1", "key-skip");

        assertEquals(DoseOccurrenceEntity.DoseStatus.SKIPPED, response.getStatus());
        verify(medicationService, never()).decrementQuantity(any(), any());
    }

    @Test
    @DisplayName("Cannot take an already finalized dose")
    void testCannotTakeFinalized() {
        scheduledDose.setStatus(DoseOccurrenceEntity.DoseStatus.TAKEN);
        when(doseRepository.findByIdAndUserId("dose-1", "user-1")).thenReturn(Optional.of(scheduledDose));

        assertThrows(AppException.class, () -> doseService.markTaken("user-1", "dose-1", "key-dup"));
    }

    @Test
    @DisplayName("SCHEDULED -> SNOOZED sets snooze time")
    void testSnooze() {
        when(doseRepository.findByIdAndUserId("dose-1", "user-1")).thenReturn(Optional.of(scheduledDose));
        when(medicationRepository.findById("med-1")).thenReturn(Optional.of(medication));
        when(doseRepository.save(any())).thenAnswer(i -> i.getArgument(0));

        Instant snoozeTime = Instant.now().plusSeconds(1800);
        DoseOccurrenceResponse response = doseService.snooze("user-1", "dose-1", snoozeTime, "key-snooze");

        assertEquals(DoseOccurrenceEntity.DoseStatus.SNOOZED, response.getStatus());
        assertEquals(snoozeTime, response.getSnoozedUntilUtc());
    }
}
