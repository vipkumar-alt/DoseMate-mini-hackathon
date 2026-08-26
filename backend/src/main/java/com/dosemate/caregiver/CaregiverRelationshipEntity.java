package com.dosemate.caregiver;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.UuidGenerator;

import java.time.Instant;

@Entity
@Table(name = "caregiver_relationships")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CaregiverRelationshipEntity {

    public enum Status {
        PENDING, ACTIVE, REVOKED, EXPIRED
    }

    @Id
    @UuidGenerator
    @Column(name = "id", length = 36, columnDefinition = "CHAR(36)", nullable = false, updatable = false)
    private String id;

    @Column(name = "owner_user_id", nullable = false, length = 36, columnDefinition = "CHAR(36)")
    private String ownerUserId;

    @Column(name = "caregiver_user_id", length = 36, columnDefinition = "CHAR(36)")
    private String caregiverUserId;

    @Column(name = "invitation_email", nullable = false, length = 255)
    private String invitationEmail;

    @Column(name = "invitation_token_hash", unique = true, length = 255)
    private String invitationTokenHash;

    @Column(name = "invitation_expires_at")
    private Instant invitationExpiresAt;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    @Builder.Default
    private Status status = Status.PENDING;

    /**
     * JSON object string, e.g. {"view_medications": true, "view_adherence": true}
     */
    @Column(name = "permissions", columnDefinition = "JSON")
    private String permissionsJson;

    /**
     * JSON object string, e.g. {"notify_on_consecutive_missed": 2}
     */
    @Column(name = "alert_policy", columnDefinition = "JSON")
    private String alertPolicyJson;

    @Column(name = "consented_at")
    private Instant consentedAt;

    @Column(name = "revoked_at")
    private Instant revokedAt;

    @Column(name = "created_at", nullable = false, updatable = false)
    @Builder.Default
    private Instant createdAt = Instant.now();

    @Column(name = "updated_at", nullable = false)
    @Builder.Default
    private Instant updatedAt = Instant.now();

    @PreUpdate
    public void preUpdate() {
        this.updatedAt = Instant.now();
    }
}
