package com.dosemate.adherence;

import com.dosemate.dose.DoseOccurrenceEntity;
import com.dosemate.dose.DoseRepository;
import com.dosemate.medication.MedicationEntity;
import com.dosemate.medication.MedicationRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class AdherenceService {

    private final DoseRepository doseRepository;
    private final MedicationRepository medicationRepository;

    @Transactional(readOnly = true)
    public AdherenceSummaryResponse getSummary(String userId, Instant from, Instant to) {
        List<DoseOccurrenceEntity> doses = doseRepository.findEligibleDoses(userId, from, to);

        int totalTaken = 0;
        int totalSkipped = 0;
        int totalMissed = 0;

        Map<String, List<DoseOccurrenceEntity>> byMed = new HashMap<>();

        for (DoseOccurrenceEntity d : doses) {
            byMed.computeIfAbsent(d.getMedicationId(), k -> new ArrayList<>()).add(d);
            if (d.getStatus() == DoseOccurrenceEntity.DoseStatus.TAKEN) totalTaken++;
            else if (d.getStatus() == DoseOccurrenceEntity.DoseStatus.SKIPPED) totalSkipped++;
            else if (d.getStatus() == DoseOccurrenceEntity.DoseStatus.MISSED) totalMissed++;
        }

        int eligibleDoses = totalTaken + totalSkipped + totalMissed;
        double rate = eligibleDoses > 0 ? ((double) totalTaken / eligibleDoses) * 100.0 : 100.0;
        rate = Math.round(rate * 10.0) / 10.0;

        List<MedicationAdherenceResponse> medSummaries = new ArrayList<>();
        Map<String, String> medNames = medicationRepository.findAllById(byMed.keySet())
                .stream().collect(Collectors.toMap(MedicationEntity::getId, MedicationEntity::getName));

        for (Map.Entry<String, List<DoseOccurrenceEntity>> entry : byMed.entrySet()) {
            String medId = entry.getKey();
            List<DoseOccurrenceEntity> medDoses = entry.getValue();
            int medTaken = (int) medDoses.stream().filter(d -> d.getStatus() == DoseOccurrenceEntity.DoseStatus.TAKEN).count();
            int medSkipped = (int) medDoses.stream().filter(d -> d.getStatus() == DoseOccurrenceEntity.DoseStatus.SKIPPED).count();
            int medMissed = (int) medDoses.stream().filter(d -> d.getStatus() == DoseOccurrenceEntity.DoseStatus.MISSED).count();
            int medEligible = medTaken + medSkipped + medMissed;
            double medRate = medEligible > 0 ? ((double) medTaken / medEligible) * 100.0 : 100.0;
            medRate = Math.round(medRate * 10.0) / 10.0;

            medSummaries.add(MedicationAdherenceResponse.builder()
                    .medicationId(medId)
                    .medicationName(medNames.getOrDefault(medId, "Unknown Medication"))
                    .totalTaken(medTaken)
                    .totalSkipped(medSkipped)
                    .totalMissed(medMissed)
                    .eligibleDoses(medEligible)
                    .adherenceRate(medRate)
                    .build());
        }

        return AdherenceSummaryResponse.builder()
                .from(from)
                .to(to)
                .totalScheduled(eligibleDoses)
                .totalTaken(totalTaken)
                .totalSkipped(totalSkipped)
                .totalMissed(totalMissed)
                .eligibleDoses(eligibleDoses)
                .adherenceRate(rate)
                .byMedication(medSummaries)
                .build();
    }

    @Transactional(readOnly = true)
    public List<MedicationAdherenceResponse> getByMedication(String userId, Instant from, Instant to) {
        return getSummary(userId, from, to).getByMedication();
    }

    @Transactional(readOnly = true)
    public List<AdherenceTrendPoint> getTrend(String userId, String period, String timezoneStr) {
        ZoneId zone = ZoneId.of(timezoneStr != null ? timezoneStr : "UTC");
        int days = "30d".equalsIgnoreCase(period) ? 30 : 7;
        LocalDate today = LocalDate.now(zone);
        LocalDate startDay = today.minusDays(days - 1);

        Instant from = startDay.atStartOfDay(zone).toInstant();
        Instant to = today.plusDays(1).atStartOfDay(zone).toInstant();

        List<DoseOccurrenceEntity> doses = doseRepository.findEligibleDoses(userId, from, to);
        Map<LocalDate, List<DoseOccurrenceEntity>> groupedByDate = doses.stream()
                .collect(Collectors.groupingBy(DoseOccurrenceEntity::getLocalDueDate));

        List<AdherenceTrendPoint> trend = new ArrayList<>();
        for (int i = 0; i < days; i++) {
            LocalDate current = startDay.plusDays(i);
            List<DoseOccurrenceEntity> dayDoses = groupedByDate.getOrDefault(current, Collections.emptyList());

            int taken = (int) dayDoses.stream().filter(d -> d.getStatus() == DoseOccurrenceEntity.DoseStatus.TAKEN).count();
            int skipped = (int) dayDoses.stream().filter(d -> d.getStatus() == DoseOccurrenceEntity.DoseStatus.SKIPPED).count();
            int missed = (int) dayDoses.stream().filter(d -> d.getStatus() == DoseOccurrenceEntity.DoseStatus.MISSED).count();
            int eligible = taken + skipped + missed;
            double rate = eligible > 0 ? ((double) taken / eligible) * 100.0 : 100.0;
            rate = Math.round(rate * 10.0) / 10.0;

            trend.add(AdherenceTrendPoint.builder()
                    .date(current)
                    .taken(taken)
                    .skipped(skipped)
                    .missed(missed)
                    .totalEligible(eligible)
                    .adherenceRate(rate)
                    .build());
        }

        return trend;
    }
}
