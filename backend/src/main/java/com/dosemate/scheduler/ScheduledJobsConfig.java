package com.dosemate.scheduler;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;

@Configuration
@EnableScheduling
@RequiredArgsConstructor
@Slf4j
public class ScheduledJobsConfig {

    private final OccurrenceGeneratorService occurrenceGeneratorService;
    private final MissedDoseProcessorService missedDoseProcessorService;
    private final ReminderDispatcherService reminderDispatcherService;

    // Run occurrence generator every 6 hours and shortly after startup
    @Scheduled(initialDelay = 5000, fixedRate = 6 * 3600 * 1000)
    public void scheduleOccurrenceGeneration() {
        try {
            occurrenceGeneratorService.generateOccurrences();
        } catch (Exception e) {
            log.error("Error running occurrence generator job: {}", e.getMessage());
        }
    }

    // Check missed doses every 1 minute
    @Scheduled(initialDelay = 10000, fixedRate = 60 * 1000)
    public void scheduleMissedDoseProcessing() {
        try {
            missedDoseProcessorService.processMissedDoses();
        } catch (Exception e) {
            log.error("Error running missed dose processor job: {}", e.getMessage());
        }
    }

    // Dispatch reminders every 1 minute
    @Scheduled(initialDelay = 15000, fixedRate = 60 * 1000)
    public void scheduleReminderDispatching() {
        try {
            reminderDispatcherService.dispatchReminders();
        } catch (Exception e) {
            log.error("Error running reminder dispatcher job: {}", e.getMessage());
        }
    }
}
