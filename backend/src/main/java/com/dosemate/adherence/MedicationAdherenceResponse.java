package com.dosemate.adherence;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MedicationAdherenceResponse {
    private String medicationId;
    private String medicationName;
    private int totalTaken;
    private int totalSkipped;
    private int totalMissed;
    private int eligibleDoses;
    private double adherenceRate;
}
