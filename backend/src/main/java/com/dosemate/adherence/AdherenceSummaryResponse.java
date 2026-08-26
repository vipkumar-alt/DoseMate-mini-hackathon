package com.dosemate.adherence;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AdherenceSummaryResponse {
    private Instant from;
    private Instant to;
    private int totalScheduled;
    private int totalTaken;
    private int totalSkipped;
    private int totalMissed;
    private int eligibleDoses;
    private double adherenceRate; // percentage (0.0 to 100.0)
    private List<MedicationAdherenceResponse> byMedication;
}
