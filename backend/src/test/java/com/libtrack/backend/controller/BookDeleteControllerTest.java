
package com.libtrack.backend.controller;

import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;

import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.Mock;
import org.mockito.InjectMocks;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.http.HttpStatus;

import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import org.springframework.web.server.ResponseStatusException;

import com.libtrack.backend.service.BookService;

@ExtendWith(MockitoExtension.class)
class BookDeleteControllerTest {

    @Mock
    private BookService bookService;

    @InjectMocks
    private BookController bookController;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {

        mockMvc = MockMvcBuilders
                .standaloneSetup(bookController)
                .build();
    }

    // TEST 1: Successful deletion returns 204
    @Test
    void deleteBook_returns204NoContent()
            throws Exception {

        mockMvc.perform(
                delete("/api/v1/books/4")
        )
                .andExpect(status().isNoContent())
                .andExpect(content().string(""));

        verify(bookService).deleteBook(4L);
    }

    // TEST 2: Nonexistent book returns 404
    @Test
    void deleteBook_returns404WhenBookNotFound()
            throws Exception {

        doThrow(
                new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Book not found with ID: 99999"
                )
        ).when(bookService).deleteBook(99999L);

        mockMvc.perform(
                delete("/api/v1/books/99999")
        )
                .andExpect(status().isNotFound());

        verify(bookService).deleteBook(99999L);
    }
}
