package com.time.employeemanagement.config;

import com.time.employeemanagement.model.Employee;
import com.time.employeemanagement.model.EmployeeStatus;
import com.time.employeemanagement.repository.EmployeeRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Seeds sample employees into MongoDB when the collection is empty.
 */
@Configuration
public class DataInitializer {

    @Bean
    public CommandLineRunner seedEmployees(EmployeeRepository repository) {
        return args -> {
            if (repository.count() == 0) {
                save(repository, "EMP001", "Arjun", "Mehta", "arjun.mehta@timefsd.com", "+91-9000000001",
                        "Engineering", "Senior Developer", 1200000.0, LocalDate.of(2021, 6, 14), EmployeeStatus.ACTIVE);
                save(repository, "EMP002", "Divya", "Nair", "divya.nair@timefsd.com", "+91-9000000002",
                        "Engineering", "QA Engineer", 800000.0, LocalDate.of(2022, 2, 1), EmployeeStatus.ACTIVE);
                save(repository, "EMP003", "Karthik", "Rao", "karthik.rao@timefsd.com", "+91-9000000003",
                        "Human Resources", "HR Manager", 950000.0, LocalDate.of(2020, 9, 21), EmployeeStatus.ACTIVE);
                save(repository, "EMP004", "Meena", "Iyer", "meena.iyer@timefsd.com", "+91-9000000004",
                        "Finance", "Accountant", 700000.0, LocalDate.of(2023, 1, 9), EmployeeStatus.ON_LEAVE);
                save(repository, "EMP005", "Ravi", "Kumar", "ravi.kumar@timefsd.com", "+91-9000000005",
                        "Finance", "Finance Lead", 1400000.0, LocalDate.of(2019, 4, 3), EmployeeStatus.ACTIVE);
            }
        };
    }

    private void save(EmployeeRepository repository, String code, String first, String last, String email,
                      String phone, String department, String designation, Double salary, LocalDate joined,
                      EmployeeStatus status) {
        Employee employee = new Employee(null, code, first, last, email, phone, department, designation, salary,
                joined, status);
        LocalDateTime now = LocalDateTime.now();
        employee.setCreatedAt(now);
        employee.setUpdatedAt(now);
        repository.save(employee);
    }
}
