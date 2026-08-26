package com.dosemate.prescription;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

/** Text obtained from a prescription or medication list. This endpoint creates a draft only. */
@Getter
@Setter
public class PrescriptionParseRequest {
    @NotBlank(message = "Prescription text is required")
    @Size(max = 10000, message = "Prescription text must be 10,000 characters or fewer")
    private String text;
}
