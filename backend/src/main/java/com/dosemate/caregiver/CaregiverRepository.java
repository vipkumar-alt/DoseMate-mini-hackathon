package com.dosemate.caregiver;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface CaregiverRepository extends JpaRepository<CaregiverRelationshipEntity, String> {

    List<CaregiverRelationshipEntity> findByOwnerUserIdAndStatusNot(String ownerUserId, CaregiverRelationshipEntity.Status status);

    List<CaregiverRelationshipEntity> findByOwnerUserId(String ownerUserId);

    Optional<CaregiverRelationshipEntity> findByIdAndOwnerUserId(String id, String ownerUserId);

    Optional<CaregiverRelationshipEntity> findByInvitationTokenHash(String tokenHash);

    List<CaregiverRelationshipEntity> findByCaregiverUserIdAndStatus(String caregiverUserId, CaregiverRelationshipEntity.Status status);

    @Query("SELECT c FROM CaregiverRelationshipEntity c WHERE c.ownerUserId = :ownerUserId AND c.status = 'ACTIVE'")
    List<CaregiverRelationshipEntity> findActiveByOwnerUserId(@Param("ownerUserId") String ownerUserId);

    boolean existsByOwnerUserIdAndInvitationEmailAndStatusIn(
            String ownerUserId, String email, List<CaregiverRelationshipEntity.Status> statuses);
}
