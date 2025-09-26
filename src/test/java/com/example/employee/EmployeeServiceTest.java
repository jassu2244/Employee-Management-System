package com.example.employee;

import com.example.employee.model.Employee;
import com.example.employee.repository.EmployeeRepository;
import com.example.employee.service.EmployeeService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class EmployeeServiceTest {

    @Mock
    private EmployeeRepository employeeRepository;

    @InjectMocks
    private EmployeeService employeeService;

    private Employee testEmployee;
    private List<Employee> testEmployees;

    @BeforeEach
    void setUp() {
        testEmployee = new Employee("John", "Doe", "john.doe@example.com", "IT", 75000.0);
        testEmployee.setId(1L);

        Employee employee2 = new Employee("Jane", "Smith", "jane.smith@example.com", "HR", 65000.0);
        employee2.setId(2L);

        testEmployees = Arrays.asList(testEmployee, employee2);
    }

    @Test
    void getAllEmployees_ShouldReturnAllEmployees() {
        // Given
        when(employeeRepository.findAll()).thenReturn(testEmployees);

        // When
        List<Employee> result = employeeService.getAllEmployees();

        // Then
        assertEquals(2, result.size());
        assertEquals("John", result.get(0).getFirstName());
        assertEquals("Jane", result.get(1).getFirstName());
        verify(employeeRepository, times(1)).findAll();
    }

    @Test
    void getEmployeeById_WithValidId_ShouldReturnEmployee() {
        // Given
        when(employeeRepository.findById(1L)).thenReturn(Optional.of(testEmployee));

        // When
        Optional<Employee> result = employeeService.getEmployeeById(1L);

        // Then
        assertTrue(result.isPresent());
        assertEquals("John", result.get().getFirstName());
        assertEquals("john.doe@example.com", result.get().getEmail());
        verify(employeeRepository, times(1)).findById(1L);
    }

    @Test
    void getEmployeeById_WithInvalidId_ShouldReturnEmpty() {
        // Given
        when(employeeRepository.findById(999L)).thenReturn(Optional.empty());

        // When
        Optional<Employee> result = employeeService.getEmployeeById(999L);

        // Then
        assertFalse(result.isPresent());
        verify(employeeRepository, times(1)).findById(999L);
    }

    @Test
    void createEmployee_WithValidData_ShouldReturnSavedEmployee() {
        // Given
        Employee newEmployee = new Employee("Alice", "Johnson", "alice.johnson@example.com", "Finance", 70000.0);
        Employee savedEmployee = new Employee("Alice", "Johnson", "alice.johnson@example.com", "Finance", 70000.0);
        savedEmployee.setId(3L);

        when(employeeRepository.existsByEmail("alice.johnson@example.com")).thenReturn(false);
        when(employeeRepository.save(any(Employee.class))).thenReturn(savedEmployee);

        // When
        Employee result = employeeService.createEmployee(newEmployee);

        // Then
        assertNotNull(result);
        assertEquals(3L, result.getId());
        assertEquals("Alice", result.getFirstName());
        assertEquals("alice.johnson@example.com", result.getEmail());
        verify(employeeRepository, times(1)).existsByEmail("alice.johnson@example.com");
        verify(employeeRepository, times(1)).save(any(Employee.class));
    }

    @Test
    void createEmployee_WithDuplicateEmail_ShouldThrowException() {
        // Given
        Employee newEmployee = new Employee("John", "Smith", "john.doe@example.com", "IT", 75000.0);
        when(employeeRepository.existsByEmail("john.doe@example.com")).thenReturn(true);

        // When & Then
        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            employeeService.createEmployee(newEmployee);
        });

        assertEquals("Employee with email john.doe@example.com already exists", exception.getMessage());
        verify(employeeRepository, times(1)).existsByEmail("john.doe@example.com");
        verify(employeeRepository, never()).save(any(Employee.class));
    }

    @Test
    void updateEmployee_WithValidData_ShouldReturnUpdatedEmployee() {
        // Given
        Employee updatedDetails = new Employee("John", "Updated", "john.updated@example.com", "Marketing", 80000.0);
        Employee updatedEmployee = new Employee("John", "Updated", "john.updated@example.com", "Marketing", 80000.0);
        updatedEmployee.setId(1L);

        when(employeeRepository.findById(1L)).thenReturn(Optional.of(testEmployee));
        when(employeeRepository.existsByEmail("john.updated@example.com")).thenReturn(false);
        when(employeeRepository.save(any(Employee.class))).thenReturn(updatedEmployee);

        // When
        Employee result = employeeService.updateEmployee(1L, updatedDetails);

        // Then
        assertNotNull(result);
        assertEquals(1L, result.getId());
        assertEquals("Updated", result.getLastName());
        assertEquals("john.updated@example.com", result.getEmail());
        assertEquals("Marketing", result.getDepartment());
        assertEquals(80000.0, result.getSalary());
        verify(employeeRepository, times(1)).findById(1L);
        verify(employeeRepository, times(1)).save(any(Employee.class));
    }

    @Test
    void updateEmployee_WithInvalidId_ShouldThrowException() {
        // Given
        Employee updatedDetails = new Employee("John", "Updated", "john.updated@example.com", "Marketing", 80000.0);
        when(employeeRepository.findById(999L)).thenReturn(Optional.empty());

        // When & Then
        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            employeeService.updateEmployee(999L, updatedDetails);
        });

        assertEquals("Employee not found with id: 999", exception.getMessage());
        verify(employeeRepository, times(1)).findById(999L);
        verify(employeeRepository, never()).save(any(Employee.class));
    }

    @Test
    void deleteEmployee_WithValidId_ShouldDeleteEmployee() {
        // Given
        when(employeeRepository.findById(1L)).thenReturn(Optional.of(testEmployee));
        doNothing().when(employeeRepository).delete(testEmployee);

        // When
        employeeService.deleteEmployee(1L);

        // Then
        verify(employeeRepository, times(1)).findById(1L);
        verify(employeeRepository, times(1)).delete(testEmployee);
    }

    @Test
    void deleteEmployee_WithInvalidId_ShouldThrowException() {
        // Given
        when(employeeRepository.findById(999L)).thenReturn(Optional.empty());

        // When & Then
        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            employeeService.deleteEmployee(999L);
        });

        assertEquals("Employee not found with id: 999", exception.getMessage());
        verify(employeeRepository, times(1)).findById(999L);
        verify(employeeRepository, never()).delete(any(Employee.class));
    }

    @Test
    void getEmployeeByEmail_WithValidEmail_ShouldReturnEmployee() {
        // Given
        when(employeeRepository.findByEmail("john.doe@example.com")).thenReturn(Optional.of(testEmployee));

        // When
        Optional<Employee> result = employeeService.getEmployeeByEmail("john.doe@example.com");

        // Then
        assertTrue(result.isPresent());
        assertEquals("John", result.get().getFirstName());
        verify(employeeRepository, times(1)).findByEmail("john.doe@example.com");
    }

    @Test
    void getEmployeesByDepartment_ShouldReturnFilteredEmployees() {
        // Given
        List<Employee> itEmployees = Arrays.asList(testEmployee);
        when(employeeRepository.findByDepartmentIgnoreCase("IT")).thenReturn(itEmployees);

        // When
        List<Employee> result = employeeService.getEmployeesByDepartment("IT");

        // Then
        assertEquals(1, result.size());
        assertEquals("IT", result.get(0).getDepartment());
        verify(employeeRepository, times(1)).findByDepartmentIgnoreCase("IT");
    }

    @Test
    void getEmployeesBySalaryRange_ShouldReturnEmployeesInRange() {
        // Given
        when(employeeRepository.findBySalaryBetween(60000.0, 80000.0)).thenReturn(testEmployees);

        // When
        List<Employee> result = employeeService.getEmployeesBySalaryRange(60000.0, 80000.0);

        // Then
        assertEquals(2, result.size());
        verify(employeeRepository, times(1)).findBySalaryBetween(60000.0, 80000.0);
    }

    @Test
    void searchEmployeesByName_ShouldReturnMatchingEmployees() {
        // Given
        List<Employee> searchResults = Arrays.asList(testEmployee);
        when(employeeRepository.findByNameContaining("John")).thenReturn(searchResults);

        // When
        List<Employee> result = employeeService.searchEmployeesByName("John");

        // Then
        assertEquals(1, result.size());
        assertEquals("John", result.get(0).getFirstName());
        verify(employeeRepository, times(1)).findByNameContaining("John");
    }

    @Test
    void getEmployeesWithSalaryGreaterThan_ShouldReturnFilteredEmployees() {
        // Given
        List<Employee> highSalaryEmployees = Arrays.asList(testEmployee);
        when(employeeRepository.findBySalaryGreaterThan(70000.0)).thenReturn(highSalaryEmployees);

        // When
        List<Employee> result = employeeService.getEmployeesWithSalaryGreaterThan(70000.0);

        // Then
        assertEquals(1, result.size());
        assertTrue(result.get(0).getSalary() > 70000.0);
        verify(employeeRepository, times(1)).findBySalaryGreaterThan(70000.0);
    }
}
