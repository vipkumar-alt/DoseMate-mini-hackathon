package com.dosemate.refill;

import com.dosemate.common.exception.AppException;
import com.dosemate.common.exception.ErrorCode;
import com.dosemate.medication.MedicationEntity;
import com.dosemate.medication.MedicationRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class RefillService {

    private final MedicationRepository medicationRepository;

    @Transactional(readOnly = true)
    public List<RefillStatusResponse> listRefillStatuses(String userId) {
        List<MedicationEntity> activeMeds = medicationRepository.findActiveByUserId(userId);
        return activeMeds.stream().map(this::toStatusResponse).toList();
    }

    @Transactional(readOnly = true)
    public List<RefillStatusResponse> listLowSupply(String userId) {
        return listRefillStatuses(userId).stream()
                .filter(RefillStatusResponse::isLowSupply)
                .toList();
    }

    @Transactional
    public RefillStatusResponse updateRefill(String userId, String medicationId, RefillUpdateRequest request) {
        MedicationEntity med = medicationRepository.findByIdAndUserId(medicationId, userId)
                .orElseThrow(() -> new AppException(ErrorCode.MEDICATION_NOT_FOUND));

        if (request.getQuantity().compareTo(BigDecimal.ZERO) < 0) {
            throw new AppException(ErrorCode.REFILL_QUANTITY_INVALID);
        }

        med.setQuantityRemaining(request.getQuantity());
        if (request.getRefillThreshold() != null) {
            med.setRefillThreshold(request.getRefillThreshold());
        }

        medicationRepository.save(med);
        log.info("Refill updated for med {} by user {}", medicationId, userId);
        return toStatusResponse(med);
    }

    private RefillStatusResponse toStatusResponse(MedicationEntity med) {
        boolean low = false;
        Integer estDoses = null;

        if (med.getQuantityRemaining() != null) {
            if (med.getRefillThreshold() != null) {
                low = med.getQuantityRemaining().compareTo(med.getRefillThreshold()) <= 0;
            }
            if (med.getUnitsPerDose() != null && med.getUnitsPerDose().compareTo(BigDecimal.ZERO) > 0) {
                estDoses = med.getQuantityRemaining().divide(med.getUnitsPerDose(), 0, RoundingMode.FLOOR).intValue();
            }
        }

        return RefillStatusResponse.builder()
                .medicationId(med.getId())
                .medicationName(med.getName())
                .unitsPerDose(med.getUnitsPerDose())
                .quantityRemaining(med.getQuantityRemaining())
                .refillThreshold(med.getRefillThreshold())
                .isLowSupply(low)
                .estimatedDosesRemaining(estDoses)
                .lastRefillUpdated(med.getUpdatedAt())
                .build();
    }
}
