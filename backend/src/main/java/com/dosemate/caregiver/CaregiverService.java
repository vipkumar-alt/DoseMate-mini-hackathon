package com.dosemate.caregiver;

import com.dosemate.adherence.AdherenceService;
import com.dosemate.common.exception.AppException;
import com.dosemate.common.exception.ErrorCode;
import com.dosemate.dose.DoseService;
import com.dosemate.medication.MedicationService;
import com.dosemate.user.UserEntity;
import com.dosemate.user.UserRepository;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Pageable;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.*;

@Service
@RequiredArgsConstructor
@Slf4j
public class CaregiverService {

    private final CaregiverRepository caregiverRepository;
    private final UserRepository userRepository;
    private final DoseService doseService;
    private final MedicationService medicationService;
    private final AdherenceService adherenceService;
    private final ObjectMapper objectMapper;
    private final JavaMailSender mailSender;

    @Value("${app.frontend-url:http://localhost:5173}")
    private String frontendUrl;

    @Value("${app.mail.from-address:noreply@dosemate.app}")
    private String fromAddress;

    @Transactional(readOnly = true)
    public List<CaregiverRelationshipResponse> listCaregivers(String ownerUserId) {
        List<CaregiverRelationshipEntity> list = caregiverRepository.findByOwnerUserId(ownerUserId);
        return list.stream().map(this::toResponse).toList();
    }

    @Transactional
    public CaregiverRelationshipResponse inviteCaregiver(String ownerUserId, InviteCaregiverRequest request) {
        UserEntity owner = userRepository.findActiveById(ownerUserId)
                .orElseThrow(() -> new AppException(ErrorCode.USER_NOT_FOUND));

        String inviteEmail = request.getEmail().toLowerCase().trim();
        if (owner.getEmail().equalsIgnoreCase(inviteEmail)) {
            throw new AppException(ErrorCode.VALIDATION_FAILED, "You cannot invite yourself as a caregiver");
        }

        boolean alreadyInvited = caregiverRepository.existsByOwnerUserIdAndInvitationEmailAndStatusIn(
                ownerUserId, inviteEmail, List.of(CaregiverRelationshipEntity.Status.PENDING, CaregiverRelationshipEntity.Status.ACTIVE));
        if (alreadyInvited) {
            throw new AppException(ErrorCode.CAREGIVER_ALREADY_ACTIVE);
        }

        String rawToken = generateSecureToken();
        String tokenHash = sha256(rawToken);

        Map<String, Boolean> perms = request.getPermissions() != null ? request.getPermissions() : Map.of(
                "view_medications", true,
                "view_today_doses", true,
                "view_adherence", true
        );

        Map<String, Object> policy = request.getAlertPolicy() != null ? request.getAlertPolicy() : Map.of(
                "notify_on_consecutive_missed", 2
        );

        CaregiverRelationshipEntity entity = CaregiverRelationshipEntity.builder()
                .ownerUserId(ownerUserId)
                .invitationEmail(inviteEmail)
                .invitationTokenHash(tokenHash)
                .invitationExpiresAt(Instant.now().plus(7, ChronoUnit.DAYS))
                .status(CaregiverRelationshipEntity.Status.PENDING)
                .permissionsJson(toJson(perms))
                .alertPolicyJson(toJson(policy))
                .build();

        caregiverRepository.save(entity);
        sendInvitationEmail(owner.getDisplayName() != null ? owner.getDisplayName() : owner.getEmail(), inviteEmail, rawToken);

        log.info("Caregiver invite created {} for owner {}", entity.getId(), ownerUserId);
        return toResponse(entity);
    }

