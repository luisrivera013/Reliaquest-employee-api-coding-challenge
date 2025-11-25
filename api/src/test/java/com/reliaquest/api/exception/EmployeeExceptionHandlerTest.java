package com.reliaquest.api.exception;

import com.reliaquest.api.controller.EmployeeRestController;
import com.reliaquest.api.model.Employee;
import com.reliaquest.api.service.EmployeeService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.ResponseEntity;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;


class EmployeeExceptionTest {

    private EmployeeService employeeService;
    private EmployeeRestController controller;

    @BeforeEach
    void setUp() {
        employeeService = mock(EmployeeService.class);
        controller = new EmployeeRestController(employeeService);
    }

    @Test
    void testGetEmployeeByIdSuccess() {
        Employee mockEmployee = Employee.builder()
                .id(null)
                .employeeName("John Doe")
                .build();
        when(employeeService.getEmployeeById("test-id")).thenReturn(mockEmployee);

        ResponseEntity<Employee> response = controller.getEmployeeById("test-id");
        assertNotNull(response.getBody());
        assertEquals("John Doe", response.getBody().getEmployeeName());
    }

    @Test
    void testGetEmployeeByIdNotFound() {
        when(employeeService.getEmployeeById("unknown-id"))
                .thenThrow(new EmployeeException("Employee not found"));

        EmployeeException exception = assertThrows(EmployeeException.class,
                () -> controller.getEmployeeById("unknown-id"));
        assertEquals("Employee not found", exception.getMessage());
    }
}
