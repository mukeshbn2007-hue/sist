package com.time.approvalworkflow.controller;

import com.time.approvalworkflow.dto.ApiResponse;
import com.time.approvalworkflow.dto.DecisionDTO;
import com.time.approvalworkflow.dto.PageResponse;
import com.time.approvalworkflow.dto.RequestInputDTO;
import com.time.approvalworkflow.model.ApprovalRequest;
import com.time.approvalworkflow.model.Category;
import com.time.approvalworkflow.model.Priority;
import com.time.approvalworkflow.model.RequestStatus;
import com.time.approvalworkflow.model.User;
import com.time.approvalworkflow.service.RequestWorkflowService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;

/**
 * REST endpoints of the approval workflow. The caller is the user identified by the JWT in the Authorization header.
 */
@RestController
@RequestMapping("/api/requests")
public class RequestController {

    private final RequestWorkflowService workflowService;

    public RequestController(RequestWorkflowService workflowService) {
        this.workflowService = workflowService;
    }

    @PostMapping
    public ResponseEntity<ApiResponse<ApprovalRequest>> create(@AuthenticationPrincipal User actor,
                                                               @Valid @RequestBody RequestInputDTO body) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Request created as DRAFT", workflowService.createRequest(actor, body)));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<PageResponse<ApprovalRequest>>> list(
            @AuthenticationPrincipal User actor,
            @RequestParam(required = false) RequestStatus status,
            @RequestParam(required = false) Category category,
            @RequestParam(required = false) Priority priority,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(ApiResponse.ok("Requests fetched successfully",
                workflowService.listRequests(actor, status, category, priority, page, size)));
    }

    @GetMapping("/{requestNo}")
    public ResponseEntity<ApiResponse<ApprovalRequest>> get(@AuthenticationPrincipal User actor,
                                                            @PathVariable String requestNo) {
        return ResponseEntity.ok(ApiResponse.ok("Request fetched successfully",
                workflowService.getRequest(actor, requestNo)));
    }

    @PutMapping("/{requestNo}")
    public ResponseEntity<ApiResponse<ApprovalRequest>> update(@AuthenticationPrincipal User actor,
                                                               @PathVariable String requestNo,
                                                               @Valid @RequestBody RequestInputDTO body) {
        return ResponseEntity.ok(ApiResponse.ok("Request updated successfully",
                workflowService.updateRequest(actor, requestNo, body)));
    }

    @DeleteMapping("/{requestNo}")
    public ResponseEntity<ApiResponse<Void>> delete(@AuthenticationPrincipal User actor,
                                                    @PathVariable String requestNo) {
        workflowService.deleteRequest(actor, requestNo);
        return ResponseEntity.ok(ApiResponse.ok("Request deleted successfully", null));
    }

    @PostMapping("/{requestNo}/submit")
    public ResponseEntity<ApiResponse<ApprovalRequest>> submit(@AuthenticationPrincipal User actor,
                                                               @PathVariable String requestNo) {
        return ResponseEntity.ok(ApiResponse.ok("Request submitted for approval",
                workflowService.submitRequest(actor, requestNo)));
    }

    @PostMapping("/{requestNo}/approve")
    public ResponseEntity<ApiResponse<ApprovalRequest>> approve(@AuthenticationPrincipal User actor,
                                                                @PathVariable String requestNo,
                                                                @Valid @RequestBody(required = false) DecisionDTO body) {
        return ResponseEntity.ok(ApiResponse.ok("Request approved",
                workflowService.decide(actor, requestNo, true, body == null ? null : body.getReason())));
    }

    @PostMapping("/{requestNo}/reject")
    public ResponseEntity<ApiResponse<ApprovalRequest>> reject(@AuthenticationPrincipal User actor,
                                                               @PathVariable String requestNo,
                                                               @Valid @RequestBody(required = false) DecisionDTO body) {
        return ResponseEntity.ok(ApiResponse.ok("Request rejected",
                workflowService.decide(actor, requestNo, false, body == null ? null : body.getReason())));
    }

    @PostMapping("/{requestNo}/close")
    public ResponseEntity<ApiResponse<ApprovalRequest>> close(@AuthenticationPrincipal User actor,
                                                              @PathVariable String requestNo,
                                                              @Valid @RequestBody(required = false) DecisionDTO body) {
        return ResponseEntity.ok(ApiResponse.ok("Request closed",
                workflowService.closeRequest(actor, requestNo, body == null ? null : body.getReason())));
    }

    @PostMapping("/{requestNo}/archive")
    public ResponseEntity<ApiResponse<ApprovalRequest>> archive(@AuthenticationPrincipal User actor,
                                                                @PathVariable String requestNo) {
        return ResponseEntity.ok(ApiResponse.ok("Request archived",
                workflowService.archiveRequest(actor, requestNo)));
    }
}
