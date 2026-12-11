package com.time.approvalworkflow.controller;

import com.time.approvalworkflow.dto.ApiResponse;
import com.time.approvalworkflow.model.User;
import com.time.approvalworkflow.service.RequestWorkflowService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * Role-scoped dashboard numbers (MongoDB aggregation).
 */
@RestController
@RequestMapping("/api/dashboard")
public class DashboardController {

    private final RequestWorkflowService workflowService;

    public DashboardController(RequestWorkflowService workflowService) {
        this.workflowService = workflowService;
    }

    @GetMapping("/stats")
    public ResponseEntity<ApiResponse<Map<String, Object>>> stats(@AuthenticationPrincipal User actor) {
        return ResponseEntity.ok(ApiResponse.ok("Dashboard fetched successfully", workflowService.dashboard(actor)));
    }
}
