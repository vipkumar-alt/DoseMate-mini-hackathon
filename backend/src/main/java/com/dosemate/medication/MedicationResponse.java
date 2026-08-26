package com.dosemate.medication;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class MedicationResponse {
    private String id;
    private String userId;
    private String name;
    private String dosageValue;
    private String dosageUnit;
    private MedicationEntity.Form form;
    private String instructions;
    private String notes;
    private LocalDate startDate;
    private LocalDate endDate;
    private MedicationEntity.Status status;
    private BigDecimal unitsPerDose;
    private BigDecimal quantityRemaining;
    private BigDecimal refillThreshold;
    private boolean lowSupplyAlert;
    private Instant createdAt;
    private Instant updatedAt;
}
