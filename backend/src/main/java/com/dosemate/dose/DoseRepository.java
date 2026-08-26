package com.dosemate.dose;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface DoseRepository extends JpaRepository<DoseOccurrenceEntity, String> {

    @Query("SELECT d FROM DoseOccurrenceEntity d WHERE d.userId = :userId AND d.localDueDate = :date ORDER BY d.dueAtUtc ASC")
    List<DoseOccurrenceEntity> findTodayDoses(@Param("userId") String userId, @Param("date") LocalDate date);

    @Query("SELECT d FROM DoseOccurrenceEntity d WHERE d.userId = :userId " +
           "AND d.dueAtUtc >= :from AND d.dueAtUtc <= :to ORDER BY d.dueAtUtc ASC")
    Page<DoseOccurrenceEntity> findByUserIdAndDateRange(
        @Param("userId") String userId,
        @Param("from") Instant from,
        @Param("to") Instant to,
        Pageable pageable);

    @Query("SELECT d FROM DoseOccurrenceEntity d WHERE d.userId = :userId " +
           "AND d.medicationId = :medicationId " +
           "AND d.dueAtUtc >= :from AND d.dueAtUtc <= :to ORDER BY d.dueAtUtc ASC")
    Page<DoseOccurrenceEntity> findByUserIdAndMedicationIdAndDateRange(
        @Param("userId") String userId,
        @Param("medicationId") String medicationId,
        @Param("from") Instant from,
        @Param("to") Instant to,
        Pageable pageable);

    Optional<DoseOccurrenceEntity> findByIdAndUserId(String id, String userId);

    @Query("SELECT d FROM DoseOccurrenceEntity d WHERE d.status IN ('SCHEDULED','SNOOZED') " +
           "AND d.dueAtUtc <= :deadline")
    List<DoseOccurrenceEntity> findOverdueDoses(@Param("deadline") Instant deadline);

    @Query("SELECT d FROM DoseOccurrenceEntity d WHERE d.userId = :userId " +
           "AND d.dueAtUtc >= :from AND d.dueAtUtc <= :to " +
           "AND d.status IN ('TAKEN','SKIPPED','MISSED')")
    List<DoseOccurrenceEntity> findEligibleDoses(
        @Param("userId") String userId,
        @Param("from") Instant from,
        @Param("to") Instant to);

    boolean existsByScheduleIdAndDueAtUtcAndScheduleVersion(
        String scheduleId, Instant dueAtUtc, int scheduleVersion);

    @Query("SELECT d FROM DoseOccurrenceEntity d WHERE d.scheduleId = :scheduleId " +
           "AND d.status IN ('SCHEDULED','SNOOZED') AND d.dueAtUtc >= :from ORDER BY d.dueAtUtc ASC")
    List<DoseOccurrenceEntity> findFutureDosesForSchedule(
        @Param("scheduleId") String scheduleId,
        @Param("from") Instant from);
}
