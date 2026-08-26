package com.dosemate.prescription;

import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * A deliberately conservative draft extractor for copied prescription text.
 * It never saves medication records: the patient must review the editable form.
 */
@Service
public class PrescriptionService {
    private static final Pattern MEDICATION = Pattern.compile(
        "(?i)^\\s*(?:\\d+[.)-]\\s*)?([a-z][a-z0-9 -]{1,70}?)\\s+"
            + "(\\d+(?:\\.\\d+)?)\\s*(mg|mcg|g|ml|tablet(?:s)?|tab(?:s)?|capsule(?:s)?|puff(?:s)?|drop(?:s)?|unit(?:s)?|iu)\\b(.*)$");

    public PrescriptionDraftResponse createDraft(String text) {
        List<PrescriptionDraftResponse.MedicationDraft> medications = new ArrayList<>();
        List<String> warnings = new ArrayList<>();

        for (String line : text.split("[\\r\\n]+")) {
            Matcher match = MEDICATION.matcher(line.trim());
            if (!match.matches()) continue;

            String rawUnit = match.group(3);
            String tail = match.group(4).trim();
            String frequency = frequency(tail.toLowerCase(Locale.ROOT));
            String normalizedUnit = normalizeUnit(rawUnit);
            String inferredForm = inferForm(normalizedUnit, tail.toLowerCase(Locale.ROOT));
            String instructions = extractInstructions(tail);

            medications.add(PrescriptionDraftResponse.MedicationDraft.builder()
                .name(match.group(1).trim())
                .dosageValue(match.group(2))
                .dosageUnit(normalizedUnit)
                .form(inferredForm)
                .instructions(instructions)
                .frequency(frequency)
                .suggestedTimes(suggestedTimes(frequency))
                .confidence(frequency.equals("REVIEW_REQUIRED") ? "LOW" : "MEDIUM")
                .build());
        }

        if (medications.isEmpty()) {
            warnings.add("No medication line could be read. Enter the medication manually or paste one medicine per line, for example: Paracetamol 500 mg twice daily.");
        }
        if (medications.stream().anyMatch(m -> "REVIEW_REQUIRED".equals(m.getFrequency()))) {
            warnings.add("One or more frequencies were unclear. Confirm the frequency and reminder times with the prescription before saving.");
        }
        warnings.add("This is an assistive draft only. Review all names, doses, frequency, and times before saving.");
        return PrescriptionDraftResponse.builder().medications(medications).warnings(warnings).build();
    }

    private String inferForm(String unit, String tail) {
        if (unit.contains("tab")) return "TABLET";
        if (unit.contains("cap")) return "CAPSULE";
        if (unit.contains("puff") || tail.contains("inhaler")) return "INHALER";
        if (unit.contains("drop") || tail.contains("drop")) return "DROPS";
        if (unit.equals("ml") || tail.contains("syrup") || tail.contains("liquid")) return "LIQUID";
        if (tail.contains("injection") || tail.contains("inject")) return "INJECTION";
        if (tail.contains("cream") || tail.contains("ointment") || tail.contains("topical")) return "TOPICAL";
        if (tail.contains("tablet")) return "TABLET";
        if (tail.contains("capsule")) return "CAPSULE";
        return "TABLET";
    }

    private String extractInstructions(String tail) {
        if (tail.isBlank()) return "";
        // Clean up common frequency words if desired or preserve original instruction phrase
        return tail.trim();
    }

    private String frequency(String tail) {
        if (tail.contains("twice") || tail.contains("2x") || tail.contains("2 x")) return "TWICE_DAILY";
        if (tail.contains("three") || tail.contains("3x") || tail.contains("3 x")) return "THREE_TIMES_DAILY";
        if (tail.contains("weekly") || tail.contains("once a week")) return "WEEKLY";
        if (tail.contains("daily") || tail.contains("once")) return "DAILY";
        return "REVIEW_REQUIRED";
    }

    private List<String> suggestedTimes(String frequency) {
        return switch (frequency) {
            case "TWICE_DAILY" -> List.of("08:00", "20:00");
            case "THREE_TIMES_DAILY" -> List.of("08:00", "14:00", "20:00");
            default -> List.of("08:00");
        };
    }

    private String normalizeUnit(String unit) {
        return switch (unit.toLowerCase(Locale.ROOT)) {
            case "tabs", "tab", "tablets" -> "tablet";
            case "capsules" -> "capsule";
            default -> unit.toLowerCase(Locale.ROOT);
        };
    }
}
