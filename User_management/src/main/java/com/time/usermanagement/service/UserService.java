package com.time.usermanagement.service;

import com.time.usermanagement.dto.UserRequestDTO;
import com.time.usermanagement.dto.UserResponseDTO;
import com.time.usermanagement.model.Role;

import java.util.List;

/**
 * Service interface for managing users.
 */
public interface UserService {

    UserResponseDTO createUser(UserRequestDTO request);

    List<UserResponseDTO> getAllUsers();

    UserResponseDTO getUserById(String id);

    UserResponseDTO updateUser(String id, UserRequestDTO request);

    void deleteUser(String id);

    UserResponseDTO updateUserStatus(String id, boolean active);

    List<UserResponseDTO> searchUsers(String query);

    List<UserResponseDTO> getUsersByRole(Role role);
}
