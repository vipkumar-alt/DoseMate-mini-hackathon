package com.dosemate.medication;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
public class CreateMedicationRequest {

    @NotBlank @Size(max = 255)
    private String name;

    @NotBlank @Size(max = 50)
    private String dosageValue;

    @NotBlank @Size(max = 50)
    private String dosageUnit;

    @NotNull
    private MedicationEntity.Form form;

    @Size(max = 2000)
    private String instructions;

    @Size(max = 2000)
    private String notes;

    @NotNull
    private LocalDate startDate;

    private LocalDate endDate;

    private BigDecimal unitsPerDose;
    private BigDecimal quantityRemaining;
    private BigDecimal refillThreshold;
}
