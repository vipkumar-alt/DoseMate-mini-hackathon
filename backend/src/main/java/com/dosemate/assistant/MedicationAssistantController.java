package com.dosemate.assistant;

import com.dosemate.auth.AuthenticatedUser;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/** Safe, account-aware medication tracking assistant. It never gives clinical advice. */
@RestController
@RequestMapping("/api/v1/assistant")
@RequiredArgsConstructor
public class MedicationAssistantController {
    private final MedicationAssistantService service;

    @PostMapping("/chat")
    public ResponseEntity<AssistantResponse> chat(@AuthenticationPrincipal AuthenticatedUser principal,
                                                   @Valid @RequestBody AssistantRequest request) {
        return ResponseEntity.ok(service.reply(principal.getUserId(), request.getMessage()));
    }

    @Data
    public static class AssistantRequest { @NotBlank private String message; }

    public record AssistantResponse(String reply, List<String> suggestedPrompts, String safetyNote) {}
}
