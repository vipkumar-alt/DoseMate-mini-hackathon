package com.dosemate.schedule;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ScheduleRepository extends JpaRepository<MedicationScheduleEntity, String> {

    List<MedicationScheduleEntity> findByMedicationIdAndActiveTrue(String medicationId);

    List<MedicationScheduleEntity> findByUserIdAndActiveTrue(String userId);

    Optional<MedicationScheduleEntity> findByIdAndUserId(String id, String userId);

    List<MedicationScheduleEntity> findByUserIdAndActiveTrueAndMedicationId(String userId, String medicationId);
}
