package com.time.approvalworkflowjwt.controller;

import com.time.approvalworkflowjwt.dto.ApiResponse;
import com.time.approvalworkflowjwt.dto.DecisionDTO;
import com.time.approvalworkflowjwt.dto.RequestInputDTO;
import com.time.approvalworkflowjwt.model.ApprovalRequest;
import com.time.approvalworkflowjwt.model.RequestStatus;
import com.time.approvalworkflowjwt.model.User;
import com.time.approvalworkflowjwt.service.RequestService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.validation.Valid;
import java.util.List;

/**
 * The caller is the user in the token (cookie or Bearer header).
 */
@RestController
@RequestMapping("/api/requests")
public class RequestController {

    private final RequestService requestService;

    public RequestController(RequestService requestService) {
        this.requestService = requestService;
    }

    @PostMapping
    public ResponseEntity<ApiResponse<ApprovalRequest>> create(@AuthenticationPrincipal User actor,
                                                               @Valid @RequestBody RequestInputDTO body) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Request created and waiting for approval", requestService.create(actor, body)));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<ApprovalRequest>>> list(@AuthenticationPrincipal User actor,
                                                                   @RequestParam(required = false) RequestStatus status) {
        return ResponseEntity.ok(ApiResponse.ok("Requests fetched successfully", requestService.list(actor, status)));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<ApprovalRequest>> get(@AuthenticationPrincipal User actor,
                                                            @PathVariable String id) {
        return ResponseEntity.ok(ApiResponse.ok("Request fetched successfully", requestService.get(actor, id)));
    }

    /** PUT, PATCH and POST all work, so the client can use whichever verb it prefers. */
    @RequestMapping(value = "/{id}/approve", method = {RequestMethod.PUT, RequestMethod.PATCH, RequestMethod.POST})
    public ResponseEntity<ApiResponse<ApprovalRequest>> approve(@AuthenticationPrincipal User actor,
                                                                @PathVariable String id,
                                                                @Valid @RequestBody(required = false) DecisionDTO body) {
        return ResponseEntity.ok(ApiResponse.ok("Request approved", requestService.approve(actor, id, body)));
    }

    @RequestMapping(value = "/{id}/reject", method = {RequestMethod.PUT, RequestMethod.PATCH, RequestMethod.POST})
    public ResponseEntity<ApiResponse<ApprovalRequest>> reject(@AuthenticationPrincipal User actor,
                                                               @PathVariable String id,
                                                               @Valid @RequestBody(required = false) DecisionDTO body) {
        return ResponseEntity.ok(ApiResponse.ok("Request rejected", requestService.reject(actor, id, body)));
    }
}
