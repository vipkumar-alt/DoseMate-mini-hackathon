package com.dosemate.medication;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.UuidGenerator;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;

@Entity
@Table(name = "medications")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class MedicationEntity {

    public enum Form {
        TABLET, CAPSULE, LIQUID, INJECTION, INHALER, DROPS, TOPICAL, OTHER
    }

    public enum Status {
        ACTIVE, PAUSED, ARCHIVED
    }

    @Id
    @UuidGenerator
    @Column(name = "id", length = 36, columnDefinition = "CHAR(36)", nullable = false, updatable = false)
    private String id;

    @Column(name = "user_id", nullable = false, length = 36, columnDefinition = "CHAR(36)")
    private String userId;

    @Column(name = "name", nullable = false, length = 255)
    private String name;

    @Column(name = "dosage_value", nullable = false, length = 50)
    private String dosageValue;

    @Column(name = "dosage_unit", nullable = false, length = 50)
    private String dosageUnit;

    @Enumerated(EnumType.STRING)
    @Column(name = "form", nullable = false, length = 20)
    @Builder.Default
    private Form form = Form.TABLET;

    @Column(name = "instructions", columnDefinition = "TEXT")
    private String instructions;

    @Column(name = "notes", columnDefinition = "TEXT")
    private String notes;

    @Column(name = "start_date", nullable = false)
    private LocalDate startDate;

    @Column(name = "end_date")
    private LocalDate endDate;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 10)
    @Builder.Default
    private Status status = Status.ACTIVE;

    @Column(name = "units_per_dose", precision = 10, scale = 3)
    private BigDecimal unitsPerDose;

    @Column(name = "quantity_remaining", precision = 10, scale = 3)
    private BigDecimal quantityRemaining;

    @Column(name = "refill_threshold", precision = 10, scale = 3)
    private BigDecimal refillThreshold;

    @Column(name = "image_object_key", length = 500)
    private String imageObjectKey;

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
