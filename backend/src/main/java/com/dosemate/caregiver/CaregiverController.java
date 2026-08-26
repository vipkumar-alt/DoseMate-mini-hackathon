package com.dosemate.caregiver;

import com.dosemate.auth.AuthenticatedUser;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
public class CaregiverController {

    private final CaregiverService caregiverService;

    @GetMapping("/api/v1/caregivers")
    public ResponseEntity<List<CaregiverRelationshipResponse>> list(
            @AuthenticationPrincipal AuthenticatedUser principal) {
        return ResponseEntity.ok(caregiverService.listCaregivers(principal.getUserId()));
    }

    @PostMapping("/api/v1/caregivers/invitations")
    public ResponseEntity<CaregiverRelationshipResponse> invite(
            @AuthenticationPrincipal AuthenticatedUser principal,
            @Valid @RequestBody InviteCaregiverRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(caregiverService.inviteCaregiver(principal.getUserId(), request));
    }

    @PostMapping("/api/v1/caregivers/invitations/{token}/accept")
    public ResponseEntity<CaregiverRelationshipResponse> accept(
            @AuthenticationPrincipal AuthenticatedUser principal,
            @PathVariable String token) {
        return ResponseEntity.ok(caregiverService.acceptInvitation(principal.getUserId(), token));
    }

    @PatchMapping("/api/v1/caregivers/{relationshipId}")
    public ResponseEntity<CaregiverRelationshipResponse> update(
            @AuthenticationPrincipal AuthenticatedUser principal,
            @PathVariable String relationshipId,
            @RequestBody InviteCaregiverRequest request) {
        return ResponseEntity.ok(caregiverService.updateCaregiver(principal.getUserId(), relationshipId, request));
    }

    @DeleteMapping("/api/v1/caregivers/{relationshipId}")
    public ResponseEntity<Void> revoke(
            @AuthenticationPrincipal AuthenticatedUser principal,
            @PathVariable String relationshipId) {
        caregiverService.revokeCaregiver(principal.getUserId(), relationshipId);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/api/v1/caregiver/shared-users")
    public ResponseEntity<List<SharedUserSummaryResponse>> getSharedUsers(
            @AuthenticationPrincipal AuthenticatedUser principal) {
        return ResponseEntity.ok(caregiverService.getSharedUsers(principal.getUserId()));
    }

    @GetMapping("/api/v1/caregiver/shared-users/{userId}/summary")
    public ResponseEntity<SharedUserSummaryResponse> getSharedUserSummary(
            @AuthenticationPrincipal AuthenticatedUser principal,
            @PathVariable String userId) {
        return ResponseEntity.ok(caregiverService.getSharedUserSummary(principal.getUserId(), userId));
    }
}
