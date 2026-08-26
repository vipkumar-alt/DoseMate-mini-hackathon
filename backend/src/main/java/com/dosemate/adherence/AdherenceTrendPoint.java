package com.dosemate.adherence;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AdherenceTrendPoint {
    private LocalDate date;
    private int taken;
    private int skipped;
    private int missed;
    private int totalEligible;
    private double adherenceRate;
}
