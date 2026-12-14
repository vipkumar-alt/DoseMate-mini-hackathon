package com.dosemate.notification;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface DeviceTokenRepository extends JpaRepository<DeviceTokenEntity, String> {

    List<DeviceTokenEntity> findByUserIdAndRevokedAtIsNull(String userId);

    Optional<DeviceTokenEntity> findByIdAndUserId(String id, String userId);

    Optional<DeviceTokenEntity> findByUserIdAndTokenEncrypted(String userId, String tokenEncrypted);
}
