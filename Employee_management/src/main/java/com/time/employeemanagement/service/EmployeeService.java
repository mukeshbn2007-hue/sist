package com.time.employeemanagement.service;

import com.time.employeemanagement.dto.DepartmentStatsDTO;
import com.time.employeemanagement.dto.EmployeeRequestDTO;
import com.time.employeemanagement.dto.EmployeeResponseDTO;
import com.time.employeemanagement.model.EmployeeStatus;

import java.util.List;

/**
 * Service interface for managing employees.
 */
public interface EmployeeService {

    EmployeeResponseDTO createEmployee(EmployeeRequestDTO request);

    List<EmployeeResponseDTO> getAllEmployees();

    EmployeeResponseDTO getEmployeeById(String id);

    EmployeeResponseDTO updateEmployee(String id, EmployeeRequestDTO request);

    void deleteEmployee(String id);

    EmployeeResponseDTO updateEmployeeStatus(String id, EmployeeStatus status);

    List<EmployeeResponseDTO> searchEmployees(String query);

    List<EmployeeResponseDTO> getEmployeesByDepartment(String department);

    List<DepartmentStatsDTO> getDepartmentStats();
}
