package com.dosemate.refill;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class RefillUpdateRequest {

    @NotNull
    @DecimalMin("0.0")
    private BigDecimal quantity;

    private BigDecimal refillThreshold;
}
