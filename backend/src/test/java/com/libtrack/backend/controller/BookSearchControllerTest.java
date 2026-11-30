
package com.libtrack.backend.controller;

import static org.mockito.Mockito.when;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;

import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;

import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.Mock;
import org.mockito.InjectMocks;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;

import org.springframework.http.HttpStatus;

import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import org.springframework.web.server.ResponseStatusException;

import com.libtrack.backend.dto.response.PageResponse;
import com.libtrack.backend.entity.Book;
import com.libtrack.backend.service.BookService;

@ExtendWith(MockitoExtension.class)
class BookSearchControllerTest {

    @Mock
    private BookService bookService;

    @InjectMocks
    private BookController bookController;

    private MockMvc mockMvc;

    private static final String BOOK_URL =
            "/api/v1/books";

    @BeforeEach
    void setUp() {

        mockMvc = MockMvcBuilders
                .standaloneSetup(bookController)
                .build();
    }

    // TEST 1: Search using default parameters
    @Test
    void searchBooks_returnsResultsWithDefaults()
            throws Exception {

        Book book = createSampleBook(
                "Effective Java",
                "9780134685991"
        );

        PageRequest pageable = PageRequest.of(
                0,
                10,
                Sort.by(Sort.Direction.ASC, "id")
        );

        Page<Book> bookPage = new PageImpl<>(
                List.of(book),
                pageable,
                1
        );

        PageResponse<Book> response =
                new PageResponse<>(bookPage);

        when(bookService.searchBooks(
                0,
                10,
                "id",
                "asc",
                "java"
        )).thenReturn(response);

        mockMvc.perform(
                get(BOOK_URL)
                        .param("search", "java")
        )
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content.length()")
                        .value(1))
                .andExpect(jsonPath("$.content[0].title")
                        .value("Effective Java"))
                .andExpect(jsonPath("$.totalElements")
                        .value(1))
                .andExpect(jsonPath("$.totalPages")
                        .value(1));

        verify(bookService).searchBooks(
                0,
                10,
                "id",
                "asc",
                "java"
        );
    }

    // TEST 2: Combined searching, sorting and pagination
    @Test
    void searchBooks_acceptsCombinedParameters()
            throws Exception {

        Book book = createSampleBook(
                "Head First Java",
                "9781491910771"
        );

        Sort sort = Sort.by(
                Sort.Direction.DESC,
                "title"
        ).and(
                Sort.by(
                        Sort.Direction.ASC,
                        "id"
                )
        );

        PageRequest pageable = PageRequest.of(
                0,
                1,
                sort
        );

        Page<Book> bookPage = new PageImpl<>(
                List.of(book),
                pageable,
                2
        );

        PageResponse<Book> response =
                new PageResponse<>(bookPage);

        when(bookService.searchBooks(
                0,
                1,
                "title",
                "desc",
                "java"
        )).thenReturn(response);

        mockMvc.perform(
                get(BOOK_URL)
                        .param("page", "0")
                        .param("size", "1")
                        .param("sortBy", "title")
                        .param("direction", "desc")
                        .param("search", "java")
        )
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content.length()")
                        .value(1))
                .andExpect(jsonPath("$.content[0].title")
                        .value("Head First Java"))
                .andExpect(jsonPath("$.totalElements")
                        .value(2))
                .andExpect(jsonPath("$.totalPages")
                        .value(2));

        verify(bookService).searchBooks(
                0,
                1,
                "title",
                "desc",
                "java"
        );
    }

    // TEST 3: Search returns no matching books
    @Test
    void searchBooks_returnsEmptyContent()
            throws Exception {

        PageRequest pageable = PageRequest.of(
                0,
                10,
                Sort.by(Sort.Direction.ASC, "id")
        );

        Page<Book> bookPage = Page.empty(pageable);

        PageResponse<Book> response =
                new PageResponse<>(bookPage);

        when(bookService.searchBooks(
                0,
                10,
                "id",
                "asc",
                "Python"
        )).thenReturn(response);

        mockMvc.perform(
                get(BOOK_URL)
                        .param("search", "Python")
        )
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content")
                        .isEmpty())
                .andExpect(jsonPath("$.totalElements")
                        .value(0))
                .andExpect(jsonPath("$.totalPages")
                        .value(0));

        verify(bookService).searchBooks(
                0,
                10,
                "id",
                "asc",
                "Python"
        );
    }

    // TEST 4: Reject negative page number
    @Test
    void searchBooks_returns400ForNegativePage()
            throws Exception {

        when(bookService.searchBooks(
                -1,
                10,
                "id",
                "asc",
                ""
        )).thenThrow(
                new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "Page number must not be negative"
                )
        );

        mockMvc.perform(
                get(BOOK_URL)
                        .param("page", "-1")
        )
                .andExpect(status().isBadRequest());

        verify(bookService).searchBooks(
                -1,
                10,
                "id",
                "asc",
                ""
        );
    }

    // TEST 5: Reject unsupported sorting field
    @Test
    void searchBooks_returns400ForInvalidSortField()
            throws Exception {

        when(bookService.searchBooks(
                0,
                10,
                "price",
                "asc",
                ""
        )).thenThrow(
                new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "Sort field must be id, title or isbn"
                )
        );

        mockMvc.perform(
                get(BOOK_URL)
                        .param("sortBy", "price")
        )
                .andExpect(status().isBadRequest());

        verify(bookService).searchBooks(
                0,
                10,
                "price",
                "asc",
                ""
        );
    }

    // TEST 6: Reject nonnumeric page parameter
    @Test
    void searchBooks_returns400ForNonNumericPage()
            throws Exception {

        mockMvc.perform(
                get(BOOK_URL)
                        .param("page", "abc")
        )
                .andExpect(status().isBadRequest());

        verifyNoInteractions(bookService);
    }

    // Helper: Create a sample book
    private Book createSampleBook(
            String title,
            String isbn) {

        Book book = new Book();

        book.setTitle(title);

        book.setIsbn(isbn);

        book.setDescription(
                "A programming book"
        );

        return book;
    }
}
