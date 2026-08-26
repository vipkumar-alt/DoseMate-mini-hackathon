package com.dosemate.user;

import com.dosemate.common.exception.AppException;
import com.dosemate.common.exception.ErrorCode;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.ZoneId;

@Service
@RequiredArgsConstructor
@Slf4j
public class UserService {

    private final UserRepository userRepository;

    @Transactional(readOnly = true)
    public UserEntity getActiveUser(String userId) {
        return userRepository.findActiveById(userId)
            .orElseThrow(() -> new AppException(ErrorCode.USER_NOT_FOUND));
    }

    @Transactional(readOnly = true)
    public UserProfileResponse getProfile(String userId) {
        UserEntity user = getActiveUser(userId);
        return toProfileResponse(user);
    }

    @Transactional
    public UserProfileResponse updateProfile(String userId, UpdateProfileRequest request) {
        UserEntity user = getActiveUser(userId);

        if (request.getDisplayName() != null) {
            user.setDisplayName(request.getDisplayName());
        }
        if (request.getTimezone() != null) {
            // Validate timezone
            try {
                ZoneId.of(request.getTimezone());
            } catch (Exception e) {
                throw new AppException(ErrorCode.VALIDATION_FAILED, "Invalid timezone: " + request.getTimezone());
            }
            user.setTimezone(request.getTimezone());
        }
        if (request.getLocale() != null) {
            user.setLocale(request.getLocale());
        }
        if (request.getDetailedLockScreenNotifications() != null) {
            user.setDetailedLockScreenNotifications(request.getDetailedLockScreenNotifications());
        }

        userRepository.save(user);
        log.debug("Profile updated for user {}", userId);
        return toProfileResponse(user);
    }

    @Transactional
    public void deleteAccount(String userId) {
        UserEntity user = getActiveUser(userId);
        user.setDeletedAt(Instant.now());
        userRepository.save(user);
        log.info("Account soft-deleted for user {}", userId);
    }

    public UserProfileResponse toProfileResponse(UserEntity user) {
        return UserProfileResponse.builder()
            .id(user.getId())
            .email(user.getEmail())
            .displayName(user.getDisplayName())
            .timezone(user.getTimezone())
            .locale(user.getLocale())
            .emailVerified(user.isEmailVerified())
            .detailedLockScreenNotifications(user.isDetailedLockScreenNotifications())
            .createdAt(user.getCreatedAt())
            .build();
    }
}
