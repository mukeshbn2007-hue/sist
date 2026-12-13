package com.time.approvalworkflow.service;

import com.time.approvalworkflow.dto.UserInputDTO;
import com.time.approvalworkflow.exception.BusinessRuleException;
import com.time.approvalworkflow.exception.ResourceNotFoundException;
import com.time.approvalworkflow.model.Role;
import com.time.approvalworkflow.model.User;
import com.time.approvalworkflow.repository.UserRepository;
import org.springframework.stereotype.Service;

import java.time.Clock;
import java.util.List;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final Clock clock;

    public UserService(UserRepository userRepository, Clock clock) {
        this.userRepository = userRepository;
        this.clock = clock;
    }

    public User create(UserInputDTO input) {
        String email = input.getEmail().trim().toLowerCase();
        if (userRepository.existsByEmail(email)) {
            throw new BusinessRuleException("A user with email " + email + " already exists");
        }
        Role role = input.getRole() != null ? input.getRole() : Role.USER;
        return userRepository.save(new User(null, input.getName().trim(), email, role, clock.instant()));
    }

    public List<User> getAll() {
        return userRepository.findAll();
    }

    public User getById(String id) {
        return userRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("User not found: " + id));
    }
}
