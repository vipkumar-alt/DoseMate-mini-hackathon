package com.dosemate.caregiver;

import com.dosemate.dose.DoseOccurrenceResponse;
import com.dosemate.medication.MedicationResponse;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.Map;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SharedUserSummaryResponse {
    private String userId;
    private String displayName;
    private String email;
    private double adherenceRate7d;
    private double adherenceRate30d;
    private int todayDosesCount;
    private int todayTakenCount;
    private int todayMissedCount;
    private List<DoseOccurrenceResponse> todayDoses;
    private List<MedicationResponse> medications;
    private Map<String, Boolean> permissions;
}
