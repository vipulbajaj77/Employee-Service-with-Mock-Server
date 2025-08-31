package com.reliaquest.api.controller;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.reliaquest.api.model.CreateEmployeeInput;
import com.reliaquest.api.model.Employee;
import com.reliaquest.api.service.EmployeeService;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import com.fasterxml.jackson.databind.ObjectMapper;

@WebMvcTest(EmployeeController.class)
public class EmployeeControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private EmployeeService employeeService;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void getAllEmployees_ShouldReturnEmployees() throws Exception {
        // Given
        List<Employee> employees = Arrays.asList(
                Employee.builder()
                        .id(UUID.randomUUID())
                        .name("Vipul Bajaj")
                        .salary(50000)
                        .age(26)
                        .title("Software Engineer")
                        .email("vipul.bajaj@company.com")
                        .build(),
                Employee.builder()
                        .id(UUID.randomUUID())
                        .name("Test Name")
                        .salary(60000)
                        .age(28)
                        .title("Senior Developer")
                        .email("test.name@company.com")
                        .build());

        when(employeeService.getAllEmployees()).thenReturn(employees);

        // When & Then
        mockMvc.perform(get("/api/v1/employee").contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$[0].employee_name").value("Vipul Bajaj"))
                .andExpect(jsonPath("$[0].employee_salary").value(50000))
                .andExpect(jsonPath("$[1].employee_name").value("Test Name"))
                .andExpect(jsonPath("$[1].employee_salary").value(60000));
    }
    @Test
    void getAllEmployees_WhenNoEmployees_ShouldReturnNotFoundError() throws Exception {
        // Given
        when(employeeService.getAllEmployees()).thenThrow(new RuntimeException("Employee List is Empty"));

        // When & Then
        mockMvc.perform(get("/api/v1/employee").contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isNotFound());
    }

    @Test
    void getAllEmployees_WhenException_ShouldReturnInternalError() throws Exception {
        when(employeeService.getAllEmployees()).thenThrow(new RuntimeException("Service error"));

        // When & Then
        mockMvc.perform(get("/api/v1/employee").contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isInternalServerError());
    }


