package com.time.approvalworkflow.controller;

import com.time.approvalworkflow.dto.ApiResponse;
import com.time.approvalworkflow.dto.UserInputDTO;
import com.time.approvalworkflow.model.User;
import com.time.approvalworkflow.service.UserService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.validation.Valid;
import java.util.List;

@RestController
@RequestMapping("/api/users")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @PostMapping
    public ResponseEntity<ApiResponse<User>> create(@Valid @RequestBody UserInputDTO body) {
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.ok("User created", userService.create(body)));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<User>>> getAll() {
        return ResponseEntity.ok(ApiResponse.ok("Users fetched successfully", userService.getAll()));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<User>> getById(@PathVariable String id) {
        return ResponseEntity.ok(ApiResponse.ok("User fetched successfully", userService.getById(id)));
    }
}
