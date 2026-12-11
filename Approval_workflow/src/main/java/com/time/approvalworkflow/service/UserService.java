package com.time.approvalworkflow.service;

import com.time.approvalworkflow.exception.ForbiddenException;
import com.time.approvalworkflow.exception.ResourceNotFoundException;
import com.time.approvalworkflow.exception.UnauthorizedException;
import com.time.approvalworkflow.model.User;
import com.time.approvalworkflow.repository.UserRepository;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Looks users up and identifies the caller from the X-User-Id header.
 * (Real login with JWT tokens is a later stage; this keeps the roles and rules testable now.)
 */
@Service
public class UserService {

    private final UserRepository userRepository;

    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public User requireActiveUser(String userId) {
        if (userId == null || userId.trim().isEmpty()) {
            throw new UnauthorizedException("Header 'X-User-Id' is required");
        }
        User user = userRepository.findById(userId.trim())
                .orElseThrow(() -> new UnauthorizedException("Unknown user: " + userId));
        if (!user.isActive()) {
            throw new ForbiddenException("This account is deactivated");
        }
        return user;
    }

    public List<User> getAllUsers() {
        return userRepository.findAll();
    }

    public User getUserById(String id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + id));
    }
}
