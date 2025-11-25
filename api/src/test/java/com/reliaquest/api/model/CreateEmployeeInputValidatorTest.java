package com.reliaquest.api.model;

import org.junit.jupiter.api.Test;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import org.mockito.Mockito;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class CreateEmployeeInputTest {

    private final Validator validator;

    public CreateEmployeeInputTest() {
        ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
        validator = factory.getValidator();
    }

    @Test
    void testCreateEmployeeInputValid() {
        CreateEmployeeInput input = new CreateEmployeeInput(Mockito.mock(Employee.class));
        input.setName("Jane");
        input.setSalary(75000);
        input.setAge(30);
        input.setTitle("Senior Engineer");

        Set<ConstraintViolation<CreateEmployeeInput>> violations = validator.validate(input);
        assertTrue(violations.isEmpty());
    }

    @Test
    void testCreateEmployeeInputInvalid() {
        CreateEmployeeInput input = new CreateEmployeeInput(Mockito.mock(Employee.class));
        input.setName("");
        input.setSalary(-1000);
        input.setAge(15);
        input.setTitle("");

        Set<ConstraintViolation<CreateEmployeeInput>> violations = validator.validate(input);
        assertFalse(violations.isEmpty());
        assertEquals(4, violations.size(), "There should be 4 validation errors");
    }

    @Test
    void testCreateEmployeeConstructorMapping() {
        Employee employee = Employee.builder()
                .employeeName("Alice")
                .employeeSalary(85000)
                .employeeAge(28)
                .employeeTitle("Developer")
                .build();

        CreateEmployeeInput input = new CreateEmployeeInput(employee);

        assertEquals(employee.getEmployeeName(), input.getName());
        assertEquals(employee.getEmployeeSalary(), input.getSalary());
        assertEquals(employee.getEmployeeAge(), input.getAge());
        assertEquals(employee.getEmployeeTitle(), input.getTitle());
    }
}
