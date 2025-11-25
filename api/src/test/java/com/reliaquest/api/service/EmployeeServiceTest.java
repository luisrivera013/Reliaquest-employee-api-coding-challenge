package com.reliaquest.api.service;

import com.reliaquest.api.exception.EmployeeException;
import com.reliaquest.api.model.Employee;
import com.reliaquest.api.model.ResponseWrapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestTemplate;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

class EmployeeServiceTest {

    @Mock
    private RestTemplate restTemplate;

    @InjectMocks
    private EmployeeService employeeService;

    private Employee employee1;
    private Employee employee2;
    private ResponseWrapper mockResponse;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);

         employee1 = Employee.builder()
                .id(UUID.randomUUID())
                .employeeName("John Doe")
                .employeeSalary(50000)
                .employeeAge(30)
                .employeeTitle("Developer")
                .employeeEmail("john.doe@example.com")
                .build();

        employee2 = Employee.builder()
                .id(UUID.randomUUID())
                .employeeName("Jane Smith")
                .employeeSalary(60000)
                .employeeAge(35)
                .employeeTitle("Senior Developer")
                .employeeEmail("jane.smith@example.com")
                .build();

        mockResponse = new ResponseWrapper();
        mockResponse.setData(Arrays.asList(employee1, employee2));
        mockResponse.setStatus("Successfully processed request.");
    }

    @Test
    void testGetAllEmployees_Success() {
        when(restTemplate.exchange(
                anyString(),
                eq(HttpMethod.GET),
                isNull(),
                any(ParameterizedTypeReference.class)
        )).thenReturn(ResponseEntity.ok(mockResponse));

        List<Employee> employees = employeeService.getAllEmployees();

        assertNotNull(employees);
        assertEquals(2, employees.size());
        assertEquals("John Doe", employees.get(0).getEmployeeName());
        assertEquals("Jane Smith", employees.get(1).getEmployeeName());

        verify(restTemplate, times(1)).exchange(anyString(), eq(HttpMethod.GET), isNull(), any(ParameterizedTypeReference.class));
    }

    @Test
    void testGetEmployeeById_Success() {
        mockResponse.setData(Collections.singletonList(employee1));
        when(restTemplate.exchange(
                anyString(),
                eq(HttpMethod.GET),
                isNull(),
                any(ParameterizedTypeReference.class)
        )).thenReturn(ResponseEntity.ok(mockResponse));

        Employee employee = employeeService.getEmployeeById(employee1.getId().toString());

        assertNotNull(employee);
        assertEquals("John Doe", employee.getEmployeeName());
        assertEquals(50000, employee.getEmployeeSalary());

        verify(restTemplate, times(1)).exchange(anyString(), eq(HttpMethod.GET), isNull(), any(ParameterizedTypeReference.class));
    }

    @Test
    void testGetEmployeesByNameSearch_Success() {
        when(restTemplate.exchange(
                anyString(),
                eq(HttpMethod.GET),
                isNull(),
                any(ParameterizedTypeReference.class)
        )).thenReturn(ResponseEntity.ok(mockResponse));

        List<Employee> employees = employeeService.getEmployeesByNameSearch("Jane");

        assertNotNull(employees);
        assertEquals(1, employees.size());
        assertEquals("Jane Smith", employees.get(0).getEmployeeName());

        verify(restTemplate, times(1)).exchange(anyString(), eq(HttpMethod.GET), isNull(), any(ParameterizedTypeReference.class));
    }

    @Test
    void testCreateEmployee_Success() {
        mockResponse.setData(Collections.singletonList(employee1));

        when(restTemplate.exchange(
                anyString(),
                eq(HttpMethod.POST),
                any(),
                any(ParameterizedTypeReference.class)
        )).thenReturn(ResponseEntity.ok(mockResponse));

        Employee createdEmployee = employeeService.createEmployee(employee1);

        assertNotNull(createdEmployee);
        assertEquals("John Doe", createdEmployee.getEmployeeName());
        assertEquals(50000, createdEmployee.getEmployeeSalary());

        verify(restTemplate, times(1)).exchange(anyString(), eq(HttpMethod.POST), any(), any(ParameterizedTypeReference.class));
    }

    @Test
    void testDeleteEmployee_Success() {
        mockResponse.setData(Collections.singletonList(employee1));

        when(restTemplate.exchange(
                anyString(),
                eq(HttpMethod.GET),
                isNull(),
                any(ParameterizedTypeReference.class)
        )).thenReturn(ResponseEntity.ok(mockResponse));

        when(restTemplate.exchange(
                anyString(),
                eq(HttpMethod.DELETE),
                any(),
                eq(Void.class)
        )).thenReturn(ResponseEntity.ok().build());

        String result = employeeService.deleteEmployee(employee1.getId().toString());

        assertNotNull(result);
        assertEquals("John Doe", result);

        verify(restTemplate, times(1)).exchange(anyString(), eq(HttpMethod.GET), isNull(), any(ParameterizedTypeReference.class));
        verify(restTemplate, times(1)).exchange(anyString(), eq(HttpMethod.DELETE), any(), eq(Void.class));
    }

    @Test
    void testGetHighestSalary_Success() {
        when(restTemplate.exchange(
                anyString(),
                eq(HttpMethod.GET),
                isNull(),
                any(ParameterizedTypeReference.class)
        )).thenReturn(ResponseEntity.ok(mockResponse));

        int highestSalary = employeeService.getHighestSalary();

        assertEquals(60000, highestSalary);

        verify(restTemplate, times(1)).exchange(anyString(), eq(HttpMethod.GET), isNull(), any(ParameterizedTypeReference.class));
    }

    @Test
    void testGetTop10HighestEarningEmployees_Success() {
        when(restTemplate.exchange(
                anyString(),
                eq(HttpMethod.GET),
                isNull(),
                any(ParameterizedTypeReference.class)
        )).thenReturn(ResponseEntity.ok(mockResponse));

        List<Employee> topEmployees = employeeService.getTop10HighestEarningEmployees();

        assertNotNull(topEmployees);
        assertEquals(2, topEmployees.size());
        assertEquals("Jane Smith", topEmployees.get(0).getEmployeeName());
        assertEquals("John Doe", topEmployees.get(1).getEmployeeName());

        verify(restTemplate, times(1)).exchange(anyString(), eq(HttpMethod.GET), isNull(), any(ParameterizedTypeReference.class));
    }

    @Test
    void testGetEmployeeById_NotFound() {
        when(restTemplate.exchange(
                anyString(),
                eq(HttpMethod.GET),
                isNull(),
                any(ParameterizedTypeReference.class)
        )).thenThrow(HttpClientErrorException.NotFound.class);

        assertThrows(EmployeeException.class, () -> employeeService.getEmployeeById(UUID.randomUUID().toString()));

        verify(restTemplate, times(1)).exchange(anyString(), eq(HttpMethod.GET), isNull(), any(ParameterizedTypeReference.class));
    }
}
