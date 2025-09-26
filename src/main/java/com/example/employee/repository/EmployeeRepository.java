package com.example.employee.repository;

import com.example.employee.model.Employee;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface EmployeeRepository extends JpaRepository<Employee, Long> {
    
    // Find employee by email
    Optional<Employee> findByEmail(String email);
    
    // Find employees by department
    List<Employee> findByDepartment(String department);
    
    // Find employees by first name and last name
    List<Employee> findByFirstNameAndLastName(String firstName, String lastName);
    
    // Find employees with salary greater than specified amount
    List<Employee> findBySalaryGreaterThan(Double salary);
    
    // Find employees with salary between two amounts
    List<Employee> findBySalaryBetween(Double minSalary, Double maxSalary);
    
    // Custom query to find employees by department (case insensitive)
    @Query("SELECT e FROM Employee e WHERE LOWER(e.department) = LOWER(:department)")
    List<Employee> findByDepartmentIgnoreCase(@Param("department") String department);
    
    // Custom query to find employees by name pattern
    @Query("SELECT e FROM Employee e WHERE LOWER(e.firstName) LIKE LOWER(CONCAT('%', :name, '%')) OR LOWER(e.lastName) LIKE LOWER(CONCAT('%', :name, '%'))")
    List<Employee> findByNameContaining(@Param("name") String name);
    
    // Check if employee exists by email
    boolean existsByEmail(String email);
}
