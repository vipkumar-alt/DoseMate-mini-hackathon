package com.dosemate.prescription;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** Prescription extraction/validation agent entry point. Drafts require explicit user confirmation. */
@RestController
@RequestMapping("/api/v1/prescriptions")
@RequiredArgsConstructor
public class PrescriptionController {
    private final PrescriptionService prescriptionService;

    @PostMapping("/draft")
    public ResponseEntity<PrescriptionDraftResponse> draft(@Valid @RequestBody PrescriptionParseRequest request) {
        return ResponseEntity.ok(prescriptionService.createDraft(request.getText()));
    }
}
