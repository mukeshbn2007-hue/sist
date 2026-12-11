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
import com.time.approvalworkflow.service.UserService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;

/**
 * REST endpoints of the approval workflow. The caller is identified by the X-User-Id header.
 */
@RestController
@RequestMapping("/api/requests")
public class RequestController {

    private static final String USER_HEADER = "X-User-Id";

    private final RequestWorkflowService workflowService;
    private final UserService userService;

    public RequestController(RequestWorkflowService workflowService, UserService userService) {
        this.workflowService = workflowService;
        this.userService = userService;
    }

    @PostMapping
    public ResponseEntity<ApiResponse<ApprovalRequest>> create(@RequestHeader(USER_HEADER) String userId,
                                                               @Valid @RequestBody RequestInputDTO body) {
        User actor = userService.requireActiveUser(userId);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Request created as DRAFT", workflowService.createRequest(actor, body)));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<PageResponse<ApprovalRequest>>> list(
            @RequestHeader(USER_HEADER) String userId,
            @RequestParam(required = false) RequestStatus status,
            @RequestParam(required = false) Category category,
            @RequestParam(required = false) Priority priority,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        User actor = userService.requireActiveUser(userId);
        return ResponseEntity.ok(ApiResponse.ok("Requests fetched successfully",
                workflowService.listRequests(actor, status, category, priority, page, size)));
    }

    @GetMapping("/{requestNo}")
    public ResponseEntity<ApiResponse<ApprovalRequest>> get(@RequestHeader(USER_HEADER) String userId,
                                                            @PathVariable String requestNo) {
        User actor = userService.requireActiveUser(userId);
        return ResponseEntity.ok(ApiResponse.ok("Request fetched successfully",
                workflowService.getRequest(actor, requestNo)));
    }

    @PutMapping("/{requestNo}")
    public ResponseEntity<ApiResponse<ApprovalRequest>> update(@RequestHeader(USER_HEADER) String userId,
                                                               @PathVariable String requestNo,
                                                               @Valid @RequestBody RequestInputDTO body) {
        User actor = userService.requireActiveUser(userId);
        return ResponseEntity.ok(ApiResponse.ok("Request updated successfully",
                workflowService.updateRequest(actor, requestNo, body)));
    }

    @DeleteMapping("/{requestNo}")
    public ResponseEntity<ApiResponse<Void>> delete(@RequestHeader(USER_HEADER) String userId,
                                                    @PathVariable String requestNo) {
        User actor = userService.requireActiveUser(userId);
        workflowService.deleteRequest(actor, requestNo);
        return ResponseEntity.ok(ApiResponse.ok("Request deleted successfully", null));
    }

    @PostMapping("/{requestNo}/submit")
    public ResponseEntity<ApiResponse<ApprovalRequest>> submit(@RequestHeader(USER_HEADER) String userId,
                                                               @PathVariable String requestNo) {
        User actor = userService.requireActiveUser(userId);
        return ResponseEntity.ok(ApiResponse.ok("Request submitted for approval",
                workflowService.submitRequest(actor, requestNo)));
    }

    @PostMapping("/{requestNo}/approve")
    public ResponseEntity<ApiResponse<ApprovalRequest>> approve(@RequestHeader(USER_HEADER) String userId,
                                                                @PathVariable String requestNo,
                                                                @Valid @RequestBody(required = false) DecisionDTO body) {
        User actor = userService.requireActiveUser(userId);
        return ResponseEntity.ok(ApiResponse.ok("Request approved",
                workflowService.decide(actor, requestNo, true, body == null ? null : body.getReason())));
    }

    @PostMapping("/{requestNo}/reject")
    public ResponseEntity<ApiResponse<ApprovalRequest>> reject(@RequestHeader(USER_HEADER) String userId,
                                                               @PathVariable String requestNo,
                                                               @Valid @RequestBody(required = false) DecisionDTO body) {
        User actor = userService.requireActiveUser(userId);
        return ResponseEntity.ok(ApiResponse.ok("Request rejected",
                workflowService.decide(actor, requestNo, false, body == null ? null : body.getReason())));
    }

    @PostMapping("/{requestNo}/close")
    public ResponseEntity<ApiResponse<ApprovalRequest>> close(@RequestHeader(USER_HEADER) String userId,
                                                              @PathVariable String requestNo,
                                                              @Valid @RequestBody(required = false) DecisionDTO body) {
        User actor = userService.requireActiveUser(userId);
        return ResponseEntity.ok(ApiResponse.ok("Request closed",
                workflowService.closeRequest(actor, requestNo, body == null ? null : body.getReason())));
    }

    @PostMapping("/{requestNo}/archive")
    public ResponseEntity<ApiResponse<ApprovalRequest>> archive(@RequestHeader(USER_HEADER) String userId,
                                                                @PathVariable String requestNo) {
        User actor = userService.requireActiveUser(userId);
        return ResponseEntity.ok(ApiResponse.ok("Request archived",
                workflowService.archiveRequest(actor, requestNo)));
    }
}
