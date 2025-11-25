package com.reliaquest.api.model;

import org.junit.jupiter.api.Test;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import jakarta.validation.ConstraintViolation;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class DeleteEmployeeInputTest {

    private final Validator validator;

    public DeleteEmployeeInputTest() {
        ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
        validator = factory.getValidator();
    }

    @Test
    void testDeleteEmployeeInputValid() {
        DeleteEmployeeInput input = new DeleteEmployeeInput();
        input.setName("John");

        // Validation check
        Set<ConstraintViolation<DeleteEmployeeInput>> violations = validator.validate(input);
        assertTrue(violations.isEmpty());
    }

    @Test
    void testDeleteEmployeeInputInvalid() {
        DeleteEmployeeInput input = new DeleteEmployeeInput();
        input.setName(""); // Invalid: blank name

        // Validation check
        Set<ConstraintViolation<DeleteEmployeeInput>> violations = validator.validate(input);
        assertFalse(violations.isEmpty());
        assertEquals(1, violations.size());
    }
}
