package com.time.employeemanagement.service.impl;

import com.time.employeemanagement.dto.DepartmentStatsDTO;
import com.time.employeemanagement.dto.EmployeeRequestDTO;
import com.time.employeemanagement.dto.EmployeeResponseDTO;
import com.time.employeemanagement.exception.DuplicateResourceException;
import com.time.employeemanagement.exception.ResourceNotFoundException;
import com.time.employeemanagement.model.Employee;
import com.time.employeemanagement.model.EmployeeStatus;
import com.time.employeemanagement.repository.EmployeeRepository;
import com.time.employeemanagement.service.EmployeeService;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.aggregation.Aggregation;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

/**
 * Default implementation of {@link EmployeeService}.
 */
@Service
public class EmployeeServiceImpl implements EmployeeService {

    private final EmployeeRepository employeeRepository;
    private final MongoTemplate mongoTemplate;

    public EmployeeServiceImpl(EmployeeRepository employeeRepository, MongoTemplate mongoTemplate) {
        this.employeeRepository = employeeRepository;
        this.mongoTemplate = mongoTemplate;
    }

    @Override
    public EmployeeResponseDTO createEmployee(EmployeeRequestDTO request) {
        String code = normalizeCode(request.getEmployeeCode());
        String email = normalizeEmail(request.getEmail());
        if (employeeRepository.existsByEmployeeCode(code)) {
            throw new DuplicateResourceException("Employee code already exists: " + code);
        }
        if (employeeRepository.existsByEmail(email)) {
            throw new DuplicateResourceException("Email already exists: " + email);
        }

        Employee employee = new Employee();
        applyRequestToEntity(request, employee, true);
        return toResponseDTO(employeeRepository.save(employee));
    }

    @Override
    public List<EmployeeResponseDTO> getAllEmployees() {
        return employeeRepository.findAll().stream().map(this::toResponseDTO).collect(Collectors.toList());
    }

    @Override
    public EmployeeResponseDTO getEmployeeById(String id) {
        return toResponseDTO(findEmployeeOrThrow(id));
    }

    @Override
    public EmployeeResponseDTO updateEmployee(String id, EmployeeRequestDTO request) {
        Employee existing = findEmployeeOrThrow(id);
        String code = normalizeCode(request.getEmployeeCode());
        String email = normalizeEmail(request.getEmail());

        if (!existing.getEmployeeCode().equals(code) && employeeRepository.existsByEmployeeCode(code)) {
            throw new DuplicateResourceException("Employee code already exists: " + code);
        }
        if (!existing.getEmail().equals(email) && employeeRepository.existsByEmail(email)) {
            throw new DuplicateResourceException("Email already exists: " + email);
        }

        applyRequestToEntity(request, existing, false);
        return toResponseDTO(employeeRepository.save(existing));
    }

    @Override
    public void deleteEmployee(String id) {
        employeeRepository.delete(findEmployeeOrThrow(id));
    }

    @Override
    public EmployeeResponseDTO updateEmployeeStatus(String id, EmployeeStatus status) {
        Employee existing = findEmployeeOrThrow(id);
        existing.setStatus(status);
        existing.setUpdatedAt(LocalDateTime.now());
        return toResponseDTO(employeeRepository.save(existing));
    }

    @Override
    public List<EmployeeResponseDTO> searchEmployees(String query) {
        String term = query == null ? "" : query.trim();
        // Pattern.quote makes the user's text a literal, so characters such as "." or "(" are not regex syntax.
        return employeeRepository.search(Pattern.quote(term)).stream()
                .map(this::toResponseDTO)
                .collect(Collectors.toList());
    }

    @Override
    public List<EmployeeResponseDTO> getEmployeesByDepartment(String department) {
        return employeeRepository.findByDepartmentIgnoreCase(department.trim()).stream()
                .map(this::toResponseDTO)
                .collect(Collectors.toList());
    }

    @Override
    public List<DepartmentStatsDTO> getDepartmentStats() {
        Aggregation aggregation = Aggregation.newAggregation(
                Aggregation.group("department")
                        .count().as("employeeCount")
                        .avg("salary").as("averageSalary")
                        .sum("salary").as("totalSalary"),
                Aggregation.project("employeeCount", "averageSalary", "totalSalary")
                        .and("department").previousOperation(),
                Aggregation.sort(Sort.Direction.ASC, "department"));
        return mongoTemplate.aggregate(aggregation, "employees", DepartmentStatsDTO.class).getMappedResults();
    }

    private Employee findEmployeeOrThrow(String id) {
        return employeeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Employee not found with id: " + id));
    }

    private String normalizeCode(String code) {
        return code.trim().toUpperCase();
    }

    private String normalizeEmail(String email) {
        return email.trim().toLowerCase();
    }

    private void applyRequestToEntity(EmployeeRequestDTO request, Employee employee, boolean isCreate) {
        LocalDateTime now = LocalDateTime.now();
        employee.setEmployeeCode(normalizeCode(request.getEmployeeCode()));
        employee.setFirstName(request.getFirstName().trim());
        employee.setLastName(request.getLastName().trim());
        employee.setEmail(normalizeEmail(request.getEmail()));
        employee.setPhone(request.getPhone() != null ? request.getPhone().trim() : null);
        employee.setDepartment(request.getDepartment().trim());
        employee.setDesignation(request.getDesignation().trim());
        employee.setSalary(request.getSalary());
        employee.setDateOfJoining(request.getDateOfJoining());
        if (request.getStatus() != null) {
            employee.setStatus(request.getStatus());
        } else if (isCreate) {
            employee.setStatus(EmployeeStatus.ACTIVE);
        }
        if (isCreate) {
            employee.setCreatedAt(now);
        }
        employee.setUpdatedAt(now);
    }

    private EmployeeResponseDTO toResponseDTO(Employee e) {
        return new EmployeeResponseDTO(e.getId(), e.getEmployeeCode(), e.getFirstName(), e.getLastName(),
                e.getEmail(), e.getPhone(), e.getDepartment(), e.getDesignation(), e.getSalary(),
                e.getDateOfJoining(), e.getStatus(), e.getCreatedAt(), e.getUpdatedAt());
    }
}
