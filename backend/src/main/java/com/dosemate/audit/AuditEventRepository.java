package com.dosemate.audit;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AuditEventRepository extends JpaRepository<AuditEventEntity, String> {

    List<AuditEventEntity> findByActorUserIdOrderByCreatedAtDesc(String actorUserId);
}