    @Transactional
    public CaregiverRelationshipResponse acceptInvitation(String caregiverUserId, String rawToken) {
        UserEntity caregiverUser = userRepository.findActiveById(caregiverUserId)
                .orElseThrow(() -> new AppException(ErrorCode.USER_NOT_FOUND));

        String tokenHash = sha256(rawToken);
        CaregiverRelationshipEntity entity = caregiverRepository.findByInvitationTokenHash(tokenHash)
                .orElseThrow(() -> new AppException(ErrorCode.INVITATION_NOT_FOUND));

        if (entity.getStatus() != CaregiverRelationshipEntity.Status.PENDING) {
            throw new AppException(ErrorCode.INVITATION_NOT_FOUND, "Invitation already used or expired");
        }

        if (entity.getInvitationExpiresAt() != null && entity.getInvitationExpiresAt().isBefore(Instant.now())) {
            entity.setStatus(CaregiverRelationshipEntity.Status.EXPIRED);
            caregiverRepository.save(entity);
            throw new AppException(ErrorCode.INVITATION_NOT_FOUND, "Invitation has expired");
        }

        entity.setCaregiverUserId(caregiverUserId);
        entity.setStatus(CaregiverRelationshipEntity.Status.ACTIVE);
        entity.setConsentedAt(Instant.now());
        entity.setInvitationTokenHash(null); // single-use token consumption
        caregiverRepository.save(entity);

        log.info("Caregiver relationship {} accepted by caregiver {}", entity.getId(), caregiverUserId);
        return toResponse(entity);
    }

    @Transactional
    public CaregiverRelationshipResponse updateCaregiver(String ownerUserId, String relationshipId, InviteCaregiverRequest request) {
        CaregiverRelationshipEntity entity = caregiverRepository.findByIdAndOwnerUserId(relationshipId, ownerUserId)
                .orElseThrow(() -> new AppException(ErrorCode.CAREGIVER_RELATIONSHIP_NOT_FOUND));

        if (request.getPermissions() != null) {
            entity.setPermissionsJson(toJson(request.getPermissions()));
        }
        if (request.getAlertPolicy() != null) {
            entity.setAlertPolicyJson(toJson(request.getAlertPolicy()));
        }

        caregiverRepository.save(entity);
        return toResponse(entity);
    }

    @Transactional
    public void revokeCaregiver(String ownerUserId, String relationshipId) {
        CaregiverRelationshipEntity entity = caregiverRepository.findByIdAndOwnerUserId(relationshipId, ownerUserId)
                .orElseThrow(() -> new AppException(ErrorCode.CAREGIVER_RELATIONSHIP_NOT_FOUND));

        entity.setStatus(CaregiverRelationshipEntity.Status.REVOKED);
        entity.setRevokedAt(Instant.now());
        caregiverRepository.save(entity);
        log.info("Caregiver relationship {} revoked by owner {}", relationshipId, ownerUserId);
    }

    @Transactional(readOnly = true)
    public List<SharedUserSummaryResponse> getSharedUsers(String caregiverUserId) {
        List<CaregiverRelationshipEntity> active = caregiverRepository.findByCaregiverUserIdAndStatus(
                caregiverUserId, CaregiverRelationshipEntity.Status.ACTIVE);

        List<SharedUserSummaryResponse> summaries = new ArrayList<>();
        for (CaregiverRelationshipEntity rel : active) {
            userRepository.findActiveById(rel.getOwnerUserId()).ifPresent(owner -> {
                summaries.add(getSharedUserSummary(caregiverUserId, owner.getId()));
            });
        }
        return summaries;
    }

