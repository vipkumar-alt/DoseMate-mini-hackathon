package com.dosemate.refill;

import com.dosemate.auth.AuthenticatedUser;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/refills")
@RequiredArgsConstructor
public class RefillController {

    private final RefillService refillService;

    @GetMapping
    public ResponseEntity<List<RefillStatusResponse>> list(
            @AuthenticationPrincipal AuthenticatedUser principal) {
        return ResponseEntity.ok(refillService.listRefillStatuses(principal.getUserId()));
    }

    @GetMapping("/low-supply")
    public ResponseEntity<List<RefillStatusResponse>> lowSupply(
            @AuthenticationPrincipal AuthenticatedUser principal) {
        return ResponseEntity.ok(refillService.listLowSupply(principal.getUserId()));
    }

    @PatchMapping("/{medicationId}")
    public ResponseEntity<RefillStatusResponse> update(
            @AuthenticationPrincipal AuthenticatedUser principal,
            @PathVariable String medicationId,
            @Valid @RequestBody RefillUpdateRequest request) {
        return ResponseEntity.ok(refillService.updateRefill(principal.getUserId(), medicationId, request));
    }
}
