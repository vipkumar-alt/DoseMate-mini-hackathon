package com.dosemate.adherence;

import com.dosemate.dose.DoseOccurrenceEntity;
import com.dosemate.dose.DoseRepository;
import com.dosemate.medication.MedicationEntity;
import com.dosemate.medication.MedicationRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AdherenceCalculationTest {

    @Mock
    private DoseRepository doseRepository;

    @Mock
    private MedicationRepository medicationRepository;

    @InjectMocks
    private AdherenceService adherenceService;

    @Test
    @DisplayName("Calculates adherence percentage correctly: taken / eligible * 100")
    void testAdherenceCalculation() {
        Instant from = Instant.now().minusSeconds(86400 * 7);
        Instant to = Instant.now();

        List<DoseOccurrenceEntity> doses = List.of(
                createDose("m1", DoseOccurrenceEntity.DoseStatus.TAKEN),
                createDose("m1", DoseOccurrenceEntity.DoseStatus.TAKEN),
                createDose("m1", DoseOccurrenceEntity.DoseStatus.TAKEN),
                createDose("m1", DoseOccurrenceEntity.DoseStatus.SKIPPED),
                createDose("m1", DoseOccurrenceEntity.DoseStatus.MISSED)
        );

        when(doseRepository.findEligibleDoses(any(), any(), any())).thenReturn(doses);
        when(medicationRepository.findAllById(any())).thenReturn(List.of(
                MedicationEntity.builder().id("m1").name("Aspirin").build()
        ));

        AdherenceSummaryResponse summary = adherenceService.getSummary("u1", from, to);

        assertEquals(5, summary.getEligibleDoses());
        assertEquals(3, summary.getTotalTaken());
        assertEquals(1, summary.getTotalSkipped());
        assertEquals(1, summary.getTotalMissed());
        // 3 / 5 = 60.0%
        assertEquals(60.0, summary.getAdherenceRate());
    }

    private DoseOccurrenceEntity createDose(String medId, DoseOccurrenceEntity.DoseStatus status) {
        return DoseOccurrenceEntity.builder()
                .id("d-" + Math.random())
                .userId("u1")
                .medicationId(medId)
                .status(status)
                .build();
    }
}
