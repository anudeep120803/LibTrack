
package com.libtrack.backend.dto.request;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Set;

import org.junit.jupiter.api.Test;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;

class CreateBookRequestValidationTest {

    // TEST 1: Valid ISBN-13 format
    @Test
    void validIsbn13_shouldPassValidation() {

        Set<ConstraintViolation<CreateBookRequest>> errors =
                validateRequest("9780132350884");

        assertTrue(errors.isEmpty());
    }

    // TEST 2: Valid ISBN-10 format
    @Test
    void validIsbn10_shouldPassValidation() {

        Set<ConstraintViolation<CreateBookRequest>> errors =
                validateRequest("0132350882");

        assertTrue(errors.isEmpty());
    }

    // TEST 3: ISBN with too few digits
    @Test
    void shortIsbn_shouldFailValidation() {

        Set<ConstraintViolation<CreateBookRequest>> errors =
                validateRequest("978884");

        assertFalse(errors.isEmpty());
    }

    // TEST 4: ISBN containing invalid letters
    @Test
    void invalidLetters_shouldFailValidation() {

        Set<ConstraintViolation<CreateBookRequest>> errors =
                validateRequest("ABC123");

        assertFalse(errors.isEmpty());
    }

    // TEST 5: Empty ISBN
    @Test
    void emptyIsbn_shouldFailValidation() {

        Set<ConstraintViolation<CreateBookRequest>> errors =
                validateRequest("");

        assertFalse(errors.isEmpty());
    }

    // Helper method used by all five tests
    private Set<ConstraintViolation<CreateBookRequest>>
            validateRequest(String isbn) {

        CreateBookRequest request = new CreateBookRequest();

        request.setTitle("Test Book");
        request.setIsbn(isbn);
        request.setDescription("Testing ISBN validation");

        try (ValidatorFactory factory =
                     Validation.buildDefaultValidatorFactory()) {

            Validator validator = factory.getValidator();

            return validator.validate(request);
        }
    }
}
