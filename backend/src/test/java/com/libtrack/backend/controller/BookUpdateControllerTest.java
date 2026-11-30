
package com.libtrack.backend.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;

import static org.mockito.Mockito.when;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;

import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.InjectMocks;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;

import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import org.springframework.web.server.ResponseStatusException;

import com.libtrack.backend.dto.request.UpdateBookRequest;
import com.libtrack.backend.entity.Book;
import com.libtrack.backend.service.BookService;

@ExtendWith(MockitoExtension.class)
class BookUpdateControllerTest {

    @Mock
    private BookService bookService;

    @InjectMocks
    private BookController bookController;

    private MockMvc mockMvc;

    private static final String BOOK_URL =
            "/api/v1/books/2";

    private static final String VALID_JSON = """
            {
                "title": "Effective Java - Third Edition",
                "isbn": "9780134685991",
                "description": "Updated Java programming guide"
            }
            """;

    @BeforeEach
    void setUp() {

        mockMvc = MockMvcBuilders
                .standaloneSetup(bookController)
                .build();
    }

    // TEST 1: Successfully update a book
    @Test
    void updateBook_returns200WithUpdatedBook()
            throws Exception {

        Book updatedBook = createSampleBook();

        when(bookService.updateBook(
                eq(2L),
                any(UpdateBookRequest.class)
        )).thenReturn(updatedBook);

        mockMvc.perform(
                put(BOOK_URL)
                        .contentType(
                                MediaType.APPLICATION_JSON
                        )
                        .content(VALID_JSON)
        )
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title")
                        .value("Effective Java - Third Edition"))
                .andExpect(jsonPath("$.isbn")
                        .value("9780134685991"))
                .andExpect(jsonPath("$.description")
                        .value("Updated Java programming guide"));

        ArgumentCaptor<UpdateBookRequest> requestCaptor =
                ArgumentCaptor.forClass(
                        UpdateBookRequest.class
                );

        verify(bookService).updateBook(
                eq(2L),
                requestCaptor.capture()
        );

        UpdateBookRequest capturedRequest =
                requestCaptor.getValue();

        assertEquals(
                "Effective Java - Third Edition",
                capturedRequest.getTitle()
        );

        assertEquals(
                "9780134685991",
                capturedRequest.getIsbn()
        );

        assertEquals(
                "Updated Java programming guide",
                capturedRequest.getDescription()
        );
    }

    // TEST 2: Reject duplicate ISBN
    @Test
    void updateBook_returns409ForDuplicateIsbn()
            throws Exception {

        when(bookService.updateBook(
                eq(2L),
                any(UpdateBookRequest.class)
        )).thenThrow(
                new ResponseStatusException(
                        HttpStatus.CONFLICT,
                        "A book with this ISBN already exists"
                )
        );

        String requestBody = """
                {
                    "title": "Effective Java",
                    "isbn": "9780132350884",
                    "description": "Duplicate ISBN test"
                }
                """;

        mockMvc.perform(
                put(BOOK_URL)
                        .contentType(
                                MediaType.APPLICATION_JSON
                        )
                        .content(requestBody)
        )
                .andExpect(status().isConflict());
    }

    // TEST 3: Reject nonexistent book
    @Test
    void updateBook_returns404WhenBookNotFound()
            throws Exception {

        when(bookService.updateBook(
                eq(99999L),
                any(UpdateBookRequest.class)
        )).thenThrow(
                new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Book not found with ID: 99999"
                )
        );

        mockMvc.perform(
                put("/api/v1/books/99999")
                        .contentType(
                                MediaType.APPLICATION_JSON
                        )
                        .content(VALID_JSON)
        )
                .andExpect(status().isNotFound());
    }

    // TEST 4: Reject empty book title
    @Test
    void updateBook_returns400ForEmptyTitle()
            throws Exception {

        String requestBody = """
                {
                    "title": "",
                    "isbn": "9780134685991",
                    "description": "Empty title test"
                }
                """;

        mockMvc.perform(
                put(BOOK_URL)
                        .contentType(
                                MediaType.APPLICATION_JSON
                        )
                        .content(requestBody)
        )
                .andExpect(status().isBadRequest());

        verifyNoInteractions(bookService);
    }

    // TEST 5: Reject invalid ISBN
    @Test
    void updateBook_returns400ForInvalidIsbn()
            throws Exception {

        String requestBody = """
                {
                    "title": "Effective Java",
                    "isbn": "12345",
                    "description": "Invalid ISBN test"
                }
                """;

        mockMvc.perform(
                put(BOOK_URL)
                        .contentType(
                                MediaType.APPLICATION_JSON
                        )
                        .content(requestBody)
        )
                .andExpect(status().isBadRequest());

        verifyNoInteractions(bookService);
    }

    // TEST 6: Reject descriptions longer than 255 characters
    @Test
    void updateBook_returns400ForLongDescription()
            throws Exception {

        String longDescription = "A".repeat(256);

        String requestBody = """
                {
                    "title": "Effective Java",
                    "isbn": "9780134685991",
                    "description": "%s"
                }
                """.formatted(longDescription);

        mockMvc.perform(
                put(BOOK_URL)
                        .contentType(
                                MediaType.APPLICATION_JSON
                        )
                        .content(requestBody)
        )
                .andExpect(status().isBadRequest());

        verifyNoInteractions(bookService);
    }

    // Helper: Create sample updated book
    private Book createSampleBook() {

        Book book = new Book();

        book.setTitle(
                "Effective Java - Third Edition"
        );

        book.setIsbn("9780134685991");

        book.setDescription(
                "Updated Java programming guide"
        );

        return book;
    }
}
