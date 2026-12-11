package com.time.usermanagement.service;

import com.time.usermanagement.dto.UserRequestDTO;
import com.time.usermanagement.dto.UserResponseDTO;
import com.time.usermanagement.exception.DuplicateResourceException;
import com.time.usermanagement.exception.ResourceNotFoundException;
import com.time.usermanagement.model.Role;
import com.time.usermanagement.model.User;
import com.time.usermanagement.repository.UserRepository;
import com.time.usermanagement.service.impl.UserServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private UserServiceImpl userService;

    private User sampleUser;
    private UserRequestDTO sampleRequest;

    @BeforeEach
    void setUp() {
        sampleUser = new User("1", "mukesh", "Mukesh Kumar", "mukesh@timefsd.com", "+91-9876501234", Role.USER, true);
        sampleRequest = new UserRequestDTO("mukesh", "Mukesh Kumar", "mukesh@timefsd.com", "+91-9876501234", Role.USER, true);
    }

    @Test
    void createUser_success() {
        when(userRepository.existsByUsername("mukesh")).thenReturn(false);
        when(userRepository.existsByEmail("mukesh@timefsd.com")).thenReturn(false);
        when(userRepository.save(any(User.class))).thenReturn(sampleUser);

        UserResponseDTO response = userService.createUser(sampleRequest);

        assertNotNull(response);
        assertEquals("mukesh", response.getUsername());
        assertEquals("mukesh@timefsd.com", response.getEmail());
        verify(userRepository, times(1)).save(any(User.class));
    }

    @Test
    void createUser_duplicateUsername_throwsException() {
        when(userRepository.existsByUsername("mukesh")).thenReturn(true);

        assertThrows(DuplicateResourceException.class, () -> userService.createUser(sampleRequest));
        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    void getAllUsers_returnsList() {
        when(userRepository.findAll()).thenReturn(Arrays.asList(sampleUser));

        List<UserResponseDTO> users = userService.getAllUsers();

        assertEquals(1, users.size());
        assertEquals("mukesh", users.get(0).getUsername());
    }

    @Test
    void getUserById_notFound_throwsException() {
        when(userRepository.findById("99")).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> userService.getUserById("99"));
    }

    @Test
    void deleteUser_success() {
        when(userRepository.findById("1")).thenReturn(Optional.of(sampleUser));

        userService.deleteUser("1");

        verify(userRepository, times(1)).delete(sampleUser);
    }
}
