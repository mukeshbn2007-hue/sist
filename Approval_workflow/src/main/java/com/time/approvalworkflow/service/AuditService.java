package com.time.approvalworkflow.service;

import com.time.approvalworkflow.model.Actor;
import com.time.approvalworkflow.model.AuditLog;
import com.time.approvalworkflow.model.User;
import com.time.approvalworkflow.repository.AuditLogRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.time.Clock;
import java.util.Collections;
import java.util.Map;

/**
 * Writes the append-only audit trail and reads it back.
 */
@Service
public class AuditService {

    private final AuditLogRepository auditLogRepository;
    private final Clock clock;

    public AuditService(AuditLogRepository auditLogRepository, Clock clock) {
        this.auditLogRepository = auditLogRepository;
        this.clock = clock;
    }

    public void log(User actor, String action, String entityType, String entityId, Map<String, Object> details) {
        save(Actor.of(actor), action, entityType, entityId, details);
    }

    public void logSystem(String action, String entityType, String entityId, Map<String, Object> details) {
        save(Actor.system(), action, entityType, entityId, details);
    }

    public Page<AuditLog> trail(String entityType, String entityId, int page, int size) {
        return auditLogRepository.findByEntityTypeAndEntityId(entityType, entityId,
                PageRequest.of(page, size, Sort.by(Sort.Direction.ASC, "at")));
    }

    private void save(Actor actor, String action, String entityType, String entityId, Map<String, Object> details) {
        AuditLog entry = new AuditLog();
        entry.setAction(action);
        entry.setActor(actor);
        entry.setEntityType(entityType);
        entry.setEntityId(entityId);
        entry.setDetails(details == null ? Collections.<String, Object>emptyMap() : details);
        entry.setAt(clock.instant());
        auditLogRepository.save(entry);
    }
}
