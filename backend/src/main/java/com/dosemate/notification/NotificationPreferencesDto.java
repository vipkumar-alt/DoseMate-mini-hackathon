package com.dosemate.notification;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class NotificationPreferencesDto {
    private boolean detailedLockScreenNotifications;
    private boolean reminderSoundEnabled;
    private boolean emailRemindersEnabled;
}
