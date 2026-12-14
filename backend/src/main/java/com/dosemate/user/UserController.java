package com.dosemate.user;

import com.dosemate.auth.AuthenticatedUser;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    @GetMapping("/me")
    public ResponseEntity<UserProfileResponse> getProfile(
            @AuthenticationPrincipal AuthenticatedUser principal) {
        return ResponseEntity.ok(userService.getProfile(principal.getUserId()));
    }

    @PatchMapping("/me")
    public ResponseEntity<UserProfileResponse> updateProfile(
            @AuthenticationPrincipal AuthenticatedUser principal,
            @Valid @RequestBody UpdateProfileRequest request) {
        return ResponseEntity.ok(userService.updateProfile(principal.getUserId(), request));
    }

    @GetMapping("/me/export")
    public ResponseEntity<Map<String, Object>> exportData(
            @AuthenticationPrincipal AuthenticatedUser principal) {
        // Returns profile only in MVP; a future job could export all data
        UserProfileResponse profile = userService.getProfile(principal.getUserId());
        return ResponseEntity.ok(Map.of(
            "profile", profile,
            "note", "Full data export scheduled for future milestone"
        ));
    }

    @DeleteMapping("/me")
    public ResponseEntity<Void> deleteAccount(
            @AuthenticationPrincipal AuthenticatedUser principal) {
        userService.deleteAccount(principal.getUserId());
        return ResponseEntity.noContent().build();
    }
}
