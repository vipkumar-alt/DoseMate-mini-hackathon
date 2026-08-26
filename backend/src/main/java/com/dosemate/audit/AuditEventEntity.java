package com.dosemate.audit;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.UuidGenerator;

import java.time.Instant;

@Entity
@Table(name = "audit_events")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AuditEventEntity {

    @Id
    @UuidGenerator
    @Column(name = "id", length = 36, columnDefinition = "CHAR(36)", nullable = false, updatable = false)
    private String id;

    @Column(name = "actor_user_id", length = 36, columnDefinition = "CHAR(36)")
    private String actorUserId;

    @Column(name = "action", nullable = false, length = 100)
    private String action; // MEDICATION_CREATED, SCHEDULE_UPDATED, CAREGIVER_INVITED, etc.

    @Column(name = "resource_type", nullable = false, length = 100)
    private String resourceType;

    @Column(name = "resource_id", length = 255)
    private String resourceId;

    @Column(name = "metadata", columnDefinition = "JSON")
    private String metadataJson;

    @Column(name = "ip_hash", length = 255)
    private String ipHash;

    @Column(name = "user_agent", length = 500)
    private String userAgent;

    @Column(name = "created_at", nullable = false, updatable = false)
    @Builder.Default
    private Instant createdAt = Instant.now();
}
