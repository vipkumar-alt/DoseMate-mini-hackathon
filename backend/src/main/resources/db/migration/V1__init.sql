-- ============================================================
-- DoseMate — V1: Application schema (all core tables)
-- All timestamps stored in UTC.
-- UUIDs as CHAR(36) — generated at application layer.
-- ============================================================

SET NAMES utf8mb4;
SET time_zone = '+00:00';

-- ── users ──────────────────────────────────────────────────────────────────
CREATE TABLE IF NOT EXISTS users (
    id                              CHAR(36)     NOT NULL,
    auth_subject                    VARCHAR(255)          UNIQUE,
    email                           VARCHAR(255) NOT NULL UNIQUE,
    password_hash                   VARCHAR(255),               -- null when using external OIDC
    display_name                    VARCHAR(255),
    timezone                        VARCHAR(100) NOT NULL DEFAULT 'UTC',
    locale                          VARCHAR(20)  NOT NULL DEFAULT 'en',
    email_verified                  BOOLEAN      NOT NULL DEFAULT FALSE,
    detailed_lock_screen_notifications BOOLEAN   NOT NULL DEFAULT FALSE,
    created_at                      DATETIME(6)  NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    updated_at                      DATETIME(6)  NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
    deleted_at                      DATETIME(6),
    PRIMARY KEY (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE INDEX idx_users_email     ON users (email);
CREATE INDEX idx_users_deleted   ON users (deleted_at);

-- ── password_reset_tokens ───────────────────────────────────────────────────
CREATE TABLE IF NOT EXISTS password_reset_tokens (
    id         CHAR(36)    NOT NULL,
    user_id    CHAR(36)    NOT NULL,
    token_hash VARCHAR(255) NOT NULL UNIQUE,  -- SHA-256 of the raw token; raw token sent to user only
    expires_at DATETIME(6) NOT NULL,
    used_at    DATETIME(6),
    created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    PRIMARY KEY (id),
    CONSTRAINT fk_prt_user FOREIGN KEY (user_id) REFERENCES users (id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE INDEX idx_prt_token ON password_reset_tokens (token_hash);

-- ── email_verification_tokens ───────────────────────────────────────────────
CREATE TABLE IF NOT EXISTS email_verification_tokens (
    id         CHAR(36)    NOT NULL,
    user_id    CHAR(36)    NOT NULL,
    token_hash VARCHAR(255) NOT NULL UNIQUE,
    expires_at DATETIME(6) NOT NULL,
    used_at    DATETIME(6),
    created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    PRIMARY KEY (id),
    CONSTRAINT fk_evt_user FOREIGN KEY (user_id) REFERENCES users (id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ── medications ─────────────────────────────────────────────────────────────
CREATE TABLE IF NOT EXISTS medications (
    id                 CHAR(36)    NOT NULL,
    user_id            CHAR(36)    NOT NULL,
    name               VARCHAR(255) NOT NULL,
    dosage_value       VARCHAR(50)  NOT NULL,
    dosage_unit        VARCHAR(50)  NOT NULL,
    form               ENUM('TABLET','CAPSULE','LIQUID','INJECTION',
                            'INHALER','DROPS','TOPICAL','OTHER')
                                    NOT NULL DEFAULT 'TABLET',
    instructions       TEXT,
    notes              TEXT,
    start_date         DATE         NOT NULL,
    end_date           DATE,
    status             ENUM('ACTIVE','PAUSED','ARCHIVED') NOT NULL DEFAULT 'ACTIVE',
    units_per_dose     DECIMAL(10,3),
    quantity_remaining DECIMAL(10,3),
    refill_threshold   DECIMAL(10,3),
    image_object_key   VARCHAR(500),
    created_at         DATETIME(6)  NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    updated_at         DATETIME(6)  NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
    PRIMARY KEY (id),
    CONSTRAINT fk_med_user FOREIGN KEY (user_id) REFERENCES users (id) ON DELETE RESTRICT
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE INDEX idx_med_user_status ON medications (user_id, status);

-- ── medication_schedules ────────────────────────────────────────────────────
CREATE TABLE IF NOT EXISTS medication_schedules (
    id                      CHAR(36)   NOT NULL,
    medication_id           CHAR(36)   NOT NULL,
    user_id                 CHAR(36)   NOT NULL,
    schedule_type           ENUM('DAILY','WEEKDAYS','INTERVAL') NOT NULL,
    local_times             JSON       NOT NULL,         -- e.g. ["08:00","20:00"]
    weekdays                JSON,                        -- e.g. [1,2,3,4,5]  (Mon=1)
    interval_hours          INT,
    interval_start_local    TIME,
    timezone                VARCHAR(100) NOT NULL,       -- IANA identifier, e.g. "Asia/Kolkata"
    reminder_enabled        BOOLEAN    NOT NULL DEFAULT TRUE,
    response_window_minutes INT        NOT NULL DEFAULT 60,
    active                  BOOLEAN    NOT NULL DEFAULT TRUE,
    version                 INT        NOT NULL DEFAULT 1,
    created_at              DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    updated_at              DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
    PRIMARY KEY (id),
    CONSTRAINT fk_sched_medication FOREIGN KEY (medication_id) REFERENCES medications (id) ON DELETE RESTRICT,
    CONSTRAINT fk_sched_user       FOREIGN KEY (user_id)       REFERENCES users (id)       ON DELETE RESTRICT
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE INDEX idx_sched_med    ON medication_schedules (medication_id);
CREATE INDEX idx_sched_user   ON medication_schedules (user_id, active);

-- ── dose_occurrences ────────────────────────────────────────────────────────
CREATE TABLE IF NOT EXISTS dose_occurrences (
    id               CHAR(36)   NOT NULL,
    schedule_id      CHAR(36)   NOT NULL,
    medication_id    CHAR(36)   NOT NULL,
    user_id          CHAR(36)   NOT NULL,
    due_at_utc       DATETIME(6) NOT NULL,
    local_due_date   DATE        NOT NULL,
    status           ENUM('SCHEDULED','SNOOZED','TAKEN','SKIPPED','MISSED') NOT NULL DEFAULT 'SCHEDULED',
    snoozed_until_utc DATETIME(6),
    responded_at_utc  DATETIME(6),
    response_source   ENUM('APP','NOTIFICATION','CAREGIVER','SYSTEM'),
    schedule_version  INT         NOT NULL DEFAULT 1,
    created_at        DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    updated_at        DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
    PRIMARY KEY (id),
    -- Idempotency: one occurrence per schedule+time+version
    UNIQUE KEY uq_dose_occurrence (schedule_id, due_at_utc, schedule_version),
    CONSTRAINT fk_dose_schedule   FOREIGN KEY (schedule_id)   REFERENCES medication_schedules (id) ON DELETE RESTRICT,
    CONSTRAINT fk_dose_medication FOREIGN KEY (medication_id) REFERENCES medications (id)           ON DELETE RESTRICT,
    CONSTRAINT fk_dose_user       FOREIGN KEY (user_id)       REFERENCES users (id)                 ON DELETE RESTRICT
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE INDEX idx_dose_user_due    ON dose_occurrences (user_id, due_at_utc);
CREATE INDEX idx_dose_status      ON dose_occurrences (status);
CREATE INDEX idx_dose_due_status  ON dose_occurrences (due_at_utc, status);
CREATE INDEX idx_dose_med         ON dose_occurrences (medication_id);

-- ── dose_status_events (audit log for dose state changes) ───────────────────
CREATE TABLE IF NOT EXISTS dose_status_events (
    id                 CHAR(36)    NOT NULL,
    dose_occurrence_id CHAR(36)    NOT NULL,
    user_id            CHAR(36)    NOT NULL,
    previous_status    ENUM('SCHEDULED','SNOOZED','TAKEN','SKIPPED','MISSED'),
    new_status         ENUM('SCHEDULED','SNOOZED','TAKEN','SKIPPED','MISSED') NOT NULL,
    event_time_utc     DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    source             ENUM('APP','NOTIFICATION','CAREGIVER','SYSTEM')        NOT NULL,
    idempotency_key    VARCHAR(255) UNIQUE,             -- prevents duplicate events
    correction_reason  TEXT,
    PRIMARY KEY (id),
    CONSTRAINT fk_dse_dose FOREIGN KEY (dose_occurrence_id) REFERENCES dose_occurrences (id) ON DELETE RESTRICT,
    CONSTRAINT fk_dse_user FOREIGN KEY (user_id)            REFERENCES users (id)             ON DELETE RESTRICT
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE INDEX idx_dse_dose ON dose_status_events (dose_occurrence_id);
CREATE INDEX idx_dse_user ON dose_status_events (user_id);

-- ── caregiver_relationships ─────────────────────────────────────────────────
CREATE TABLE IF NOT EXISTS caregiver_relationships (
    id                      CHAR(36)     NOT NULL,
    owner_user_id           CHAR(36)     NOT NULL,
    caregiver_user_id       CHAR(36),                   -- null until invitation accepted
    invitation_email        VARCHAR(255) NOT NULL,
    invitation_token_hash   VARCHAR(255),               -- SHA-256; raw token sent once by email
    invitation_expires_at   DATETIME(6),
    status                  ENUM('PENDING','ACTIVE','REVOKED','EXPIRED') NOT NULL DEFAULT 'PENDING',
    permissions             JSON,                        -- e.g. {"view_medications": true}
    alert_policy            JSON,                        -- e.g. {"consecutive_missed": 2}
    consented_at            DATETIME(6),
    revoked_at              DATETIME(6),
    created_at              DATETIME(6)  NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    updated_at              DATETIME(6)  NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
    PRIMARY KEY (id),
    CONSTRAINT fk_cg_owner    FOREIGN KEY (owner_user_id)     REFERENCES users (id) ON DELETE RESTRICT,
    CONSTRAINT fk_cg_caregiver FOREIGN KEY (caregiver_user_id) REFERENCES users (id) ON DELETE RESTRICT
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE INDEX idx_cg_owner     ON caregiver_relationships (owner_user_id, status);
CREATE INDEX idx_cg_caregiver ON caregiver_relationships (caregiver_user_id, status);
CREATE UNIQUE INDEX uq_cg_token ON caregiver_relationships (invitation_token_hash);

-- ── notification_attempts ───────────────────────────────────────────────────
CREATE TABLE IF NOT EXISTS notification_attempts (
    id                   CHAR(36)     NOT NULL,
    user_id              CHAR(36)     NOT NULL,
    dose_occurrence_id   CHAR(36),                      -- null for refill/caregiver alerts
    type                 VARCHAR(50)  NOT NULL,          -- REMINDER, MISSED_DOSE, REFILL, CAREGIVER_ALERT
    channel              VARCHAR(50)  NOT NULL,          -- PUSH, EMAIL
    recipient_reference  VARCHAR(500),
    scheduled_at_utc     DATETIME(6),
    attempted_at_utc     DATETIME(6),
    delivery_status      VARCHAR(50)  NOT NULL DEFAULT 'PENDING',
    provider_message_id  VARCHAR(255),
    retry_count          INT          NOT NULL DEFAULT 0,
    failure_code         VARCHAR(100),
    created_at           DATETIME(6)  NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    PRIMARY KEY (id),
    CONSTRAINT fk_notif_user FOREIGN KEY (user_id)            REFERENCES users (id)            ON DELETE RESTRICT,
    CONSTRAINT fk_notif_dose FOREIGN KEY (dose_occurrence_id) REFERENCES dose_occurrences (id) ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE INDEX idx_notif_user   ON notification_attempts (user_id);
CREATE INDEX idx_notif_status ON notification_attempts (delivery_status, scheduled_at_utc);

-- ── device_tokens ───────────────────────────────────────────────────────────
CREATE TABLE IF NOT EXISTS device_tokens (
    id              CHAR(36)    NOT NULL,
    user_id         CHAR(36)    NOT NULL,
    token_encrypted TEXT        NOT NULL,               -- FCM token, encrypted at rest
    platform        VARCHAR(50) NOT NULL,               -- WEB, ANDROID, IOS
    last_seen_at    DATETIME(6),
    revoked_at      DATETIME(6),
    created_at      DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    PRIMARY KEY (id),
    CONSTRAINT fk_dt_user FOREIGN KEY (user_id) REFERENCES users (id) ON DELETE RESTRICT
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE INDEX idx_dt_user ON device_tokens (user_id, revoked_at);

-- ── audit_events ────────────────────────────────────────────────────────────
CREATE TABLE IF NOT EXISTS audit_events (
    id            CHAR(36)     NOT NULL,
    actor_user_id CHAR(36),
    action        VARCHAR(100) NOT NULL,                -- MEDICATION_CREATED, SCHEDULE_UPDATED, …
    resource_type VARCHAR(100) NOT NULL,
    resource_id   VARCHAR(255),
    metadata      JSON,                                 -- redacted; no medication names in logs
    ip_hash       VARCHAR(255),
    user_agent    VARCHAR(500),
    created_at    DATETIME(6)  NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    PRIMARY KEY (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE INDEX idx_audit_actor   ON audit_events (actor_user_id);
CREATE INDEX idx_audit_action  ON audit_events (action);
CREATE INDEX idx_audit_created ON audit_events (created_at);