    @Test
    void getEmployeesByNameSearch_ShouldReturnMatchingEmployees() throws Exception {
        // Given
        String searchString = "test";
        List<Employee> employees = Arrays.asList(
                Employee.builder()
                        .id(UUID.randomUUID())
                        .name("Test1 Name")
                        .salary(50000)
                        .age(26)
                        .title("Software Engineer")
                        .email("test1name@company.com")
                        .build(),
                Employee.builder()
                        .id(UUID.randomUUID())
                        .name("Test2 Name")
                        .salary(60000)
                        .age(28)
                        .title("Senior Developer")
                        .email("test2name@company.com")
                        .build());

        when(employeeService.getEmployeesByNameSearch(searchString)).thenReturn(employees);

        // When & Then
        mockMvc.perform(get("/api/v1/employee/search/{searchString}", searchString)
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$").value(org.hamcrest.Matchers.hasSize(2)))
                .andExpect(jsonPath("$[0].employee_name").value("Test1 Name"))
                .andExpect(jsonPath("$[1].employee_name").value("Test2 Name"));
    }

    @Test
    void getEmployeesByNameSearch_WhenNoMatches_ShouldReturnNotFoundError() throws Exception {
        // Given
        String searchString = "nonexistent";
        // Given
        when(employeeService.getEmployeesByNameSearch(searchString)).thenThrow(new RuntimeException("Employee Not Found"));

        // When & Then
        mockMvc.perform(get("/api/v1/employee/search/{searchString}", searchString)
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isNotFound());
    }
    @Test
    void getEmployeesByNameSearch_WhenServiceThrowsException_ShouldReturnInternalServerError() throws Exception {
        // Given
        String searchString = "john";
        when(employeeService.getEmployeesByNameSearch(searchString)).thenThrow(new RuntimeException("Service error"));

        // When & Then
        mockMvc.perform(get("/api/v1/employee/search/{searchString}", searchString)
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isInternalServerError());
    }

    @Test
    void getEmployeeById_ShouldReturnEmployee() throws Exception {
        // Given
        UUID employeeId = UUID.randomUUID();
        Employee employee = Employee.builder()
                .id(employeeId)
                .name("Vipul Bajaj")
                .salary(120000)
                .age(26)
                .title("Software Engineer")
                .email("vipulbajaj@company.com")
                .build();

        when(employeeService.getEmployeeById(employeeId.toString())).thenReturn(employee);

        // When & Then
        mockMvc.perform(get("/api/v1/employee/{id}", employeeId).contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.id").value(employeeId.toString()))
                .andExpect(jsonPath("$.employee_name").value("Vipul Bajaj"))
                .andExpect(jsonPath("$.employee_salary").value(120000))
                .andExpect(jsonPath("$.employee_age").value(26))
                .andExpect(jsonPath("$.employee_title").value("Software Engineer"))
                .andExpect(jsonPath("$.employee_email").value("vipulbajaj@company.com"));
    }

    @Test
    void getEmployeeById_WhenEmployeeNotFound_ShouldReturnNotFound() throws Exception {
        // Given
        UUID employeeId = UUID.randomUUID();
        when(employeeService.getEmployeeById(employeeId.toString()))
                .thenThrow(new RuntimeException("Employee Not Found"));

        // When & Then
        mockMvc.perform(get("/api/v1/employee/{id}", employeeId).contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isNotFound());
    }

    @Test
    void getEmployeeById_WhenInvalidUUID_ShouldReturnBadRequest() throws Exception {
        // Given
        String invalidId = "invalid-uuid";
        when(employeeService.getEmployeeById(invalidId))
                .thenThrow(new IllegalArgumentException("Invalid employee ID format"));

        // When & Then
        mockMvc.perform(get("/api/v1/employee/{id}", invalidId).contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isBadRequest());
    }

    @Test
    void getHighestSalaryOfEmployees_ShouldReturnHighestSalary() throws Exception {
        // Given
        Integer highestSalary = 200000;
        when(employeeService.getHighestSalaryOfEmployees()).thenReturn(highestSalary);

        // When & Then
        mockMvc.perform(get("/api/v1/employee/highestSalary").contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(content().string("200000"));
    }

    @Test
    void getHighestSalaryOfEmployees_WhenNoEmployees_ShouldReturnZero() throws Exception {
        // Given
        when(employeeService.getHighestSalaryOfEmployees()).thenReturn(0);

        // When & Then
        mockMvc.perform(get("/api/v1/employee/highestSalary").contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(content().string("0"));
    }

    @Test
    void getHighestSalaryOfEmployees_WhenServiceThrowsException_ShouldReturnInternalServerError() throws Exception {
        // Given
        when(employeeService.getHighestSalaryOfEmployees()).thenThrow(new RuntimeException("Service error"));

        // When & Then
        mockMvc.perform(get("/api/v1/employee/highestSalary").contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isInternalServerError());
    }

    @Test
    void getTopTenHighestEarningEmployeeNames_ShouldReturnTopEarningNames() throws Exception {
        // Given
        List<String> topEarningNames = Arrays.asList("Test 1", "Test 2", "Test 3", "Test 4");
        when(employeeService.getTopTenHighestEarningEmployeeNames()).thenReturn(topEarningNames);

        // When & Then
        mockMvc.perform(get("/api/v1/employee/topTenHighestEarningEmployeeNames")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$").value(org.hamcrest.Matchers.hasSize(4)))
                .andExpect(jsonPath("$[0]").value("Test 1"))
                .andExpect(jsonPath("$[1]").value("Test 2"))
                .andExpect(jsonPath("$[2]").value("Test 3"))
                .andExpect(jsonPath("$[3]").value("Test 4"));
    }

    @Test
    void getTopTenHighestEarningEmployeeNames_WhenNoEmployees_ShouldReturnNotFoundError() throws Exception {
        when(employeeService.getTopTenHighestEarningEmployeeNames()).thenThrow(new RuntimeException("Employee List is Empty"));

        // When & Then
        mockMvc.perform(get("/api/v1/employee/topTenHighestEarningEmployeeNames")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isNotFound());
    }

    @Test
    void getTopTenHighestEarningEmployeeNames_WhenServiceThrowsException_ShouldReturnInternalServerError()
            throws Exception {
        // Given
        when(employeeService.getTopTenHighestEarningEmployeeNames()).thenThrow(new RuntimeException("Service error"));

        // When & Then
        mockMvc.perform(get("/api/v1/employee/topTenHighestEarningEmployeeNames")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isInternalServerError());
    }

    @Test
    void createEmployee_ShouldReturnCreatedEmployee() throws Exception {
        // Given
        CreateEmployeeInput input = CreateEmployeeInput.builder()
                .name("Vipul Bajaj")
                .salary(50000)
                .age(26)
                .title("Software Engineer")
                .build();

        UUID employeeId = UUID.randomUUID();
        Employee createdEmployee = Employee.builder()
                .id(employeeId)
                .name("Vipul Bajaj")
                .salary(50000)
                .age(26)
                .title("Software Engineer")
                .email("vipulbajaj@company.com")
                .build();

        when(employeeService.createEmployee(input)).thenReturn(createdEmployee);

        // When & Then
        mockMvc.perform(post("/api/v1/employee")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(input)))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.id").value(employeeId.toString()))
                .andExpect(jsonPath("$.employee_name").value("Vipul Bajaj"))
                .andExpect(jsonPath("$.employee_salary").value(50000))
                .andExpect(jsonPath("$.employee_age").value(26))
                .andExpect(jsonPath("$.employee_title").value("Software Engineer"))
                .andExpect(jsonPath("$.employee_email").value("vipulbajaj@company.com"));
    }

    @Test
    void createEmployee_WhenInvalidInput_ShouldReturnBadRequest() throws Exception {
        // Given - Missing required fields
        CreateEmployeeInput input = CreateEmployeeInput.builder()
                .name("") // Empty name should fail validation
                .salary(50000)
                .age(30)
                .title("Software Engineer")
                .build();

        when(employeeService.createEmployee(input)).thenThrow(new RuntimeException("Invalid Input Request"));
        // When & Then
        mockMvc.perform(post("/api/v1/employee")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(input)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void createEmployee_WhenInvalidSalary_ShouldReturnBadRequest() throws Exception {
        // Given - Negative salary
        CreateEmployeeInput input = CreateEmployeeInput.builder()
                .name("Vipul Bajaj")
                .salary(-1000) // Negative salary should fail validation
                .age(30)
                .title("Software Engineer")
                .build();

        when(employeeService.createEmployee(input)).thenThrow(new RuntimeException("Invalid Input Request"));
        // When & Then
        mockMvc.perform(post("/api/v1/employee")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(input)))
                .andExpect(status().isBadRequest());
    }


    @Test
    void createEmployee_WhenInvalidAge_ShouldReturnBadRequest() throws Exception {
        // Given - Age below minimum
        CreateEmployeeInput input = CreateEmployeeInput.builder()
                .name("Vipul Bajaj")
                .salary(50000)
                .age(13) // Below minimum age of 16
                .title("Software Engineer")
                .build();

        when(employeeService.createEmployee(input)).thenThrow(new RuntimeException("Invalid Input Request"));
        // When & Then
        mockMvc.perform(post("/api/v1/employee")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(input)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void createEmployee_WhenServiceThrowsException_ShouldReturnInternalServerError() throws Exception {
        // Given
        CreateEmployeeInput input = CreateEmployeeInput.builder()
                .name("Vipul Bajaj")
                .salary(50000)
                .age(26)
                .title("Software Engineer")
                .build();

        when(employeeService.createEmployee(input)).thenThrow(new RuntimeException("Service error"));

        // When & Then
        mockMvc.perform(post("/api/v1/employee")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(input)))
                .andExpect(status().isInternalServerError());
    }

    @Test
    void deleteEmployeeById_ShouldReturnDeletedEmployeeName() throws Exception {
        // Given
        UUID employeeId = UUID.randomUUID();
        String deletedEmployeeName = "Vipul Bajaj";
        when(employeeService.deleteEmployeeById(employeeId.toString())).thenReturn(deletedEmployeeName);

        // When & Then
        mockMvc.perform(delete("/api/v1/employee/{id}", employeeId).contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.TEXT_PLAIN_VALUE + ";charset=UTF-8"))
                .andExpect(content().string(deletedEmployeeName));
    }

    @Test
    void deleteEmployeeById_WhenEmployeeNotFound_ShouldReturnNotFound() throws Exception {
        // Given
        UUID employeeId = UUID.randomUUID();
        when(employeeService.deleteEmployeeById(employeeId.toString()))
                .thenThrow(new RuntimeException("Employee Not Found"));

        // When & Then
        mockMvc.perform(delete("/api/v1/employee/{id}", employeeId).contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isNotFound());
    }

    @Test
    void deleteEmployeeById_WhenInvalidUUID_ShouldReturnBadRequest() throws Exception {
        // Given
        String invalidId = "invalid-uuid";
        when(employeeService.deleteEmployeeById(invalidId))
                .thenThrow(new IllegalArgumentException("Invalid Employee ID Format"));

        // When & Then
        mockMvc.perform(delete("/api/v1/employee/{id}", invalidId).contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isBadRequest());
    }

    @Test
    void deleteEmployeeById_WhenServiceThrowsException_ShouldReturnInternalServerError() throws Exception {
        // Given
        UUID employeeId = UUID.randomUUID();
        when(employeeService.deleteEmployeeById(employeeId.toString()))
                .thenThrow(new RuntimeException("Service error"));

        // When & Then
        mockMvc.perform(delete("/api/v1/employee/{id}", employeeId).contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isInternalServerError());
    }
}
