
package com.libtrack.backend.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.server.ResponseStatusException;

import com.libtrack.backend.dto.request.CreateBookRequest;
import com.libtrack.backend.entity.Book;
import com.libtrack.backend.exception.GlobalExceptionHandler;
import com.libtrack.backend.service.BookService;

class BookControllerTest {

    private MockMvc mockMvc;

    private BookService bookService;

    @BeforeEach
    void setUp() {

        bookService = mock(BookService.class);

        BookController bookController =
                new BookController(bookService);

        mockMvc = MockMvcBuilders
                .standaloneSetup(bookController)
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
    }

    // TEST 1: Get all books
    @Test
    void getAllBooks_returns200() throws Exception {

        Book book = new Book();
        book.setId(1L);
        book.setTitle("Clean Code");
        book.setIsbn("9780132350884");

        when(bookService.getAllBooks())
                .thenReturn(List.of(book));

        mockMvc.perform(get("/api/v1/books"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[0].title")
                        .value("Clean Code"));
    }

    // TEST 2: Get an existing book
    @Test
    void getBookById_whenBookExists_returns200()
            throws Exception {

        Book book = new Book();
        book.setId(1L);
        book.setTitle("Clean Code");
        book.setIsbn("9780132350884");

        when(bookService.getBookById(1L))
                .thenReturn(book);

        mockMvc.perform(get("/api/v1/books/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.title")
                        .value("Clean Code"));
    }

    // TEST 3: Get a book that does not exist
    @Test
    void getBookById_whenBookMissing_returns404()
            throws Exception {

        when(bookService.getBookById(99999L))
                .thenThrow(new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Book not found with ID: 99999"
                ));

        mockMvc.perform(get("/api/v1/books/99999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.message")
                        .value("Book not found with ID: 99999"));
    }

    // TEST 4: Create a book with valid information
    @Test
    void createBook_whenValidRequest_returns201()
            throws Exception {

        Book savedBook = new Book();
        savedBook.setId(2L);
        savedBook.setTitle("Effective Java");
        savedBook.setIsbn("9780134685991");
        savedBook.setDescription("Java programming book");

        when(bookService.createBook(any(CreateBookRequest.class)))
                .thenReturn(savedBook);

        String requestJson = """
                {
                    "title": "Effective Java",
                    "isbn": "9780134685991",
                    "description": "Java programming book"
                }
                """;

        mockMvc.perform(post("/api/v1/books")
                .contentType(MediaType.APPLICATION_JSON)
                .content(requestJson))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(2))
                .andExpect(jsonPath("$.title")
                        .value("Effective Java"))
                .andExpect(jsonPath("$.isbn")
                        .value("9780134685991"));

        verify(bookService)
                .createBook(any(CreateBookRequest.class));
    }

    // TEST 5: Reject an invalid ISBN
    @Test
    void createBook_whenInvalidIsbn_returns400()
            throws Exception {

        String requestJson = """
                {
                    "title": "Test Book",
                    "isbn": "ABC123",
                    "description": "Invalid ISBN test"
                }
                """;

        mockMvc.perform(post("/api/v1/books")
                .contentType(MediaType.APPLICATION_JSON)
                .content(requestJson))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.message")
                        .value("ISBN must be a valid 10 or 13 character format"));

        verify(bookService, never())
                .createBook(any(CreateBookRequest.class));
    }
}
