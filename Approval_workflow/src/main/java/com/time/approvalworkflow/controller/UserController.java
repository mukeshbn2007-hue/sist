package com.time.approvalworkflow.controller;

import com.time.approvalworkflow.dto.ApiResponse;
import com.time.approvalworkflow.model.User;
import com.time.approvalworkflow.service.UserService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * Read-only user endpoints, so a client can find the ids to put in the X-User-Id header.
 */
@RestController
@RequestMapping("/api/users")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<User>>> getAll() {
        return ResponseEntity.ok(ApiResponse.ok("Users fetched successfully", userService.getAllUsers()));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<User>> getById(@PathVariable String id) {
        return ResponseEntity.ok(ApiResponse.ok("User fetched successfully", userService.getUserById(id)));
    }
}
