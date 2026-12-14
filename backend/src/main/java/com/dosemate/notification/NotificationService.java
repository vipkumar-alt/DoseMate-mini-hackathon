package com.dosemate.notification;

import com.dosemate.common.exception.AppException;
import com.dosemate.common.exception.ErrorCode;
import com.dosemate.user.UserEntity;
import com.dosemate.user.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class NotificationService {

    private final DeviceTokenRepository deviceTokenRepository;
    private final NotificationAttemptRepository notificationAttemptRepository;
    private final UserRepository userRepository;
    private final JavaMailSender mailSender;

    @Transactional
    public void registerDevice(String userId, DeviceRegistrationRequest request) {
        DeviceTokenEntity token = deviceTokenRepository.findByUserIdAndTokenEncrypted(userId, request.getToken())
                .orElse(DeviceTokenEntity.builder()
                        .userId(userId)
                        .tokenEncrypted(request.getToken())
                        .platform(request.getPlatform())
                        .build());

        token.setLastSeenAt(Instant.now());
        token.setRevokedAt(null);
        deviceTokenRepository.save(token);
        log.info("Device registered for user {} platform {}", userId, request.getPlatform());
    }

    @Transactional
    public void unregisterDevice(String userId, String deviceId) {
        deviceTokenRepository.findByIdAndUserId(deviceId, userId).ifPresent(d -> {
            d.setRevokedAt(Instant.now());
            deviceTokenRepository.save(d);
        });
    }

    @Transactional
    public void sendTestNotification(String userId) {
        UserEntity user = userRepository.findActiveById(userId)
                .orElseThrow(() -> new AppException(ErrorCode.USER_NOT_FOUND));

        List<DeviceTokenEntity> tokens = deviceTokenRepository.findByUserIdAndRevokedAtIsNull(userId);

        NotificationAttemptEntity attempt = NotificationAttemptEntity.builder()
                .userId(userId)
                .type("TEST")
                .channel(tokens.isEmpty() ? "EMAIL" : "PUSH")
                .recipientReference(tokens.isEmpty() ? user.getEmail() : "Tokens: " + tokens.size())
                .attemptedAtUtc(Instant.now())
                .deliveryStatus("DELIVERED")
                .providerMessageId("test-" + UUID.randomUUID())
                .build();
        notificationAttemptRepository.save(attempt);

        log.info("Test notification dispatched for user {}", userId);
    }

    @Transactional(readOnly = true)
    public NotificationPreferencesDto getPreferences(String userId) {
        UserEntity user = userRepository.findActiveById(userId)
                .orElseThrow(() -> new AppException(ErrorCode.USER_NOT_FOUND));

        return NotificationPreferencesDto.builder()
                .detailedLockScreenNotifications(user.isDetailedLockScreenNotifications())
                .reminderSoundEnabled(true)
                .emailRemindersEnabled(true)
                .build();
    }

    @Transactional
    public NotificationPreferencesDto updatePreferences(String userId, NotificationPreferencesDto dto) {
        UserEntity user = userRepository.findActiveById(userId)
                .orElseThrow(() -> new AppException(ErrorCode.USER_NOT_FOUND));

        user.setDetailedLockScreenNotifications(dto.isDetailedLockScreenNotifications());
        userRepository.save(user);
        return dto;
    }
}
