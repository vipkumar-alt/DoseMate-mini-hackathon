package com.dosemate.assistant;

import com.dosemate.adherence.AdherenceService;
import com.dosemate.medication.MedicationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Locale;

@Service
@RequiredArgsConstructor
public class MedicationAssistantService {
    private final MedicationRepository medicationRepository;
    private final AdherenceService adherenceService;
    private static final List<String> PROMPTS = List.of("What medicines am I tracking?", "Show my 7-day adherence", "What should I do after a missed dose?");
    private static final String SAFETY = "DoseMate tracks your plan; for dose changes, side effects, or medical questions, contact your doctor or pharmacist.";

    public MedicationAssistantController.AssistantResponse reply(String userId, String message) {
        String q = message.toLowerCase(Locale.ROOT);
        String reply;
        if (q.contains("medicine") || q.contains("medication") || q.contains("tracking")) {
            var names = medicationRepository.findActiveByUserId(userId).stream().map(m -> m.getName() + " " + m.getDosageValue() + " " + m.getDosageUnit()).toList();
            reply = names.isEmpty() ? "You are not tracking any active medications yet. Add one from the Medications page." : "You are currently tracking: " + String.join(", ", names) + ".";
        } else if (q.contains("adherence") || q.contains("progress") || q.contains("report")) {
            var summary = adherenceService.getSummary(userId, Instant.now().minus(7, ChronoUnit.DAYS), Instant.now());
            reply = "Your 7-day adherence is " + summary.getAdherenceRate() + "% (" + summary.getTotalTaken() + " taken, " + summary.getTotalMissed() + " missed).";
        } else if (q.contains("miss") || q.contains("skip")) {
            reply = "Use the dose card to record what happened. If you missed a dose, do not double a future dose unless your prescriber or pharmacist specifically tells you to.";
        } else if (q.contains("reminder") || q.contains("time")) {
            reply = "Your reminder times are managed per medication. Open Medications, choose a medication, and review its schedule.";
        } else {
            reply = "I can help you review tracked medications, adherence, reminders, and how to record a taken, skipped, or missed dose.";
        }
        return new MedicationAssistantController.AssistantResponse(reply, PROMPTS, SAFETY);
    }
}
