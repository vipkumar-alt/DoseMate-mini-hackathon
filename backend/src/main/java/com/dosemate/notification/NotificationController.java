package com.dosemate.notification;

import com.dosemate.auth.AuthenticatedUser;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequiredArgsConstructor
public class NotificationController {

    private final NotificationService notificationService;

    @PostMapping("/api/v1/devices")
    public ResponseEntity<Map<String, String>> registerDevice(
            @AuthenticationPrincipal AuthenticatedUser principal,
            @Valid @RequestBody DeviceRegistrationRequest request) {
        notificationService.registerDevice(principal.getUserId(), request);
        return ResponseEntity.ok(Map.of("message", "Device registered successfully"));
    }

    @DeleteMapping("/api/v1/devices/{id}")
    public ResponseEntity<Void> unregisterDevice(
            @AuthenticationPrincipal AuthenticatedUser principal,
            @PathVariable String id) {
        notificationService.unregisterDevice(principal.getUserId(), id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/api/v1/notifications/test")
    public ResponseEntity<Map<String, String>> sendTestNotification(
            @AuthenticationPrincipal AuthenticatedUser principal) {
        notificationService.sendTestNotification(principal.getUserId());
        return ResponseEntity.ok(Map.of("message", "Test notification sent"));
    }

    @GetMapping("/api/v1/notifications/preferences")
    public ResponseEntity<NotificationPreferencesDto> getPreferences(
            @AuthenticationPrincipal AuthenticatedUser principal) {
        return ResponseEntity.ok(notificationService.getPreferences(principal.getUserId()));
    }

    @PatchMapping("/api/v1/notifications/preferences")
    public ResponseEntity<NotificationPreferencesDto> updatePreferences(
            @AuthenticationPrincipal AuthenticatedUser principal,
            @RequestBody NotificationPreferencesDto dto) {
        return ResponseEntity.ok(notificationService.updatePreferences(principal.getUserId(), dto));
    }
}
