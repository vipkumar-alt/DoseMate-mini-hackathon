package com.dosemate.dose;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface DoseStatusEventRepository extends JpaRepository<DoseStatusEventEntity, String> {

    boolean existsByIdempotencyKey(String idempotencyKey);

    Optional<DoseStatusEventEntity> findByIdempotencyKey(String idempotencyKey);
}
