package com.dosemate.audit;

import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Map;

@Service
@RequiredArgsConstructor
@Slf4j
public class AuditService {

    private final AuditEventRepository auditEventRepository;
    private final ObjectMapper objectMapper;

    @Transactional
    public void recordEvent(String actorUserId, String action, String resourceType, String resourceId, Map<String, Object> metadata) {
        try {
            String meta = metadata != null ? objectMapper.writeValueAsString(metadata) : null;
            AuditEventEntity event = AuditEventEntity.builder()
                    .actorUserId(actorUserId)
                    .action(action)
                    .resourceType(resourceType)
                    .resourceId(resourceId)
                    .metadataJson(meta)
                    .build();
            auditEventRepository.save(event);
            log.debug("Audit event recorded: action={} resource={}", action, resourceType);
        } catch (Exception e) {
            log.warn("Failed to record audit event: {}", e.getMessage());
        }
    }
}
