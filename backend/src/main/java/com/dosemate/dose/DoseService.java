package com.dosemate.dose;

import com.dosemate.common.exception.AppException;
import com.dosemate.common.exception.ErrorCode;
import com.dosemate.medication.MedicationEntity;
import com.dosemate.medication.MedicationRepository;
import com.dosemate.medication.MedicationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;
import java.util.Objects;

@Service
@RequiredArgsConstructor
@Slf4j
public class DoseService {

    private final DoseRepository doseRepository;
    private final DoseStatusEventRepository eventRepository;
    private final MedicationRepository medicationRepository;
    private final MedicationService medicationService;

    // ── Queries ──────────────────────────────────────────────────────────────

    @Transactional(readOnly = true)
    public List<DoseOccurrenceResponse> getTodayDoses(String userId, String timezone) {
        ZoneId zone = ZoneId.of(timezone);
        LocalDate today = LocalDate.now(zone);
        return doseRepository.findTodayDoses(userId, today)
            .stream().map(d -> toResponse(d, getMedName(d.getMedicationId()), getMed(d.getMedicationId())))
            .toList();
    }

    @Transactional(readOnly = true)
    public Page<DoseOccurrenceResponse> getDoses(String userId, Instant from, Instant to,
                                                  String medicationId, Pageable pageable) {
        Page<DoseOccurrenceEntity> page = medicationId == null || medicationId.isBlank()
            ? doseRepository.findByUserIdAndDateRange(userId, from, to, pageable)
            : doseRepository.findByUserIdAndMedicationIdAndDateRange(
                userId, medicationId, from, to, pageable);
        return page.map(d -> toResponse(d, getMedName(d.getMedicationId()), getMed(d.getMedicationId())));
    }

    // ── Actions ──────────────────────────────────────────────────────────────

    @Transactional
    public DoseOccurrenceResponse markTaken(String userId, String doseId, String idempotencyKey) {
        DoseOccurrenceEntity dose = getOwnedDose(userId, doseId);
        checkIdempotency(idempotencyKey);
        ensureActionable(dose);

        DoseOccurrenceEntity.DoseStatus prev = dose.getStatus();
        dose.setStatus(DoseOccurrenceEntity.DoseStatus.TAKEN);
        dose.setRespondedAtUtc(Instant.now());
        dose.setResponseSource(DoseOccurrenceEntity.ResponseSource.APP);
        doseRepository.save(dose);

        // Decrement refill quantity
        MedicationEntity med = getMed(dose.getMedicationId());
        if (med != null && med.getUnitsPerDose() != null) {
            medicationService.decrementQuantity(dose.getMedicationId(), med.getUnitsPerDose());
        }

        recordEvent(dose, prev, DoseOccurrenceEntity.DoseStatus.TAKEN,
            DoseOccurrenceEntity.ResponseSource.APP, idempotencyKey, null);
        return toResponse(dose, getMedName(dose.getMedicationId()), med);
    }

    @Transactional
    public DoseOccurrenceResponse markSkipped(String userId, String doseId, String idempotencyKey) {
        DoseOccurrenceEntity dose = getOwnedDose(userId, doseId);
        checkIdempotency(idempotencyKey);
        ensureActionable(dose);

        DoseOccurrenceEntity.DoseStatus prev = dose.getStatus();
        dose.setStatus(DoseOccurrenceEntity.DoseStatus.SKIPPED);
        dose.setRespondedAtUtc(Instant.now());
        dose.setResponseSource(DoseOccurrenceEntity.ResponseSource.APP);
        doseRepository.save(dose);

        recordEvent(dose, prev, DoseOccurrenceEntity.DoseStatus.SKIPPED,
            DoseOccurrenceEntity.ResponseSource.APP, idempotencyKey, null);
        return toResponse(dose, getMedName(dose.getMedicationId()), getMed(dose.getMedicationId()));
    }

    @Transactional
    public DoseOccurrenceResponse snooze(String userId, String doseId, Instant snoozeUntil, String idempotencyKey) {
        DoseOccurrenceEntity dose = getOwnedDose(userId, doseId);
        checkIdempotency(idempotencyKey);
        ensureActionable(dose);

        if (snoozeUntil == null || snoozeUntil.isBefore(Instant.now())) {
            throw new AppException(ErrorCode.VALIDATION_FAILED, "Snooze time must be in the future");
        }

        DoseOccurrenceEntity.DoseStatus prev = dose.getStatus();
        dose.setStatus(DoseOccurrenceEntity.DoseStatus.SNOOZED);
        dose.setSnoozedUntilUtc(snoozeUntil);
        doseRepository.save(dose);

        recordEvent(dose, prev, DoseOccurrenceEntity.DoseStatus.SNOOZED,
            DoseOccurrenceEntity.ResponseSource.APP, idempotencyKey, null);
        return toResponse(dose, getMedName(dose.getMedicationId()), getMed(dose.getMedicationId()));
    }

