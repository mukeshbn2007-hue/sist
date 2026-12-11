package com.time.employeemanagement.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.time.employeemanagement.dto.DepartmentStatsDTO;
import com.time.employeemanagement.dto.EmployeeRequestDTO;
import com.time.employeemanagement.dto.EmployeeResponseDTO;
import com.time.employeemanagement.exception.DuplicateResourceException;
import com.time.employeemanagement.exception.ResourceNotFoundException;
import com.time.employeemanagement.model.EmployeeStatus;
import com.time.employeemanagement.service.EmployeeService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Collections;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(EmployeeController.class)
class EmployeeControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private EmployeeService employeeService;

    private EmployeeResponseDTO sampleResponse() {
        return new EmployeeResponseDTO("1", "EMP001", "Arjun", "Mehta", "arjun.mehta@timefsd.com", "+91-9000000001",
                "Engineering", "Senior Developer", 1200000.0, LocalDate.of(2021, 6, 14), EmployeeStatus.ACTIVE,
                LocalDateTime.now(), LocalDateTime.now());
    }

    private EmployeeRequestDTO validRequest() {
        return new EmployeeRequestDTO("EMP001", "Arjun", "Mehta", "arjun.mehta@timefsd.com", "+91-9000000001",
                "Engineering", "Senior Developer", 1200000.0, LocalDate.of(2021, 6, 14), null);
    }

    @Test
    void createEmployee_returnsCreated() throws Exception {
        when(employeeService.createEmployee(any(EmployeeRequestDTO.class))).thenReturn(sampleResponse());

        mockMvc.perform(post("/api/employees")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(validRequest())))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.employeeCode").value("EMP001"));
    }

    @Test
    void createEmployee_invalidPayload_returnsBadRequest() throws Exception {
        EmployeeRequestDTO invalid = new EmployeeRequestDTO("", "", "", "not-an-email", "1", "", "", -5.0, null, null);

        mockMvc.perform(post("/api/employees")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalid)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.success").value(false));
    }

    @Test
    void createEmployee_duplicate_returnsConflict() throws Exception {
        when(employeeService.createEmployee(any(EmployeeRequestDTO.class)))
                .thenThrow(new DuplicateResourceException("Employee code already exists: EMP001"));

        mockMvc.perform(post("/api/employees")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(validRequest())))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.success").value(false));
    }

    @Test
    void getAllEmployees_returnsOk() throws Exception {
        when(employeeService.getAllEmployees()).thenReturn(Collections.singletonList(sampleResponse()));

        mockMvc.perform(get("/api/employees"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data[0].firstName").value("Arjun"));
    }

    @Test
    void getEmployeeById_notFound_returns404() throws Exception {
        when(employeeService.getEmployeeById("99"))
                .thenThrow(new ResourceNotFoundException("Employee not found with id: 99"));

        mockMvc.perform(get("/api/employees/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.success").value(false));
    }

    @Test
    void updateStatus_returnsOk() throws Exception {
        when(employeeService.updateEmployeeStatus("1", EmployeeStatus.ON_LEAVE)).thenReturn(sampleResponse());

        mockMvc.perform(patch("/api/employees/1/status").param("status", "ON_LEAVE"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true));
    }

    @Test
    void updateStatus_invalidValue_returnsBadRequest() throws Exception {
        mockMvc.perform(patch("/api/employees/1/status").param("status", "RETIRED"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void departmentStats_returnsOk() throws Exception {
        when(employeeService.getDepartmentStats())
                .thenReturn(Collections.singletonList(new DepartmentStatsDTO("Engineering", 2, 1000000.0, 2000000.0)));

        mockMvc.perform(get("/api/employees/stats/departments"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data[0].department").value("Engineering"))
                .andExpect(jsonPath("$.data[0].employeeCount").value(2));
    }
}
