
package com.libtrack.backend.exception;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.when;

import java.util.Map;

import org.junit.jupiter.api.Test;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.web.server.ResponseStatusException;

class GlobalExceptionHandlerTest {

    private final GlobalExceptionHandler handler =
            new GlobalExceptionHandler();

    // TEST 1: Missing book returns 404
    @Test
    void handleBookNotFound_returns404WithMessage() {

        MockHttpServletRequest request =
                new MockHttpServletRequest();

        request.setRequestURI("/api/v1/books/99999");

        ResponseStatusException exception =
                new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Book not found with ID: 99999"
                );

        ResponseEntity<Map<String, Object>> response =
                handler.handleResponseStatusException(
                        exception, request
                );

        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());

        assertNotNull(response.getBody());

        assertEquals(404, response.getBody().get("status"));

        assertEquals(
                "Book not found with ID: 99999",
                response.getBody().get("message")
        );

        assertEquals(
                "/api/v1/books/99999",
                response.getBody().get("path")
        );
    }

    // TEST 2: Duplicate ISBN returns 409
    @Test
    void handleDuplicateIsbn_returns409WithMessage() {

        MockHttpServletRequest request =
                new MockHttpServletRequest();

        request.setRequestURI("/api/v1/books");

        ResponseStatusException exception =
                new ResponseStatusException(
                        HttpStatus.CONFLICT,
                        "A book with this ISBN already exists"
                );

        ResponseEntity<Map<String, Object>> response =
                handler.handleResponseStatusException(
                        exception, request
                );

        assertEquals(HttpStatus.CONFLICT, response.getStatusCode());

        assertNotNull(response.getBody());

        assertEquals(409, response.getBody().get("status"));

        assertEquals(
                "A book with this ISBN already exists",
                response.getBody().get("message")
        );
    }
}
