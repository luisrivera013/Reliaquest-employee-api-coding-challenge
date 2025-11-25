package com.reliaquest.api.model;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;

import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import jakarta.validation.ConstraintViolation;
import java.util.Set;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class EmployeeTest {
    private final Validator validator;

    public EmployeeTest() {
        ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
        validator = factory.getValidator();
    }

    @Test
    void testEmployeeWithValidFields() {
        Employee employee = Employee.builder()
                .id(UUID.randomUUID())
                .employeeName("Alice Johnson")
                .employeeSalary(75000)
                .employeeAge(25)
                .employeeTitle("Software Engineer")
                .employeeEmail("alice.johnson@example.com")
                .build();

        assertNotNull(employee.getId());
        assertEquals("Alice Johnson", employee.getEmployeeName());
        assertEquals(75000, employee.getEmployeeSalary());
        assertEquals(25, employee.getEmployeeAge());
        assertEquals("Software Engineer", employee.getEmployeeTitle());
        assertEquals("alice.johnson@example.com", employee.getEmployeeEmail());

        // Validation checks
        Set<ConstraintViolation<Employee>> violations = validator.validate(employee);
        assertTrue(violations.isEmpty(), "No validation constraints should be violated for a valid Employee object");
    }

    @Test
    void testEmployeeWithInvalidFields() {
        Employee employee = Employee.builder()
                .id(null)
                .employeeName("")
                .employeeSalary(-5000)
                .employeeAge(15)
                .employeeTitle(null)
                .employeeEmail("invalid-email")
                .build();

        Set<ConstraintViolation<Employee>> violations = validator.validate(employee);
        assertFalse(violations.isEmpty());
        assertEquals(5, violations.size(), "5 fields should fail validation");
    }

    @Test
    void verifyEmployeeSerializationAndDeserialization() throws Exception {
        ObjectMapper objectMapper = new ObjectMapper();
        UUID employeeId = UUID.randomUUID();

        Employee original = Employee.builder()
                .id(employeeId)
                .employeeName("Bob Smith")
                .employeeSalary(90000)
                .employeeAge(40)
                .employeeTitle("Senior Architect")
                .employeeEmail("bob.smith@example.com")
                .build();

        String json = objectMapper.writeValueAsString(original);
        assertNotNull(json);
        assertTrue(json.contains("Bob Smith"), "Serialized JSON should contain the correct employee name");

        Employee result = objectMapper.readValue(json, Employee.class);
        assertEquals(original, result, "The deserialized Employee object should match the original");
    }

    @Test
    void testEdgeCasesForValidation() {
        Employee employeeWithZeroSalary = Employee.builder()
                .employeeSalary(0)
                .employeeTitle("Intern")
                .employeeAge(22)
                .employeeName("Test Name")
                .build();

        Employee employeeWithMaxAge = Employee.builder()
                .employeeSalary(35000)
                .employeeAge(75)
                .employeeTitle("Consultant")
                .employeeName("Senior Consultant")
                .build();

        Set<ConstraintViolation<Employee>> violationsForZeroSalary = validator.validate(employeeWithZeroSalary);
        assertFalse(violationsForZeroSalary.isEmpty(), "Salary of 0 should trigger validation error");

        Set<ConstraintViolation<Employee>> violationsForMaxAge = validator.validate(employeeWithMaxAge);
        assertTrue(violationsForMaxAge.isEmpty(), "Edge case for maximum age should pass validation");
    }
}
