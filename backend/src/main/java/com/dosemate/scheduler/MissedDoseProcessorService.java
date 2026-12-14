package com.dosemate.scheduler;

import com.dosemate.dose.DoseOccurrenceEntity;
import com.dosemate.dose.DoseRepository;
import com.dosemate.dose.DoseService;
import com.dosemate.schedule.MedicationScheduleEntity;
import com.dosemate.schedule.ScheduleRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class MissedDoseProcessorService {

    private final DoseRepository doseRepository;
    private final ScheduleRepository scheduleRepository;
    private final DoseService doseService;

    @Value("${app.dose.default-response-window-minutes:60}")
    private int defaultResponseWindowMinutes;

    @Transactional
    public int processMissedDoses() {
        // Query doses due in the past
        Instant now = Instant.now();
        List<DoseOccurrenceEntity> overdueCandidates = doseRepository.findOverdueDoses(now);

        int missedCount = 0;
        for (DoseOccurrenceEntity dose : overdueCandidates) {
            int window = defaultResponseWindowMinutes;
            if (dose.getScheduleId() != null) {
                var schedule = scheduleRepository.findById(dose.getScheduleId()).orElse(null);
                if (schedule != null && schedule.getResponseWindowMinutes() > 0) {
                    window = schedule.getResponseWindowMinutes();
                }
            }

            Instant deadline = dose.getStatus() == DoseOccurrenceEntity.DoseStatus.SNOOZED && dose.getSnoozedUntilUtc() != null
                    ? dose.getSnoozedUntilUtc().plus(window, ChronoUnit.MINUTES)
                    : dose.getDueAtUtc().plus(window, ChronoUnit.MINUTES);

            if (now.isAfter(deadline)) {
                doseService.markMissed(dose);
                missedCount++;
            }
        }

        if (missedCount > 0) {
            log.info("Missed dose processor marked {} doses as MISSED", missedCount);
        }
        return missedCount;
    }
}
