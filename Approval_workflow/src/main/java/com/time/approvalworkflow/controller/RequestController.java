package com.time.approvalworkflow.controller;

import com.time.approvalworkflow.dto.ApiResponse;
import com.time.approvalworkflow.dto.DecisionDTO;
import com.time.approvalworkflow.dto.RequestInputDTO;
import com.time.approvalworkflow.model.ApprovalRequest;
import com.time.approvalworkflow.model.RequestStatus;
import com.time.approvalworkflow.service.RequestService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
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

@RestController
@RequestMapping("/api/requests")
public class RequestController {

    private final RequestService requestService;

    public RequestController(RequestService requestService) {
        this.requestService = requestService;
    }

    @PostMapping
    public ResponseEntity<ApiResponse<ApprovalRequest>> create(@Valid @RequestBody RequestInputDTO body) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Request created and waiting for approval", requestService.create(body)));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<ApprovalRequest>>> list(@RequestParam(required = false) RequestStatus status,
                                                                   @RequestParam(required = false) String userId) {
        return ResponseEntity.ok(ApiResponse.ok("Requests fetched successfully", requestService.list(status, userId)));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<ApprovalRequest>> get(@PathVariable String id) {
        return ResponseEntity.ok(ApiResponse.ok("Request fetched successfully", requestService.get(id)));
    }

    /** PUT, PATCH and POST all work, so the client can use whichever verb it prefers. */
    @RequestMapping(value = "/{id}/approve", method = {RequestMethod.PUT, RequestMethod.PATCH, RequestMethod.POST})
    public ResponseEntity<ApiResponse<ApprovalRequest>> approve(@PathVariable String id,
                                                                @Valid @RequestBody DecisionDTO body) {
        return ResponseEntity.ok(ApiResponse.ok("Request approved", requestService.approve(id, body)));
    }

    @RequestMapping(value = "/{id}/reject", method = {RequestMethod.PUT, RequestMethod.PATCH, RequestMethod.POST})
    public ResponseEntity<ApiResponse<ApprovalRequest>> reject(@PathVariable String id,
                                                               @Valid @RequestBody DecisionDTO body) {
        return ResponseEntity.ok(ApiResponse.ok("Request rejected", requestService.reject(id, body)));
    }
}
