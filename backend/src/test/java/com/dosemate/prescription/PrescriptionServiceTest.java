package com.dosemate.prescription;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class PrescriptionServiceTest {

    private PrescriptionService prescriptionService;

    @BeforeEach
    void setUp() {
        prescriptionService = new PrescriptionService();
    }

    @Test
    void testExtractDraftFromStandardText() {
        String text = "1. Amoxicillin 500 mg twice daily with food\n2. Omeprazole 20 mg once daily before breakfast";
        PrescriptionDraftResponse response = prescriptionService.createDraft(text);

        assertNotNull(response);
        assertEquals(2, response.getMedications().size());

        PrescriptionDraftResponse.MedicationDraft med1 = response.getMedications().get(0);
        assertEquals("Amoxicillin", med1.getName());
        assertEquals("500", med1.getDosageValue());
        assertEquals("mg", med1.getDosageUnit());
        assertEquals("TWICE_DAILY", med1.getFrequency());
        assertEquals(2, med1.getSuggestedTimes().size());
        assertEquals("TABLET", med1.getForm());
        assertTrue(med1.getInstructions().contains("food"));

        PrescriptionDraftResponse.MedicationDraft med2 = response.getMedications().get(1);
        assertEquals("Omeprazole", med2.getName());
        assertEquals("20", med2.getDosageValue());
        assertEquals("mg", med2.getDosageUnit());
        assertEquals("DAILY", med2.getFrequency());
        assertEquals(1, med2.getSuggestedTimes().size());
    }

    @Test
    void testEmptyTextGivesWarning() {
        PrescriptionDraftResponse response = prescriptionService.createDraft("Unrelated header text with no dosage");
        assertNotNull(response);
        assertTrue(response.getMedications().isEmpty());
        assertFalse(response.getWarnings().isEmpty());
    }
}
