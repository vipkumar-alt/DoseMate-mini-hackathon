package com.dosemate.notification;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface NotificationAttemptRepository extends JpaRepository<NotificationAttemptEntity, String> {

    List<NotificationAttemptEntity> findByUserIdOrderByCreatedAtDesc(String userId);

    boolean existsByDoseOccurrenceIdAndTypeAndDeliveryStatus(
            String doseOccurrenceId, String type, String deliveryStatus);
}
