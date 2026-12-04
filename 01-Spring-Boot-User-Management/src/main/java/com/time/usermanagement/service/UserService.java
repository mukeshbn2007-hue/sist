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

    UserResponseDTO getUserById(Long id);

    UserResponseDTO updateUser(Long id, UserRequestDTO request);

    void deleteUser(Long id);

    UserResponseDTO updateUserStatus(Long id, boolean active);

    List<UserResponseDTO> searchUsers(String query);

    List<UserResponseDTO> getUsersByRole(Role role);
}
