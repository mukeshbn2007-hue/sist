package com.time.approvalworkflow.controller;

import com.time.approvalworkflow.dto.ApiResponse;
import com.time.approvalworkflow.dto.ConfigUpdateDTO;
import com.time.approvalworkflow.dto.PageResponse;
import com.time.approvalworkflow.exception.ForbiddenException;
import com.time.approvalworkflow.model.AuditLog;
import com.time.approvalworkflow.model.Role;
import com.time.approvalworkflow.model.User;
import com.time.approvalworkflow.model.WorkflowConfig;
import com.time.approvalworkflow.service.AuditService;
import com.time.approvalworkflow.service.RequestWorkflowService;
import com.time.approvalworkflow.service.UserService;
import com.time.approvalworkflow.service.WorkflowConfigService;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.Collections;
import java.util.Map;

/**
 * Settings, audit trail and manual job trigger.
 */
@RestController
@RequestMapping("/api")
public class AdminController {

    private static final String USER_HEADER = "X-User-Id";

    private final UserService userService;
    private final WorkflowConfigService configService;
    private final AuditService auditService;
    private final RequestWorkflowService workflowService;

    public AdminController(UserService userService, WorkflowConfigService configService, AuditService auditService,
                           RequestWorkflowService workflowService) {
        this.userService = userService;
        this.configService = configService;
        this.auditService = auditService;
        this.workflowService = workflowService;
    }

    @GetMapping("/config")
    public ResponseEntity<ApiResponse<WorkflowConfig>> getConfig(@RequestHeader(USER_HEADER) String userId) {
        userService.requireActiveUser(userId);
        return ResponseEntity.ok(ApiResponse.ok("Settings fetched successfully", configService.getConfig()));
    }

    @PutMapping("/config")
    public ResponseEntity<ApiResponse<WorkflowConfig>> updateConfig(@RequestHeader(USER_HEADER) String userId,
                                                                    @Valid @RequestBody ConfigUpdateDTO body) {
        User actor = userService.requireActiveUser(userId);
        return ResponseEntity.ok(ApiResponse.ok("Settings updated successfully",
                configService.updateConfig(actor, body)));
    }

    @GetMapping("/audit-logs")
    public ResponseEntity<ApiResponse<PageResponse<AuditLog>>> auditTrail(
            @RequestHeader(USER_HEADER) String userId,
            @RequestParam(defaultValue = "REQUEST") String entityType,
            @RequestParam String entityId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        requireAdmin(userService.requireActiveUser(userId));
        int safePage = Math.max(page, 0);
        int safeSize = Math.min(Math.max(size, 1), 100);
        Page<AuditLog> result = auditService.trail(entityType, entityId, safePage, safeSize);
        return ResponseEntity.ok(ApiResponse.ok("Audit trail fetched successfully",
                new PageResponse<>(result.getContent(), safePage, safeSize, result.getTotalElements())));
    }

    @PostMapping("/admin/jobs/escalate")
    public ResponseEntity<ApiResponse<Map<String, Integer>>> runEscalation(
            @RequestHeader(USER_HEADER) String userId) {
        requireAdmin(userService.requireActiveUser(userId));
        int count = workflowService.escalateOverdue();
        return ResponseEntity.ok(ApiResponse.ok("Escalation check finished",
                Collections.singletonMap("escalated", count)));
    }

    private void requireAdmin(User actor) {
        if (actor.getRole() != Role.ADMIN) {
            throw new ForbiddenException("Only an ADMIN can do this");
        }
    }
}