    @Transactional(readOnly = true)
    public SharedUserSummaryResponse getSharedUserSummary(String caregiverUserId, String ownerUserId) {
        List<CaregiverRelationshipEntity> rels = caregiverRepository.findByCaregiverUserIdAndStatus(
                caregiverUserId, CaregiverRelationshipEntity.Status.ACTIVE);

        CaregiverRelationshipEntity rel = rels.stream()
                .filter(r -> r.getOwnerUserId().equals(ownerUserId))
                .findFirst()
                .orElseThrow(() -> new AppException(ErrorCode.FORBIDDEN, "No active caregiver relationship for this user"));

        UserEntity owner = userRepository.findActiveById(ownerUserId)
                .orElseThrow(() -> new AppException(ErrorCode.USER_NOT_FOUND));

        Map<String, Boolean> perms = fromJson(rel.getPermissionsJson(), new TypeReference<Map<String, Boolean>>() {});
        if (perms == null) perms = Collections.emptyMap();

        List<com.dosemate.dose.DoseOccurrenceResponse> todayDoses = perms.getOrDefault("view_today_doses", true)
                ? doseService.getTodayDoses(ownerUserId, owner.getTimezone()) : Collections.emptyList();

        List<com.dosemate.medication.MedicationResponse> meds = perms.getOrDefault("view_medications", true)
                ? medicationService.listMedications(ownerUserId, null, Pageable.unpaged()).getContent() : Collections.emptyList();

        double adherence7d = 100.0;
        double adherence30d = 100.0;
        if (perms.getOrDefault("view_adherence", true)) {
            var sum7 = adherenceService.getSummary(ownerUserId, Instant.now().minus(7, ChronoUnit.DAYS), Instant.now());
            var sum30 = adherenceService.getSummary(ownerUserId, Instant.now().minus(30, ChronoUnit.DAYS), Instant.now());
            adherence7d = sum7.getAdherenceRate();
            adherence30d = sum30.getAdherenceRate();
        }

        int totalToday = todayDoses.size();
        int takenToday = (int) todayDoses.stream().filter(d -> d.getStatus() != null && "TAKEN".equalsIgnoreCase(d.getStatus().name())).count();
        int missedToday = (int) todayDoses.stream().filter(d -> d.getStatus() != null && "MISSED".equalsIgnoreCase(d.getStatus().name())).count();

        return SharedUserSummaryResponse.builder()
                .userId(owner.getId())
                .displayName(owner.getDisplayName())
                .email(owner.getEmail())
                .adherenceRate7d(adherence7d)
                .adherenceRate30d(adherence30d)
                .todayDosesCount(totalToday)
                .todayTakenCount(takenToday)
                .todayMissedCount(missedToday)
                .todayDoses(todayDoses)
                .medications(meds)
                .permissions(perms)
                .build();
    }

    // ── helpers ──────────────────────────────────────────────────────────────

    private CaregiverRelationshipResponse toResponse(CaregiverRelationshipEntity entity) {
        String displayName = null;
        if (entity.getCaregiverUserId() != null) {
            displayName = userRepository.findById(entity.getCaregiverUserId())
                    .map(UserEntity::getDisplayName).orElse(null);
        }

        return CaregiverRelationshipResponse.builder()
                .id(entity.getId())
                .ownerUserId(entity.getOwnerUserId())
                .caregiverUserId(entity.getCaregiverUserId())
                .caregiverEmail(entity.getInvitationEmail())
                .caregiverDisplayName(displayName)
                .status(entity.getStatus())
                .permissions(fromJson(entity.getPermissionsJson(), new TypeReference<Map<String, Boolean>>() {}))
                .alertPolicy(fromJson(entity.getAlertPolicyJson(), new TypeReference<Map<String, Object>>() {}))
                .consentedAt(entity.getConsentedAt())
                .revokedAt(entity.getRevokedAt())
                .createdAt(entity.getCreatedAt())
                .build();
    }

    private String generateSecureToken() {
        byte[] bytes = new byte[32];
        new SecureRandom().nextBytes(bytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }

    private String sha256(String input) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(input.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(hash);
        } catch (Exception e) {
            throw new RuntimeException("SHA-256 unavailable", e);
        }
    }

    private void sendInvitationEmail(String ownerName, String toEmail, String token) {
        try {
            String acceptUrl = frontendUrl + "/caregiver/accept-invitation?token=" + token;
            SimpleMailMessage msg = new SimpleMailMessage();
            msg.setFrom(fromAddress);
            msg.setTo(toEmail);
            msg.setSubject("DoseMate — " + ownerName + " invited you as a Caregiver");
            msg.setText("Hello,\n\n" + ownerName + " has invited you to view their medication reminder status on DoseMate.\n\n"
                    + "To accept this invitation and connect your account, please click the following link:\n"
                    + acceptUrl + "\n\n"
                    + "This link will expire in 7 days.\n\n"
                    + "Best regards,\nThe DoseMate Team");
            mailSender.send(msg);
        } catch (Exception e) {
            log.warn("Failed to send caregiver invitation email to {}: {}", toEmail, e.getMessage());
        }
    }

    private String toJson(Object obj) {
        if (obj == null) return null;
        try {
            return objectMapper.writeValueAsString(obj);
        } catch (Exception e) {
            return null;
        }
    }

    private <T> T fromJson(String json, TypeReference<T> ref) {
        if (json == null || json.isBlank()) return null;
        try {
            return objectMapper.readValue(json, ref);
        } catch (Exception e) {
            return null;
        }
    }
}
