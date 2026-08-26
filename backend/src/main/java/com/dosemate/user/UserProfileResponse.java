package com.dosemate.user;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class UserProfileResponse {
    private String id;
    private String email;
    private String displayName;
    private String timezone;
    private String locale;
    private boolean emailVerified;
    private boolean detailedLockScreenNotifications;
    private Instant createdAt;
}
