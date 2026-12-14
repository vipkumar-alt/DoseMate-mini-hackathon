package com.dosemate.refill;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.Instant;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RefillStatusResponse {
    private String medicationId;
    private String medicationName;
    private BigDecimal unitsPerDose;
    private BigDecimal quantityRemaining;
    private BigDecimal refillThreshold;
    private boolean isLowSupply;
    private Integer estimatedDosesRemaining;
    private Instant lastRefillUpdated;
}
