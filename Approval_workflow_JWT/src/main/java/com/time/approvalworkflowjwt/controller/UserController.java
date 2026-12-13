package com.time.approvalworkflowjwt.controller;

import com.time.approvalworkflowjwt.dto.ApiResponse;
import com.time.approvalworkflowjwt.model.User;
import com.time.approvalworkflowjwt.service.UserService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/users")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    /** The logged-in user, read from the token. */
    @GetMapping("/profile")
    public ResponseEntity<ApiResponse<User>> profile(@AuthenticationPrincipal User actor) {
        return ResponseEntity.ok(ApiResponse.ok("Profile fetched successfully", actor));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<User>>> listAll(@AuthenticationPrincipal User actor) {
        return ResponseEntity.ok(ApiResponse.ok("Users fetched successfully", userService.listAll(actor)));
    }
}
