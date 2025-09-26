package com.example.employee;

import com.example.employee.controller.EmployeeController;
import com.example.employee.model.Employee;
import com.example.employee.service.EmployeeService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(EmployeeController.class)
public class EmployeeControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private EmployeeService employeeService;

    @Autowired
    private ObjectMapper objectMapper;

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
    void getAllEmployees_ShouldReturnListOfEmployees() throws Exception {
        when(employeeService.getAllEmployees()).thenReturn(testEmployees);

        mockMvc.perform(get("/api/employees"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].firstName").value("John"))
                .andExpect(jsonPath("$[0].email").value("john.doe@example.com"))
                .andExpect(jsonPath("$[1].firstName").value("Jane"));

        verify(employeeService, times(1)).getAllEmployees();
    }

    @Test
    void getEmployeeById_WithValidId_ShouldReturnEmployee() throws Exception {
        when(employeeService.getEmployeeById(1L)).thenReturn(Optional.of(testEmployee));

        mockMvc.perform(get("/api/employees/1"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.firstName").value("John"))
                .andExpect(jsonPath("$.email").value("john.doe@example.com"));

        verify(employeeService, times(1)).getEmployeeById(1L);
    }

    @Test
    void getEmployeeById_WithInvalidId_ShouldReturnNotFound() throws Exception {
        when(employeeService.getEmployeeById(999L)).thenReturn(Optional.empty());

        mockMvc.perform(get("/api/employees/999"))
                .andExpect(status().isNotFound());

        verify(employeeService, times(1)).getEmployeeById(999L);
    }

    @Test
    void createEmployee_WithValidData_ShouldReturnCreatedEmployee() throws Exception {
        Employee newEmployee = new Employee("Alice", "Johnson", "alice.johnson@example.com", "Finance", 70000.0);
        Employee savedEmployee = new Employee("Alice", "Johnson", "alice.johnson@example.com", "Finance", 70000.0);
        savedEmployee.setId(3L);

        when(employeeService.createEmployee(any(Employee.class))).thenReturn(savedEmployee);

        mockMvc.perform(post("/api/employees")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(newEmployee)))
                .andExpect(status().isCreated())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.id").value(3))
                .andExpect(jsonPath("$.firstName").value("Alice"))
                .andExpect(jsonPath("$.email").value("alice.johnson@example.com"));

        verify(employeeService, times(1)).createEmployee(any(Employee.class));
    }

    @Test
    void createEmployee_WithDuplicateEmail_ShouldReturnBadRequest() throws Exception {
        Employee newEmployee = new Employee("John", "Smith", "john.doe@example.com", "IT", 75000.0);

        when(employeeService.createEmployee(any(Employee.class)))
                .thenThrow(new RuntimeException("Employee with email john.doe@example.com already exists"));

        mockMvc.perform(post("/api/employees")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(newEmployee)))
                .andExpect(status().isBadRequest())
                .andExpect(content().string("Employee with email john.doe@example.com already exists"));

        verify(employeeService, times(1)).createEmployee(any(Employee.class));
    }

    @Test
    void updateEmployee_WithValidData_ShouldReturnUpdatedEmployee() throws Exception {
        Employee updatedEmployee = new Employee("John", "Updated", "john.updated@example.com", "Marketing", 80000.0);
        updatedEmployee.setId(1L);

        when(employeeService.updateEmployee(eq(1L), any(Employee.class))).thenReturn(updatedEmployee);

        mockMvc.perform(put("/api/employees/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updatedEmployee)))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.lastName").value("Updated"))
                .andExpect(jsonPath("$.email").value("john.updated@example.com"))
                .andExpect(jsonPath("$.department").value("Marketing"))
                .andExpect(jsonPath("$.salary").value(80000.0));

        verify(employeeService, times(1)).updateEmployee(eq(1L), any(Employee.class));
    }

    @Test
    void deleteEmployee_WithValidId_ShouldReturnSuccessMessage() throws Exception {
        doNothing().when(employeeService).deleteEmployee(1L);

        mockMvc.perform(delete("/api/employees/1"))
                .andExpect(status().isOk())
                .andExpect(content().string("Employee deleted successfully"));

        verify(employeeService, times(1)).deleteEmployee(1L);
    }

    @Test
    void deleteEmployee_WithInvalidId_ShouldReturnNotFound() throws Exception {
        doThrow(new RuntimeException("Employee not found with id: 999"))
                .when(employeeService).deleteEmployee(999L);

        mockMvc.perform(delete("/api/employees/999"))
                .andExpect(status().isNotFound())
                .andExpect(content().string("Employee not found with id: 999"));

        verify(employeeService, times(1)).deleteEmployee(999L);
    }

    @Test
    void getEmployeesByDepartment_ShouldReturnFilteredEmployees() throws Exception {
        List<Employee> itEmployees = Arrays.asList(testEmployee);
        when(employeeService.getEmployeesByDepartment("IT")).thenReturn(itEmployees);

        mockMvc.perform(get("/api/employees/department/IT"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].department").value("IT"));

        verify(employeeService, times(1)).getEmployeesByDepartment("IT");
    }

    @Test
    void searchEmployeesByName_ShouldReturnMatchingEmployees() throws Exception {
        List<Employee> searchResults = Arrays.asList(testEmployee);
        when(employeeService.searchEmployeesByName("John")).thenReturn(searchResults);

        mockMvc.perform(get("/api/employees/search")
                        .param("name", "John"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].firstName").value("John"));

        verify(employeeService, times(1)).searchEmployeesByName("John");
    }
}
