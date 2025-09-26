package com.example.employee;

import com.example.employee.model.Employee;
import com.example.employee.repository.EmployeeRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.test.annotation.Rollback;
import org.springframework.test.context.TestPropertySource;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
@TestPropertySource(locations = "classpath:application-test.properties")
@Transactional
@Rollback
public class EmployeeRepositoryTest {

    @Autowired
    private TestEntityManager entityManager;

    @Autowired
    private EmployeeRepository employeeRepository;

    private Employee employee1;
    private Employee employee2;
    private Employee employee3;

    @BeforeEach
    void setUp() {
        // Clear any existing data
        employeeRepository.deleteAll();
        entityManager.flush();
        
        employee1 = new Employee("John", "Doe", "john.doe@example.com", "IT", 75000.0);
        employee2 = new Employee("Jane", "Smith", "jane.smith@example.com", "HR", 65000.0);
        employee3 = new Employee("Bob", "Johnson", "bob.johnson@example.com", "IT", 80000.0);

        entityManager.persistAndFlush(employee1);
        entityManager.persistAndFlush(employee2);
        entityManager.persistAndFlush(employee3);
    }

    @Test
    void findByEmail_WithValidEmail_ShouldReturnEmployee() {
        // When
        Optional<Employee> result = employeeRepository.findByEmail("john.doe@example.com");

        // Then
        assertTrue(result.isPresent());
        assertEquals("John", result.get().getFirstName());
        assertEquals("Doe", result.get().getLastName());
    }

    @Test
    void findByEmail_WithInvalidEmail_ShouldReturnEmpty() {
        // When
        Optional<Employee> result = employeeRepository.findByEmail("nonexistent@example.com");

        // Then
        assertFalse(result.isPresent());
    }

    @Test
    void findByDepartment_ShouldReturnEmployeesInDepartment() {
        // When
        List<Employee> result = employeeRepository.findByDepartment("IT");

        // Then
        assertEquals(2, result.size());
        assertTrue(result.stream().allMatch(emp -> "IT".equals(emp.getDepartment())));
        assertTrue(result.stream().anyMatch(emp -> "John".equals(emp.getFirstName())));
        assertTrue(result.stream().anyMatch(emp -> "Bob".equals(emp.getFirstName())));
    }

    @Test
    void findByDepartment_WithNonexistentDepartment_ShouldReturnEmptyList() {
        // When
        List<Employee> result = employeeRepository.findByDepartment("Finance");

        // Then
        assertTrue(result.isEmpty());
    }

    @Test
    void findByFirstNameAndLastName_ShouldReturnMatchingEmployee() {
        // When
        List<Employee> result = employeeRepository.findByFirstNameAndLastName("John", "Doe");

        // Then
        assertEquals(1, result.size());
        assertEquals("john.doe@example.com", result.get(0).getEmail());
    }

    @Test
    void findBySalaryGreaterThan_ShouldReturnHighEarningEmployees() {
        // When
        List<Employee> result = employeeRepository.findBySalaryGreaterThan(70000.0);

        // Then
        assertEquals(2, result.size());
        assertTrue(result.stream().allMatch(emp -> emp.getSalary() > 70000.0));
        assertTrue(result.stream().anyMatch(emp -> "John".equals(emp.getFirstName())));
        assertTrue(result.stream().anyMatch(emp -> "Bob".equals(emp.getFirstName())));
    }

    @Test
    void findBySalaryBetween_ShouldReturnEmployeesInSalaryRange() {
        // When
        List<Employee> result = employeeRepository.findBySalaryBetween(70000.0, 78000.0);

        // Then
        assertEquals(1, result.size());
        assertEquals("John", result.get(0).getFirstName());
        assertTrue(result.get(0).getSalary() >= 70000.0 && result.get(0).getSalary() <= 78000.0);
    }

    @Test
    void findByDepartmentIgnoreCase_ShouldReturnEmployeesRegardlessOfCase() {
        // When
        List<Employee> result = employeeRepository.findByDepartmentIgnoreCase("it");

        // Then
        assertEquals(2, result.size());
        assertTrue(result.stream().allMatch(emp -> "IT".equalsIgnoreCase(emp.getDepartment())));
    }

    @Test
    void findByNameContaining_ShouldReturnEmployeesWithMatchingNames() {
        // When
        List<Employee> result = employeeRepository.findByNameContaining("jo");

        // Then
        assertEquals(2, result.size());
        assertTrue(result.stream().anyMatch(emp -> "John".equals(emp.getFirstName())));
        assertTrue(result.stream().anyMatch(emp -> "Johnson".equals(emp.getLastName())));
    }

    @Test
    void existsByEmail_WithExistingEmail_ShouldReturnTrue() {
        // When
        boolean result = employeeRepository.existsByEmail("john.doe@example.com");

        // Then
        assertTrue(result);
    }

    @Test
    void existsByEmail_WithNonexistentEmail_ShouldReturnFalse() {
        // When
        boolean result = employeeRepository.existsByEmail("nonexistent@example.com");

        // Then
        assertFalse(result);
    }

    @Test
    void save_ShouldPersistEmployee() {
        // Given
        Employee newEmployee = new Employee("Alice", "Brown", "alice.brown@example.com", "Finance", 72000.0);

        // When
        Employee savedEmployee = employeeRepository.save(newEmployee);

        // Then
        assertNotNull(savedEmployee.getId());
        assertEquals("Alice", savedEmployee.getFirstName());
        assertEquals("alice.brown@example.com", savedEmployee.getEmail());

        // Verify it's actually persisted
        Optional<Employee> foundEmployee = employeeRepository.findById(savedEmployee.getId());
        assertTrue(foundEmployee.isPresent());
        assertEquals("Alice", foundEmployee.get().getFirstName());
    }

    @Test
    void delete_ShouldRemoveEmployee() {
        // Given
        Long employeeId = employee1.getId();
        assertTrue(employeeRepository.findById(employeeId).isPresent());

        // When
        employeeRepository.delete(employee1);

        // Then
        assertFalse(employeeRepository.findById(employeeId).isPresent());
    }

    @Test
    void findAll_ShouldReturnAllEmployees() {
        // When
        List<Employee> result = employeeRepository.findAll();

        // Then
        assertEquals(3, result.size());
    }

    @Test
    void count_ShouldReturnCorrectNumber() {
        // When
        long count = employeeRepository.count();

        // Then
        assertEquals(3, count);
    }
}
