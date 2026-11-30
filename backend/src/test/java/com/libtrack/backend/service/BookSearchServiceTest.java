
package com.libtrack.backend.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import static org.mockito.Mockito.when;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;

import java.util.List;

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
import org.springframework.web.server.ResponseStatusException;

import com.libtrack.backend.dto.response.PageResponse;
import com.libtrack.backend.entity.Book;
import com.libtrack.backend.repository.BookRepository;

@ExtendWith(MockitoExtension.class)
class BookSearchServiceTest {

    @Mock
    private BookRepository bookRepository;

    @InjectMocks
    private BookService bookService;

    // TEST 1: Search using default parameters
    @Test
    void searchBooks_usesDefaultParameters() {

        PageRequest pageable = PageRequest.of(
                0,
                10,
                Sort.by(Sort.Direction.ASC, "id")
        );

        Book book = createSampleBook();

        Page<Book> bookPage = new PageImpl<>(
                List.of(book),
                pageable,
                1
        );

        when(bookRepository.searchBooks(
                "",
                pageable
        )).thenReturn(bookPage);

        PageResponse<Book> response =
                bookService.searchBooks(
                        0,
                        10,
                        "id",
                        "asc",
                        ""
                );

        assertEquals(
                1,
                response.getContent().size()
        );

        assertEquals(
                "Effective Java",
                response.getContent().get(0).getTitle()
        );

        assertEquals(
                1L,
                response.getTotalElements()
        );

        verify(bookRepository)
                .searchBooks("", pageable);
    }

    // TEST 2: Remove unnecessary search spaces
    @Test
    void searchBooks_trimsSearchText() {

        PageRequest pageable = PageRequest.of(
                0,
                10,
                Sort.by(Sort.Direction.ASC, "id")
        );

        when(bookRepository.searchBooks(
                "java",
                pageable
        )).thenReturn(Page.empty(pageable));

        bookService.searchBooks(
                0,
                10,
                "id",
                "asc",
                "   java   "
        );

        verify(bookRepository)
                .searchBooks("java", pageable);
    }

    // TEST 3: Descending title sorting
    @Test
    void searchBooks_appliesDescendingTitleSorting() {

        Sort expectedSort =
                Sort.by(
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
                10,
                expectedSort
        );

        when(bookRepository.searchBooks(
                "",
                pageable
        )).thenReturn(Page.empty(pageable));

        bookService.searchBooks(
                0,
                10,
                "title",
                "desc",
                ""
        );

        verify(bookRepository)
                .searchBooks("", pageable);
    }

    // TEST 4: Return empty search results
    @Test
    void searchBooks_returnsEmptyResults() {

        PageRequest pageable = PageRequest.of(
                0,
                10,
                Sort.by(Sort.Direction.ASC, "id")
        );

        when(bookRepository.searchBooks(
                "Python",
                pageable
        )).thenReturn(Page.empty(pageable));

        PageResponse<Book> response =
                bookService.searchBooks(
                        0,
                        10,
                        "id",
                        "asc",
                        "Python"
                );

        assertTrue(
                response.getContent().isEmpty()
        );

        assertEquals(
                0L,
                response.getTotalElements()
        );

        assertEquals(
                0,
                response.getTotalPages()
        );

        verify(bookRepository)
                .searchBooks("Python", pageable);
    }

    // TEST 5: Request a page beyond available records
    @Test
    void searchBooks_returnsEmptyOutOfRangePage() {

        PageRequest pageable = PageRequest.of(
                10,
                2,
                Sort.by(Sort.Direction.ASC, "id")
        );

        Page<Book> bookPage = new PageImpl<>(
                List.of(),
                pageable,
                3
        );

        when(bookRepository.searchBooks(
                "",
                pageable
        )).thenReturn(bookPage);

        PageResponse<Book> response =
                bookService.searchBooks(
                        10,
                        2,
                        "id",
                        "asc",
                        ""
                );

        assertTrue(
                response.getContent().isEmpty()
        );

        assertEquals(
                3L,
                response.getTotalElements()
        );

        assertEquals(
                2,
                response.getTotalPages()
        );

        verify(bookRepository)
                .searchBooks("", pageable);
    }

    // TEST 6: Reject negative page number
    @Test
    void searchBooks_rejectsNegativePage() {

        ResponseStatusException exception =
                assertThrows(
                        ResponseStatusException.class,
                        () -> bookService.searchBooks(
                                -1,
                                10,
                                "id",
                                "asc",
                                ""
                        )
                );

        assertEquals(
                HttpStatus.BAD_REQUEST,
                exception.getStatusCode()
        );

        assertEquals(
                "Page number must not be negative",
                exception.getReason()
        );

        verifyNoInteractions(bookRepository);
    }

    // TEST 7: Reject zero page size
    @Test
    void searchBooks_rejectsZeroPageSize() {

        ResponseStatusException exception =
                assertThrows(
                        ResponseStatusException.class,
                        () -> bookService.searchBooks(
                                0,
                                0,
                                "id",
                                "asc",
                                ""
                        )
                );

        assertEquals(
                HttpStatus.BAD_REQUEST,
                exception.getStatusCode()
        );

        assertEquals(
                "Page size must be between 1 and 100",
                exception.getReason()
        );

        verifyNoInteractions(bookRepository);
    }

    // TEST 8: Reject page size greater than 100
    @Test
    void searchBooks_rejectsExcessivePageSize() {

        ResponseStatusException exception =
                assertThrows(
                        ResponseStatusException.class,
                        () -> bookService.searchBooks(
                                0,
                                101,
                                "id",
                                "asc",
                                ""
                        )
                );

        assertEquals(
                HttpStatus.BAD_REQUEST,
                exception.getStatusCode()
        );

        assertEquals(
                "Page size must be between 1 and 100",
                exception.getReason()
        );

        verifyNoInteractions(bookRepository);
    }

    // TEST 9: Reject unsupported sorting field
    @Test
    void searchBooks_rejectsInvalidSortField() {

        ResponseStatusException exception =
                assertThrows(
                        ResponseStatusException.class,
                        () -> bookService.searchBooks(
                                0,
                                10,
                                "price",
                                "asc",
                                ""
                        )
                );

        assertEquals(
                HttpStatus.BAD_REQUEST,
                exception.getStatusCode()
        );

        assertEquals(
                "Sort field must be id, title or isbn",
                exception.getReason()
        );

        verifyNoInteractions(bookRepository);
    }

    // TEST 10: Reject invalid sorting direction
    @Test
    void searchBooks_rejectsInvalidSortDirection() {

        ResponseStatusException exception =
                assertThrows(
                        ResponseStatusException.class,
                        () -> bookService.searchBooks(
                                0,
                                10,
                                "id",
                                "random",
                                ""
                        )
                );

        assertEquals(
                HttpStatus.BAD_REQUEST,
                exception.getStatusCode()
        );

        assertEquals(
                "Sort direction must be asc or desc",
                exception.getReason()
        );

        verifyNoInteractions(bookRepository);
    }

    // Helper: Create a sample book
    private Book createSampleBook() {

        Book book = new Book();

        book.setTitle("Effective Java");

        book.setIsbn("9780134685991");

        book.setDescription(
                "A Java programming book"
        );

        return book;
    }
}
