package com.dosemate.medication;

import com.dosemate.auth.AuthenticatedUser;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/medications")
@RequiredArgsConstructor
public class MedicationController {

    private final MedicationService medicationService;

    @GetMapping
    public ResponseEntity<Page<MedicationResponse>> list(
            @AuthenticationPrincipal AuthenticatedUser principal,
            @RequestParam(required = false) MedicationEntity.Status status,
            @PageableDefault(size = 20) Pageable pageable) {
        return ResponseEntity.ok(medicationService.listMedications(principal.getUserId(), status, pageable));
    }

    @GetMapping("/{id}")
    public ResponseEntity<MedicationResponse> get(
            @AuthenticationPrincipal AuthenticatedUser principal,
            @PathVariable String id) {
        return ResponseEntity.ok(medicationService.getMedication(principal.getUserId(), id));
    }

    @PostMapping
    public ResponseEntity<MedicationResponse> create(
            @AuthenticationPrincipal AuthenticatedUser principal,
            @Valid @RequestBody CreateMedicationRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
            .body(medicationService.createMedication(principal.getUserId(), request));
    }

    @PatchMapping("/{id}")
    public ResponseEntity<MedicationResponse> update(
            @AuthenticationPrincipal AuthenticatedUser principal,
            @PathVariable String id,
            @Valid @RequestBody CreateMedicationRequest request) {
        return ResponseEntity.ok(medicationService.updateMedication(principal.getUserId(), id, request));
    }

    @PostMapping("/{id}/pause")
    public ResponseEntity<MedicationResponse> pause(
            @AuthenticationPrincipal AuthenticatedUser principal,
            @PathVariable String id) {
        return ResponseEntity.ok(medicationService.pauseMedication(principal.getUserId(), id));
    }

    @PostMapping("/{id}/resume")
    public ResponseEntity<MedicationResponse> resume(
            @AuthenticationPrincipal AuthenticatedUser principal,
            @PathVariable String id) {
        return ResponseEntity.ok(medicationService.resumeMedication(principal.getUserId(), id));
    }

    @PostMapping("/{id}/archive")
    public ResponseEntity<MedicationResponse> archive(
            @AuthenticationPrincipal AuthenticatedUser principal,
            @PathVariable String id) {
        return ResponseEntity.ok(medicationService.archiveMedication(principal.getUserId(), id));
    }
}
