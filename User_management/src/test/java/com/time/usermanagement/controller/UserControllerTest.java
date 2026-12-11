package com.time.usermanagement.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.time.usermanagement.dto.UserRequestDTO;
import com.time.usermanagement.dto.UserResponseDTO;
import com.time.usermanagement.exception.ResourceNotFoundException;
import com.time.usermanagement.model.Role;
import com.time.usermanagement.service.UserService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;
import java.util.Collections;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(UserController.class)
class UserControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private UserService userService;

    @Test
    void createUser_returnsCreated() throws Exception {
        UserRequestDTO request = new UserRequestDTO("mukesh", "Mukesh Kumar", "mukesh@timefsd.com", "9876543210", Role.USER, true);
        UserResponseDTO response = new UserResponseDTO("1", "mukesh", "Mukesh Kumar", "mukesh@timefsd.com", "9876543210", Role.USER, true, LocalDateTime.now(), LocalDateTime.now());

        when(userService.createUser(any(UserRequestDTO.class))).thenReturn(response);

        mockMvc.perform(post("/api/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.username").value("mukesh"));
    }

    @Test
    void createUser_invalidPayload_returnsBadRequest() throws Exception {
        UserRequestDTO invalid = new UserRequestDTO("", "", "invalid-email", "123", Role.USER, true);

        mockMvc.perform(post("/api/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalid)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.success").value(false));
    }

    @Test
    void getAllUsers_returnsOk() throws Exception {
        UserResponseDTO response = new UserResponseDTO("1", "mukesh", "Mukesh Kumar", "mukesh@timefsd.com", "9876543210", Role.USER, true, LocalDateTime.now(), LocalDateTime.now());
        when(userService.getAllUsers()).thenReturn(Collections.singletonList(response));

        mockMvc.perform(get("/api/users"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data[0].username").value("mukesh"));
    }

    @Test
    void getUserById_notFound_returns404() throws Exception {
        when(userService.getUserById("99")).thenThrow(new ResourceNotFoundException("User not found with id: 99"));

        mockMvc.perform(get("/api/users/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.success").value(false));
    }
}
