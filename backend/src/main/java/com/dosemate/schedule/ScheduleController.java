package com.dosemate.schedule;

import com.dosemate.auth.AuthenticatedUser;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequiredArgsConstructor
public class ScheduleController {

    private final ScheduleService scheduleService;

    @GetMapping("/api/v1/medications/{medicationId}/schedules")
    public ResponseEntity<List<ScheduleResponse>> list(
            @AuthenticationPrincipal AuthenticatedUser principal,
            @PathVariable String medicationId) {
        return ResponseEntity.ok(scheduleService.getSchedulesForMedication(principal.getUserId(), medicationId));
    }

    @PostMapping("/api/v1/medications/{medicationId}/schedules")
    public ResponseEntity<ScheduleResponse> create(
            @AuthenticationPrincipal AuthenticatedUser principal,
            @PathVariable String medicationId,
            @Valid @RequestBody CreateScheduleRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
            .body(scheduleService.createSchedule(principal.getUserId(), medicationId, request));
    }

    @PostMapping("/api/v1/medications/{medicationId}/schedules/preview")
    public ResponseEntity<Map<String, List<String>>> preview(
            @AuthenticationPrincipal AuthenticatedUser principal,
            @Valid @RequestBody CreateScheduleRequest request) {
        List<String> occurrences = scheduleService.previewSchedule(request, 7);
        return ResponseEntity.ok(Map.of("occurrences", occurrences));
    }

    @PatchMapping("/api/v1/schedules/{scheduleId}")
    public ResponseEntity<ScheduleResponse> update(
            @AuthenticationPrincipal AuthenticatedUser principal,
            @PathVariable String scheduleId,
            @Valid @RequestBody CreateScheduleRequest request) {
        return ResponseEntity.ok(scheduleService.updateSchedule(principal.getUserId(), scheduleId, request));
    }

    @DeleteMapping("/api/v1/schedules/{scheduleId}")
    public ResponseEntity<Void> deactivate(
            @AuthenticationPrincipal AuthenticatedUser principal,
            @PathVariable String scheduleId) {
        scheduleService.deactivateSchedule(principal.getUserId(), scheduleId);
        return ResponseEntity.noContent().build();
    }
}
