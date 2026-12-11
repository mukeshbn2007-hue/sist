package com.time.approvalworkflow.service;

import com.time.approvalworkflow.dto.ConfigUpdateDTO;
import com.time.approvalworkflow.exception.BadRequestException;
import com.time.approvalworkflow.exception.ForbiddenException;
import com.time.approvalworkflow.exception.ResourceNotFoundException;
import com.time.approvalworkflow.model.Priority;
import com.time.approvalworkflow.model.Role;
import com.time.approvalworkflow.model.User;
import com.time.approvalworkflow.model.UserRef;
import com.time.approvalworkflow.model.WorkflowConfig;
import com.time.approvalworkflow.repository.WorkflowConfigRepository;
import org.springframework.stereotype.Service;

import java.time.Clock;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Reads and changes the single WORKFLOW settings document.
 */
@Service
public class WorkflowConfigService {

    public static final String CONFIG_ID = "WORKFLOW";

    private final WorkflowConfigRepository configRepository;
    private final AuditService auditService;
    private final Clock clock;

    public WorkflowConfigService(WorkflowConfigRepository configRepository, AuditService auditService, Clock clock) {
        this.configRepository = configRepository;
        this.auditService = auditService;
        this.clock = clock;
    }

    public WorkflowConfig getConfig() {
        return configRepository.findById(CONFIG_ID)
                .orElseThrow(() -> new ResourceNotFoundException("Workflow settings have not been created yet"));
    }

    public WorkflowConfig updateConfig(User actor, ConfigUpdateDTO dto) {
        if (actor.getRole() != Role.ADMIN) {
            throw new ForbiddenException("Only an ADMIN can change the workflow settings");
        }
        Map<String, Integer> sla = new LinkedHashMap<>();
        for (Priority priority : Priority.values()) {
            Integer hours = dto.getSlaHours().get(priority.name());
            if (hours == null || hours < 1) {
                throw new BadRequestException("slaHours." + priority.name() + " must be a positive number of hours");
            }
            sla.put(priority.name(), hours);
        }

        WorkflowConfig config = configRepository.findById(CONFIG_ID).orElseGet(WorkflowConfig::new);
        config.setId(CONFIG_ID);
        config.setSlaHours(sla);
        config.setMaxActiveRequestsPerUser(dto.getMaxActiveRequestsPerUser());
        config.setAutoCloseAfterDays(dto.getAutoCloseAfterDays());
        config.setArchiveAfterDays(dto.getArchiveAfterDays());
        config.setEscalationCheckMinutes(dto.getEscalationCheckMinutes());
        config.setUpdatedBy(new UserRef(actor.getId(), actor.getName()));
        config.setUpdatedAt(clock.instant());
        WorkflowConfig saved = configRepository.save(config);

        Map<String, Object> details = new LinkedHashMap<>();
        details.put("slaHours", sla);
        details.put("maxActiveRequestsPerUser", dto.getMaxActiveRequestsPerUser());
        auditService.log(actor, "CONFIG_UPDATED", "CONFIG", CONFIG_ID, details);
        return saved;
    }
}
