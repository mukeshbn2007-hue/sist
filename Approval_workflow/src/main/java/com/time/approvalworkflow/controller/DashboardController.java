package com.time.approvalworkflow.controller;

import com.time.approvalworkflow.dto.ApiResponse;
import com.time.approvalworkflow.model.User;
import com.time.approvalworkflow.service.RequestWorkflowService;
import com.time.approvalworkflow.service.UserService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestHeader;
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
    private final UserService userService;

    public DashboardController(RequestWorkflowService workflowService, UserService userService) {
        this.workflowService = workflowService;
        this.userService = userService;
    }

    @GetMapping("/stats")
    public ResponseEntity<ApiResponse<Map<String, Object>>> stats(@RequestHeader("X-User-Id") String userId) {
        User actor = userService.requireActiveUser(userId);
        return ResponseEntity.ok(ApiResponse.ok("Dashboard fetched successfully", workflowService.dashboard(actor)));
    }
}
