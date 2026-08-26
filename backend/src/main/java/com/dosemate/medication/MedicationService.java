package com.dosemate.medication;

import com.dosemate.common.exception.AppException;
import com.dosemate.common.exception.ErrorCode;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

@Service
@RequiredArgsConstructor
@Slf4j
public class MedicationService {

    private final MedicationRepository medicationRepository;

    @Transactional(readOnly = true)
    public Page<MedicationResponse> listMedications(String userId, MedicationEntity.Status status, Pageable pageable) {
        Page<MedicationEntity> page = (status != null)
            ? medicationRepository.findByUserIdAndStatus(userId, status, pageable)
            : medicationRepository.findByUserId(userId, pageable);
        return page.map(this::toResponse);
    }

    @Transactional(readOnly = true)
    public MedicationResponse getMedication(String userId, String medicationId) {
        return toResponse(getOwnedMedication(userId, medicationId));
    }

    @Transactional
    public MedicationResponse createMedication(String userId, CreateMedicationRequest request) {
        validateDates(request.getStartDate(), request.getEndDate());

        MedicationEntity med = MedicationEntity.builder()
            .userId(userId)
            .name(request.getName())
            .dosageValue(request.getDosageValue())
            .dosageUnit(request.getDosageUnit())
            .form(request.getForm())
            .instructions(request.getInstructions())
            .notes(request.getNotes())
            .startDate(request.getStartDate())
            .endDate(request.getEndDate())
            .unitsPerDose(request.getUnitsPerDose())
            .quantityRemaining(request.getQuantityRemaining())
            .refillThreshold(request.getRefillThreshold())
            .build();

        medicationRepository.save(med);
        log.info("Medication created {} for user {}", med.getId(), userId);
        return toResponse(med);
    }

    @Transactional
    public MedicationResponse updateMedication(String userId, String medicationId, CreateMedicationRequest request) {
        MedicationEntity med = getOwnedMedication(userId, medicationId);
        validateDates(request.getStartDate(), request.getEndDate());

        med.setName(request.getName());
        med.setDosageValue(request.getDosageValue());
        med.setDosageUnit(request.getDosageUnit());
        med.setForm(request.getForm());
        med.setInstructions(request.getInstructions());
        med.setNotes(request.getNotes());
        med.setStartDate(request.getStartDate());
        med.setEndDate(request.getEndDate());
        med.setUnitsPerDose(request.getUnitsPerDose());
        if (request.getQuantityRemaining() != null) {
            med.setQuantityRemaining(request.getQuantityRemaining());
        }
        med.setRefillThreshold(request.getRefillThreshold());

        medicationRepository.save(med);
        return toResponse(med);
    }

    @Transactional
    public MedicationResponse pauseMedication(String userId, String medicationId) {
        MedicationEntity med = getOwnedMedication(userId, medicationId);
        if (med.getStatus() != MedicationEntity.Status.ACTIVE) {
            throw new AppException(ErrorCode.MEDICATION_NOT_ACTIVE);
        }
        med.setStatus(MedicationEntity.Status.PAUSED);
        medicationRepository.save(med);
        return toResponse(med);
    }

    @Transactional
    public MedicationResponse resumeMedication(String userId, String medicationId) {
        MedicationEntity med = getOwnedMedication(userId, medicationId);
        if (med.getStatus() != MedicationEntity.Status.PAUSED) {
            throw new AppException(ErrorCode.CONFLICT, "Medication is not paused");
        }
        med.setStatus(MedicationEntity.Status.ACTIVE);
        medicationRepository.save(med);
        return toResponse(med);
    }

    @Transactional
    public MedicationResponse archiveMedication(String userId, String medicationId) {
        MedicationEntity med = getOwnedMedication(userId, medicationId);
        med.setStatus(MedicationEntity.Status.ARCHIVED);
        medicationRepository.save(med);
        return toResponse(med);
    }

    @Transactional
    public void decrementQuantity(String medicationId, BigDecimal units) {
        medicationRepository.findById(medicationId).ifPresent(med -> {
            if (med.getQuantityRemaining() != null && units != null) {
                BigDecimal newQty = med.getQuantityRemaining().subtract(units);
                med.setQuantityRemaining(newQty.compareTo(BigDecimal.ZERO) < 0 ? BigDecimal.ZERO : newQty);
                medicationRepository.save(med);
            }
        });
    }

    @Transactional
    public void restoreQuantity(String medicationId, BigDecimal units) {
        medicationRepository.findById(medicationId).ifPresent(med -> {
            if (med.getQuantityRemaining() != null && units != null) {
                med.setQuantityRemaining(med.getQuantityRemaining().add(units));
                medicationRepository.save(med);
            }
        });
    }

    // ── helpers ──────────────────────────────────────────────────────────────

    public MedicationEntity getOwnedMedication(String userId, String medicationId) {
        return medicationRepository.findByIdAndUserId(medicationId, userId)
            .orElseThrow(() -> new AppException(ErrorCode.MEDICATION_NOT_FOUND));
    }

    private void validateDates(java.time.LocalDate start, java.time.LocalDate end) {
        if (start != null && end != null && start.isAfter(end)) {
            throw new AppException(ErrorCode.MEDICATION_DATES_INVALID);
        }
    }

    public MedicationResponse toResponse(MedicationEntity med) {
        boolean lowSupply = med.getQuantityRemaining() != null
            && med.getRefillThreshold() != null
            && med.getQuantityRemaining().compareTo(med.getRefillThreshold()) <= 0;

        return MedicationResponse.builder()
            .id(med.getId())
            .userId(med.getUserId())
            .name(med.getName())
            .dosageValue(med.getDosageValue())
            .dosageUnit(med.getDosageUnit())
            .form(med.getForm())
            .instructions(med.getInstructions())
            .notes(med.getNotes())
            .startDate(med.getStartDate())
            .endDate(med.getEndDate())
            .status(med.getStatus())
            .unitsPerDose(med.getUnitsPerDose())
            .quantityRemaining(med.getQuantityRemaining())
            .refillThreshold(med.getRefillThreshold())
            .lowSupplyAlert(lowSupply)
            .createdAt(med.getCreatedAt())
            .updatedAt(med.getUpdatedAt())
            .build();
    }
}
