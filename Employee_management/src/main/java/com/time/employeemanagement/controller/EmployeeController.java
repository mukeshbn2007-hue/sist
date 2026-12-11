package com.time.employeemanagement.controller;

import com.time.employeemanagement.dto.ApiResponse;
import com.time.employeemanagement.dto.DepartmentStatsDTO;
import com.time.employeemanagement.dto.EmployeeRequestDTO;
import com.time.employeemanagement.dto.EmployeeResponseDTO;
import com.time.employeemanagement.model.EmployeeStatus;
import com.time.employeemanagement.service.EmployeeService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.List;

/**
 * REST controller exposing employee CRUD, search and reporting endpoints.
 */
@RestController
@RequestMapping("/api/employees")
public class EmployeeController {

    private final EmployeeService employeeService;

    public EmployeeController(EmployeeService employeeService) {
        this.employeeService = employeeService;
    }

    @PostMapping
    public ResponseEntity<ApiResponse<EmployeeResponseDTO>> createEmployee(
            @Valid @RequestBody EmployeeRequestDTO request) {
        EmployeeResponseDTO created = employeeService.createEmployee(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.ok("Employee created successfully", created));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<EmployeeResponseDTO>>> getAllEmployees() {
        return ResponseEntity.ok(ApiResponse.ok("Employees fetched successfully", employeeService.getAllEmployees()));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<EmployeeResponseDTO>> getEmployeeById(@PathVariable String id) {
        return ResponseEntity.ok(ApiResponse.ok("Employee fetched successfully", employeeService.getEmployeeById(id)));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<EmployeeResponseDTO>> updateEmployee(
            @PathVariable String id, @Valid @RequestBody EmployeeRequestDTO request) {
        return ResponseEntity.ok(ApiResponse.ok("Employee updated successfully",
                employeeService.updateEmployee(id, request)));
    }

    @PatchMapping("/{id}/status")
    public ResponseEntity<ApiResponse<EmployeeResponseDTO>> updateEmployeeStatus(
            @PathVariable String id, @RequestParam EmployeeStatus status) {
        return ResponseEntity.ok(ApiResponse.ok("Employee status updated successfully",
                employeeService.updateEmployeeStatus(id, status)));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteEmployee(@PathVariable String id) {
        employeeService.deleteEmployee(id);
        return ResponseEntity.ok(ApiResponse.ok("Employee deleted successfully", null));
    }

    @GetMapping("/search")
    public ResponseEntity<ApiResponse<List<EmployeeResponseDTO>>> searchEmployees(
            @RequestParam(defaultValue = "") String q) {
        return ResponseEntity.ok(ApiResponse.ok("Search completed successfully", employeeService.searchEmployees(q)));
    }

    @GetMapping("/department/{department}")
    public ResponseEntity<ApiResponse<List<EmployeeResponseDTO>>> getEmployeesByDepartment(
            @PathVariable String department) {
        return ResponseEntity.ok(ApiResponse.ok("Employees fetched by department successfully",
                employeeService.getEmployeesByDepartment(department)));
    }

    @GetMapping("/stats/departments")
    public ResponseEntity<ApiResponse<List<DepartmentStatsDTO>>> getDepartmentStats() {
        return ResponseEntity.ok(ApiResponse.ok("Department statistics fetched successfully",
                employeeService.getDepartmentStats()));
    }
}
