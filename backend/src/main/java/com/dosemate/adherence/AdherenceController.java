package com.dosemate.adherence;

import com.dosemate.auth.AuthenticatedUser;
import com.dosemate.user.UserEntity;
import com.dosemate.user.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;

@RestController
@RequestMapping("/api/v1/adherence")
@RequiredArgsConstructor
public class AdherenceController {

    private final AdherenceService adherenceService;
    private final UserService userService;

    @GetMapping("/summary")
    public ResponseEntity<AdherenceSummaryResponse> getSummary(
            @AuthenticationPrincipal AuthenticatedUser principal,
            @RequestParam(required = false) Instant from,
            @RequestParam(required = false) Instant to) {
        Instant f = from != null ? from : Instant.now().minus(30, ChronoUnit.DAYS);
        Instant t = to != null ? to : Instant.now();
        return ResponseEntity.ok(adherenceService.getSummary(principal.getUserId(), f, t));
    }

    @GetMapping("/by-medication")
    public ResponseEntity<List<MedicationAdherenceResponse>> getByMedication(
            @AuthenticationPrincipal AuthenticatedUser principal,
            @RequestParam(required = false) Instant from,
            @RequestParam(required = false) Instant to) {
        Instant f = from != null ? from : Instant.now().minus(30, ChronoUnit.DAYS);
        Instant t = to != null ? to : Instant.now();
        return ResponseEntity.ok(adherenceService.getByMedication(principal.getUserId(), f, t));
    }

    @GetMapping("/trend")
    public ResponseEntity<List<AdherenceTrendPoint>> getTrend(
            @AuthenticationPrincipal AuthenticatedUser principal,
            @RequestParam(defaultValue = "7d") String period) {
        UserEntity user = userService.getActiveUser(principal.getUserId());
        return ResponseEntity.ok(adherenceService.getTrend(principal.getUserId(), period, user.getTimezone()));
    }
}
