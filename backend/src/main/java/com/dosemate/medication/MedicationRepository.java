package com.dosemate.medication;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface MedicationRepository extends JpaRepository<MedicationEntity, String> {

    Page<MedicationEntity> findByUserId(String userId, Pageable pageable);

    Page<MedicationEntity> findByUserIdAndStatus(String userId, MedicationEntity.Status status, Pageable pageable);

    Optional<MedicationEntity> findByIdAndUserId(String id, String userId);

    @Query("SELECT m FROM MedicationEntity m WHERE m.userId = :userId AND m.status = 'ACTIVE'")
    List<MedicationEntity> findActiveByUserId(String userId);
}
