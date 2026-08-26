package com.dosemate.prescription;

import lombok.Builder;
import lombok.Value;

import java.util.List;

/** Assistive extraction result. Nothing in this response has been persisted. */
@Value
@Builder
public class PrescriptionDraftResponse {
    List<MedicationDraft> medications;
    List<String> warnings;

    @Value
    @Builder
    public static class MedicationDraft {
        String name;
        String dosageValue;
        String dosageUnit;
        String form;
        String instructions;
        String frequency;
        List<String> suggestedTimes;
        String confidence;
    }
}