    @Transactional
    public DoseOccurrenceResponse correct(String userId, String doseId,
                                          DoseOccurrenceEntity.DoseStatus newStatus,
                                          String reason, String idempotencyKey) {
        DoseOccurrenceEntity dose = getOwnedDose(userId, doseId);
        checkIdempotency(idempotencyKey);

        DoseOccurrenceEntity.DoseStatus prev = dose.getStatus();
        MedicationEntity med = getMed(dose.getMedicationId());

        // Restore quantity if correcting away from TAKEN
        if (prev == DoseOccurrenceEntity.DoseStatus.TAKEN
                && newStatus != DoseOccurrenceEntity.DoseStatus.TAKEN
                && med != null && med.getUnitsPerDose() != null) {
            medicationService.restoreQuantity(dose.getMedicationId(), med.getUnitsPerDose());
        }
        // Decrement if correcting to TAKEN
        if (prev != DoseOccurrenceEntity.DoseStatus.TAKEN
                && newStatus == DoseOccurrenceEntity.DoseStatus.TAKEN
                && med != null && med.getUnitsPerDose() != null) {
            medicationService.decrementQuantity(dose.getMedicationId(), med.getUnitsPerDose());
        }

        dose.setStatus(newStatus);
        dose.setRespondedAtUtc(Instant.now());
        doseRepository.save(dose);

        recordEvent(dose, prev, newStatus, DoseOccurrenceEntity.ResponseSource.APP, idempotencyKey, reason);
        return toResponse(dose, getMedName(dose.getMedicationId()), med);
    }

    // ── Background job use: mark missed ──────────────────────────────────────

    @Transactional
    public void markMissed(DoseOccurrenceEntity dose) {
        if (dose.getStatus() != DoseOccurrenceEntity.DoseStatus.SCHEDULED
                && dose.getStatus() != DoseOccurrenceEntity.DoseStatus.SNOOZED) return;

        DoseOccurrenceEntity.DoseStatus prev = dose.getStatus();
        dose.setStatus(DoseOccurrenceEntity.DoseStatus.MISSED);
        dose.setResponseSource(DoseOccurrenceEntity.ResponseSource.SYSTEM);
        dose.setRespondedAtUtc(Instant.now());
        doseRepository.save(dose);

        recordEvent(dose, prev, DoseOccurrenceEntity.DoseStatus.MISSED,
            DoseOccurrenceEntity.ResponseSource.SYSTEM, null, "Automatically marked missed by system");
        log.debug("Dose {} marked MISSED", dose.getId());
    }

    // ── Helpers ───────────────────────────────────────────────────────────────

    private DoseOccurrenceEntity getOwnedDose(String userId, String doseId) {
        return doseRepository.findByIdAndUserId(doseId, userId)
            .orElseThrow(() -> new AppException(ErrorCode.DOSE_NOT_FOUND));
    }

    private void ensureActionable(DoseOccurrenceEntity dose) {
        if (dose.getStatus() == DoseOccurrenceEntity.DoseStatus.TAKEN
                || dose.getStatus() == DoseOccurrenceEntity.DoseStatus.SKIPPED
                || dose.getStatus() == DoseOccurrenceEntity.DoseStatus.MISSED) {
            throw new AppException(ErrorCode.DOSE_ALREADY_FINALIZED);
        }
    }

    private void checkIdempotency(String key) {
        if (key != null && eventRepository.existsByIdempotencyKey(key)) {
            throw new AppException(ErrorCode.DUPLICATE_IDEMPOTENCY_KEY);
        }
    }

    private void recordEvent(DoseOccurrenceEntity dose,
                             DoseOccurrenceEntity.DoseStatus prev,
                             DoseOccurrenceEntity.DoseStatus next,
                             DoseOccurrenceEntity.ResponseSource source,
                             String idempotencyKey,
                             String reason) {
        DoseStatusEventEntity event = DoseStatusEventEntity.builder()
            .doseOccurrenceId(dose.getId())
            .userId(dose.getUserId())
            .previousStatus(prev)
            .newStatus(next)
            .source(source)
            .idempotencyKey(idempotencyKey)
            .correctionReason(reason)
            .build();
        eventRepository.save(event);
    }

    private String getMedName(String medicationId) {
        return medicationRepository.findById(medicationId)
            .map(MedicationEntity::getName).orElse("Unknown");
    }

    private MedicationEntity getMed(String medicationId) {
        return medicationRepository.findById(medicationId).orElse(null);
    }

    public DoseOccurrenceResponse toResponse(DoseOccurrenceEntity d, String medName, MedicationEntity med) {
        return DoseOccurrenceResponse.builder()
            .id(d.getId())
            .scheduleId(d.getScheduleId())
            .medicationId(d.getMedicationId())
            .medicationName(medName)
            .dosageValue(med != null ? med.getDosageValue() : null)
            .dosageUnit(med != null ? med.getDosageUnit() : null)
            .userId(d.getUserId())
            .dueAtUtc(d.getDueAtUtc())
            .localDueDate(d.getLocalDueDate())
            .status(d.getStatus())
            .snoozedUntilUtc(d.getSnoozedUntilUtc())
            .respondedAtUtc(d.getRespondedAtUtc())
            .responseSource(d.getResponseSource())
            .createdAt(d.getCreatedAt())
            .updatedAt(d.getUpdatedAt())
            .build();
    }
}
