package com.dosemate.dose;

import com.dosemate.auth.AuthenticatedUser;
import com.dosemate.user.UserService;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/doses")
@RequiredArgsConstructor
public class DoseController {

    private final DoseService doseService;
    private final UserService userService;

    @GetMapping("/today")
    public ResponseEntity<List<DoseOccurrenceResponse>> today(
            @AuthenticationPrincipal AuthenticatedUser principal) {
        var user = userService.getActiveUser(principal.getUserId());
        return ResponseEntity.ok(doseService.getTodayDoses(principal.getUserId(), user.getTimezone()));
    }

    @GetMapping
    public ResponseEntity<Page<DoseOccurrenceResponse>> list(
            @AuthenticationPrincipal AuthenticatedUser principal,
            @RequestParam(required = false) Instant from,
            @RequestParam(required = false) Instant to,
            @RequestParam(required = false) String medicationId,
            @PageableDefault(size = 50) Pageable pageable) {
        Instant f = from != null ? from : Instant.now().minusSeconds(86400L * 30);
        Instant t = to != null ? to : Instant.now();
        return ResponseEntity.ok(doseService.getDoses(principal.getUserId(), f, t, medicationId, pageable));
    }

    @PostMapping("/{id}/taken")
    public ResponseEntity<DoseOccurrenceResponse> taken(
            @AuthenticationPrincipal AuthenticatedUser principal,
            @PathVariable String id,
            @RequestHeader(value = "Idempotency-Key", required = false) String idempotencyKey) {
        return ResponseEntity.ok(doseService.markTaken(principal.getUserId(), id, idempotencyKey));
    }

    @PostMapping("/{id}/skip")
    public ResponseEntity<DoseOccurrenceResponse> skip(
            @AuthenticationPrincipal AuthenticatedUser principal,
            @PathVariable String id,
            @RequestHeader(value = "Idempotency-Key", required = false) String idempotencyKey) {
        return ResponseEntity.ok(doseService.markSkipped(principal.getUserId(), id, idempotencyKey));
    }

    @PostMapping("/{id}/snooze")
    public ResponseEntity<DoseOccurrenceResponse> snooze(
            @AuthenticationPrincipal AuthenticatedUser principal,
            @PathVariable String id,
            @RequestBody Map<String, String> body,
            @RequestHeader(value = "Idempotency-Key", required = false) String idempotencyKey) {
        Instant snoozeUntil = Instant.parse(body.get("snoozeUntilUtc"));
        return ResponseEntity.ok(doseService.snooze(principal.getUserId(), id, snoozeUntil, idempotencyKey));
    }

    @PostMapping("/{id}/correct")
    public ResponseEntity<DoseOccurrenceResponse> correct(
            @AuthenticationPrincipal AuthenticatedUser principal,
            @PathVariable String id,
            @RequestBody CorrectRequest request,
            @RequestHeader(value = "Idempotency-Key", required = false) String idempotencyKey) {
        return ResponseEntity.ok(doseService.correct(
            principal.getUserId(), id, request.getNewStatus(), request.getReason(), idempotencyKey));
    }

    @Data
    static class CorrectRequest {
        private DoseOccurrenceEntity.DoseStatus newStatus;
        private String reason;
    }
}
