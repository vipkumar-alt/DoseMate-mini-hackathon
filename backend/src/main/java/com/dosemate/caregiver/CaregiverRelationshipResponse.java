package com.dosemate.caregiver;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.Map;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CaregiverRelationshipResponse {
    private String id;
    private String ownerUserId;
    private String caregiverUserId;
    private String caregiverEmail;
    private String caregiverDisplayName;
    private CaregiverRelationshipEntity.Status status;
    private Map<String, Boolean> permissions;
    private Map<String, Object> alertPolicy;
    private Instant consentedAt;
    private Instant revokedAt;
    private Instant createdAt;
}
