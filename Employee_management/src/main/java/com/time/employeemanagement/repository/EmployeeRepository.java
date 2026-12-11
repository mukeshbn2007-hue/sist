package com.time.employeemanagement.repository;

import com.time.employeemanagement.model.Employee;
import com.time.employeemanagement.model.EmployeeStatus;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Spring Data MongoDB repository for {@link Employee} documents.
 */
@Repository
public interface EmployeeRepository extends MongoRepository<Employee, String> {

    boolean existsByEmployeeCode(String employeeCode);

    boolean existsByEmail(String email);

    List<Employee> findByDepartmentIgnoreCase(String department);

    List<Employee> findByStatus(EmployeeStatus status);

    /**
     * Case-insensitive "contains" search across name, e-mail, code and department.
     * The argument must already be a (quoted) regular expression.
     */
    @Query("{ $or: [ { firstName: { $regex: ?0, $options: 'i' } }, { lastName: { $regex: ?0, $options: 'i' } }, "
            + "{ email: { $regex: ?0, $options: 'i' } }, { employeeCode: { $regex: ?0, $options: 'i' } }, "
            + "{ department: { $regex: ?0, $options: 'i' } } ] }")
    List<Employee> search(String regex);
}
