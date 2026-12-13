package com.time.approvalworkflowjwt.service;

import com.time.approvalworkflowjwt.exception.ForbiddenException;
import com.time.approvalworkflowjwt.model.Role;
import com.time.approvalworkflowjwt.model.User;
import com.time.approvalworkflowjwt.repository.UserRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class UserService {

    private final UserRepository userRepository;

    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public List<User> listAll(User actor) {
        if (actor.getRole() != Role.ADMIN) {
            throw new ForbiddenException("Only an ADMIN can list all users");
        }
        return userRepository.findAll();
    }
}
