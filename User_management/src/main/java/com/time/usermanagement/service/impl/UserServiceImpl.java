package com.time.usermanagement.service.impl;

import com.time.usermanagement.dto.UserRequestDTO;
import com.time.usermanagement.dto.UserResponseDTO;
import com.time.usermanagement.exception.DuplicateResourceException;
import com.time.usermanagement.exception.ResourceNotFoundException;
import com.time.usermanagement.model.Role;
import com.time.usermanagement.model.User;
import com.time.usermanagement.repository.UserRepository;
import com.time.usermanagement.service.UserService;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Default implementation of {@link UserService}.
 */
@Service
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;

    public UserServiceImpl(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    public UserResponseDTO createUser(UserRequestDTO request) {
        if (userRepository.existsByUsername(request.getUsername())) {
            throw new DuplicateResourceException("Username already exists: " + request.getUsername());
        }
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new DuplicateResourceException("Email already exists: " + request.getEmail());
        }

        User user = new User();
        applyRequestToEntity(request, user, true);
        User saved = userRepository.save(user);
        return toResponseDTO(saved);
    }

    @Override
    public List<UserResponseDTO> getAllUsers() {
        return userRepository.findAll()
                .stream()
                .map(this::toResponseDTO)
                .collect(Collectors.toList());
    }

    @Override
    public UserResponseDTO getUserById(String id) {
        User user = findUserOrThrow(id);
        return toResponseDTO(user);
    }

    @Override
    public UserResponseDTO updateUser(String id, UserRequestDTO request) {
        User existing = findUserOrThrow(id);

        if (!existing.getUsername().equalsIgnoreCase(request.getUsername())
                && userRepository.existsByUsername(request.getUsername())) {
            throw new DuplicateResourceException("Username already exists: " + request.getUsername());
        }
        if (!existing.getEmail().equalsIgnoreCase(request.getEmail())
                && userRepository.existsByEmail(request.getEmail())) {
            throw new DuplicateResourceException("Email already exists: " + request.getEmail());
        }

        applyRequestToEntity(request, existing, false);
        User updated = userRepository.save(existing);
        return toResponseDTO(updated);
    }

    @Override
    public void deleteUser(String id) {
        User existing = findUserOrThrow(id);
        userRepository.delete(existing);
    }

    @Override
    public UserResponseDTO updateUserStatus(String id, boolean active) {
        User existing = findUserOrThrow(id);
        existing.setActive(active);
        existing.setUpdatedAt(LocalDateTime.now());
        User updated = userRepository.save(existing);
        return toResponseDTO(updated);
    }

    @Override
    public List<UserResponseDTO> searchUsers(String query) {
        String term = query == null ? "" : query.trim();
        return userRepository
                .findByFullNameContainingIgnoreCaseOrUsernameContainingIgnoreCaseOrEmailContainingIgnoreCase(
                        term, term, term)
                .stream()
                .map(this::toResponseDTO)
                .collect(Collectors.toList());
    }

    @Override
    public List<UserResponseDTO> getUsersByRole(Role role) {
        return userRepository.findByRole(role)
                .stream()
                .map(this::toResponseDTO)
                .collect(Collectors.toList());
    }

    private User findUserOrThrow(String id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + id));
    }

    private void applyRequestToEntity(UserRequestDTO request, User user, boolean isCreate) {
        user.setUsername(request.getUsername().trim());
        user.setFullName(request.getFullName().trim());
        user.setEmail(request.getEmail().trim());
        LocalDateTime now = LocalDateTime.now();
        if (isCreate) {
            user.setCreatedAt(now);
        }
        user.setUpdatedAt(now);
        user.setPhone(request.getPhone() != null ? request.getPhone().trim() : null);

        if (request.getRole() != null) {
            user.setRole(request.getRole());
        } else if (isCreate) {
            user.setRole(Role.USER);
        }

        if (request.getActive() != null) {
            user.setActive(request.getActive());
        } else if (isCreate) {
            user.setActive(true);
        }
    }

    private UserResponseDTO toResponseDTO(User user) {
        return new UserResponseDTO(
                user.getId(),
                user.getUsername(),
                user.getFullName(),
                user.getEmail(),
                user.getPhone(),
                user.getRole(),
                user.isActive(),
                user.getCreatedAt(),
                user.getUpdatedAt()
        );
    }
}
