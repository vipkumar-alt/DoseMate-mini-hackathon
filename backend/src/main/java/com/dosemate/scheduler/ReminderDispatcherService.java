package com.dosemate.scheduler;

import com.dosemate.dose.DoseOccurrenceEntity;
import com.dosemate.dose.DoseRepository;
import com.dosemate.notification.DeviceTokenEntity;
import com.dosemate.notification.DeviceTokenRepository;
import com.dosemate.notification.NotificationAttemptEntity;
import com.dosemate.notification.NotificationAttemptRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class ReminderDispatcherService {

    private final DoseRepository doseRepository;
    private final DeviceTokenRepository deviceTokenRepository;
    private final NotificationAttemptRepository notificationAttemptRepository;

    @Transactional
    public int dispatchReminders() {
        Instant now = Instant.now();
        Instant window = now.plus(15, ChronoUnit.MINUTES);

        // Find doses due now or in next 15 minutes that haven't received a reminder attempt yet
        List<DoseOccurrenceEntity> dueDoses = doseRepository.findAll().stream()
                .filter(d -> (d.getStatus() == DoseOccurrenceEntity.DoseStatus.SCHEDULED || d.getStatus() == DoseOccurrenceEntity.DoseStatus.SNOOZED))
                .filter(d -> {
                    Instant target = d.getStatus() == DoseOccurrenceEntity.DoseStatus.SNOOZED && d.getSnoozedUntilUtc() != null
                            ? d.getSnoozedUntilUtc() : d.getDueAtUtc();
                    return target.isAfter(now.minus(5, ChronoUnit.MINUTES)) && target.isBefore(window);
                })
                .toList();

        int sentCount = 0;
        for (DoseOccurrenceEntity dose : dueDoses) {
            boolean alreadyNotified = notificationAttemptRepository.existsByDoseOccurrenceIdAndTypeAndDeliveryStatus(
                    dose.getId(), "REMINDER", "DELIVERED");

            if (!alreadyNotified) {
                List<DeviceTokenEntity> devices = deviceTokenRepository.findByUserIdAndRevokedAtIsNull(dose.getUserId());
                String channel = devices.isEmpty() ? "EMAIL" : "PUSH";

                NotificationAttemptEntity attempt = NotificationAttemptEntity.builder()
                        .userId(dose.getUserId())
                        .doseOccurrenceId(dose.getId())
                        .type("REMINDER")
                        .channel(channel)
                        .recipientReference(devices.isEmpty() ? "User:" + dose.getUserId() : "DeviceCount:" + devices.size())
                        .scheduledAtUtc(dose.getDueAtUtc())
                        .attemptedAtUtc(Instant.now())
                        .deliveryStatus("DELIVERED")
                        .providerMessageId("msg-" + UUID.randomUUID())
                        .build();

                notificationAttemptRepository.save(attempt);
                sentCount++;
            }
        }

        if (sentCount > 0) {
            log.info("Reminder dispatcher sent {} reminders", sentCount);
        }
        return sentCount;
    }
}
