package com.time.employeemanagement.service;

import com.time.employeemanagement.dto.DepartmentStatsDTO;
import com.time.employeemanagement.dto.EmployeeRequestDTO;
import com.time.employeemanagement.dto.EmployeeResponseDTO;
import com.time.employeemanagement.exception.DuplicateResourceException;
import com.time.employeemanagement.exception.ResourceNotFoundException;
import com.time.employeemanagement.model.Employee;
import com.time.employeemanagement.model.EmployeeStatus;
import com.time.employeemanagement.repository.EmployeeRepository;
import com.time.employeemanagement.service.impl.EmployeeServiceImpl;
import org.bson.Document;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.aggregation.Aggregation;
import org.springframework.data.mongodb.core.aggregation.AggregationResults;

import java.time.LocalDate;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.regex.Pattern;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class EmployeeServiceTest {

    @Mock
    private EmployeeRepository employeeRepository;

    @Mock
    private MongoTemplate mongoTemplate;

    @InjectMocks
    private EmployeeServiceImpl employeeService;

    private Employee sampleEmployee;
    private EmployeeRequestDTO sampleRequest;

    @BeforeEach
    void setUp() {
        sampleEmployee = new Employee("1", "EMP001", "Arjun", "Mehta", "arjun.mehta@timefsd.com", "+91-9000000001",
                "Engineering", "Senior Developer", 1200000.0, LocalDate.of(2021, 6, 14), EmployeeStatus.ACTIVE);
        sampleRequest = new EmployeeRequestDTO("emp001", "Arjun", "Mehta", "Arjun.Mehta@timefsd.com",
                "+91-9000000001", "Engineering", "Senior Developer", 1200000.0, LocalDate.of(2021, 6, 14), null);
    }

    @Test
    void createEmployee_success_normalizesCodeAndEmail() {
        when(employeeRepository.existsByEmployeeCode("EMP001")).thenReturn(false);
        when(employeeRepository.existsByEmail("arjun.mehta@timefsd.com")).thenReturn(false);
        when(employeeRepository.save(any(Employee.class))).thenAnswer(inv -> inv.getArgument(0));

        EmployeeResponseDTO response = employeeService.createEmployee(sampleRequest);

        assertEquals("EMP001", response.getEmployeeCode());
        assertEquals("arjun.mehta@timefsd.com", response.getEmail());
        assertEquals(EmployeeStatus.ACTIVE, response.getStatus());
        assertNotNull(response.getCreatedAt());
        verify(employeeRepository, times(1)).save(any(Employee.class));
    }

    @Test
    void createEmployee_duplicateCode_throwsException() {
        when(employeeRepository.existsByEmployeeCode("EMP001")).thenReturn(true);

        assertThrows(DuplicateResourceException.class, () -> employeeService.createEmployee(sampleRequest));
        verify(employeeRepository, never()).save(any(Employee.class));
    }

    @Test
    void createEmployee_duplicateEmail_throwsException() {
        when(employeeRepository.existsByEmployeeCode("EMP001")).thenReturn(false);
        when(employeeRepository.existsByEmail("arjun.mehta@timefsd.com")).thenReturn(true);

        assertThrows(DuplicateResourceException.class, () -> employeeService.createEmployee(sampleRequest));
        verify(employeeRepository, never()).save(any(Employee.class));
    }

    @Test
    void getEmployeeById_notFound_throwsException() {
        when(employeeRepository.findById("99")).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> employeeService.getEmployeeById("99"));
    }

    @Test
    void updateEmployee_changesFields() {
        when(employeeRepository.findById("1")).thenReturn(Optional.of(sampleEmployee));
        when(employeeRepository.save(any(Employee.class))).thenAnswer(inv -> inv.getArgument(0));
        sampleRequest.setDesignation("Tech Lead");

        EmployeeResponseDTO response = employeeService.updateEmployee("1", sampleRequest);

        assertEquals("Tech Lead", response.getDesignation());
        assertNotNull(response.getUpdatedAt());
    }

    @Test
    void updateEmployeeStatus_setsStatus() {
        when(employeeRepository.findById("1")).thenReturn(Optional.of(sampleEmployee));
        when(employeeRepository.save(any(Employee.class))).thenAnswer(inv -> inv.getArgument(0));

        EmployeeResponseDTO response = employeeService.updateEmployeeStatus("1", EmployeeStatus.ON_LEAVE);

        assertEquals(EmployeeStatus.ON_LEAVE, response.getStatus());
    }

    @Test
    void deleteEmployee_success() {
        when(employeeRepository.findById("1")).thenReturn(Optional.of(sampleEmployee));

        employeeService.deleteEmployee("1");

        verify(employeeRepository, times(1)).delete(sampleEmployee);
    }

    @Test
    void searchEmployees_quotesUserInputAsLiteral() {
        when(employeeRepository.search(Pattern.quote("a.b"))).thenReturn(Collections.singletonList(sampleEmployee));

        List<EmployeeResponseDTO> result = employeeService.searchEmployees(" a.b ");

        assertEquals(1, result.size());
        verify(employeeRepository).search(Pattern.quote("a.b"));
    }

    @Test
    void getDepartmentStats_returnsAggregationResults() {
        DepartmentStatsDTO stats = new DepartmentStatsDTO("Engineering", 2, 1000000.0, 2000000.0);
        AggregationResults<DepartmentStatsDTO> results =
                new AggregationResults<>(Collections.singletonList(stats), new Document());
        when(mongoTemplate.aggregate(any(Aggregation.class), eq("employees"), eq(DepartmentStatsDTO.class)))
                .thenReturn(results);

        List<DepartmentStatsDTO> result = employeeService.getDepartmentStats();

        assertEquals(1, result.size());
        assertEquals("Engineering", result.get(0).getDepartment());
        assertEquals(2, result.get(0).getEmployeeCount());
    }
}
