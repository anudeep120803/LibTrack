
package com.libtrack.backend.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.never;

import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.Mock;
import org.mockito.InjectMocks;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import com.libtrack.backend.dto.request.UpdateBookRequest;
import com.libtrack.backend.entity.Book;
import com.libtrack.backend.repository.BookRepository;

@ExtendWith(MockitoExtension.class)
class BookUpdateServiceTest {

    @Mock
    private BookRepository bookRepository;

    @InjectMocks
    private BookService bookService;

    // TEST 1: Successfully update an existing book
    @Test
    void updateBook_updatesBookSuccessfully() {

        Book existingBook = createSampleBook();

        UpdateBookRequest request =
                createSampleRequest();

        when(bookRepository.findById(2L))
                .thenReturn(Optional.of(existingBook));

        when(bookRepository.existsByIsbnAndIdNot(
                request.getIsbn(),
                2L
        )).thenReturn(false);

        when(bookRepository.save(any(Book.class)))
                .thenAnswer(invocation ->
                        invocation.getArgument(0)
                );

        Book updatedBook =
                bookService.updateBook(2L, request);

        assertEquals(
                "Effective Java - Third Edition",
                updatedBook.getTitle()
        );

        assertEquals(
                "9780134685991",
                updatedBook.getIsbn()
        );

        assertEquals(
                "Updated Java programming guide",
                updatedBook.getDescription()
        );

        // Verify that the existing object is reused
        assertSame(existingBook, updatedBook);

        verify(bookRepository).save(existingBook);
    }

    // TEST 2: Allow book to retain its existing ISBN
    @Test
    void updateBook_allowsSameIsbn() {

        Book existingBook = createSampleBook();

        UpdateBookRequest request =
                createSampleRequest();

        request.setIsbn(existingBook.getIsbn());

        when(bookRepository.findById(2L))
                .thenReturn(Optional.of(existingBook));

        when(bookRepository.existsByIsbnAndIdNot(
                "9780134685991",
                2L
        )).thenReturn(false);

        when(bookRepository.save(any(Book.class)))
                .thenAnswer(invocation ->
                        invocation.getArgument(0)
                );

        Book updatedBook =
                bookService.updateBook(2L, request);

        assertEquals(
                "9780134685991",
                updatedBook.getIsbn()
        );

        verify(bookRepository)
                .existsByIsbnAndIdNot(
                        "9780134685991",
                        2L
                );

        verify(bookRepository).save(existingBook);
    }

    // TEST 3: Allow changing to an unused ISBN
    @Test
    void updateBook_allowsNewUniqueIsbn() {

        Book existingBook = createSampleBook();

        UpdateBookRequest request =
                createSampleRequest();

        request.setIsbn("9780321349606");

        when(bookRepository.findById(2L))
                .thenReturn(Optional.of(existingBook));

        when(bookRepository.existsByIsbnAndIdNot(
                "9780321349606",
                2L
        )).thenReturn(false);

        when(bookRepository.save(any(Book.class)))
                .thenAnswer(invocation ->
                        invocation.getArgument(0)
                );

        Book updatedBook =
                bookService.updateBook(2L, request);

        assertEquals(
                "9780321349606",
                updatedBook.getIsbn()
        );

        verify(bookRepository).save(existingBook);
    }

    // TEST 4: Reject another book's ISBN
    @Test
    void updateBook_rejectsDuplicateIsbn() {

        Book existingBook = createSampleBook();

        UpdateBookRequest request =
                createSampleRequest();

        // ISBN belonging to Clean Code
        request.setIsbn("9780132350884");

        when(bookRepository.findById(2L))
                .thenReturn(Optional.of(existingBook));

        when(bookRepository.existsByIsbnAndIdNot(
                "9780132350884",
                2L
        )).thenReturn(true);

        ResponseStatusException exception =
                assertThrows(
                        ResponseStatusException.class,
                        () -> bookService.updateBook(
                                2L,
                                request
                        )
                );

        assertEquals(
                HttpStatus.CONFLICT,
                exception.getStatusCode()
        );

        assertEquals(
                "A book with this ISBN already exists",
                exception.getReason()
        );

        // Ensure the original information is unchanged
        assertEquals(
                "Effective Java",
                existingBook.getTitle()
        );

        assertEquals(
                "9780134685991",
                existingBook.getIsbn()
        );

        assertEquals(
                "Original Java programming book",
                existingBook.getDescription()
        );

        // Rejected updates must never be saved
        verify(bookRepository, never())
                .save(any(Book.class));
    }

    // TEST 5: Reject updates to nonexistent books
    @Test
    void updateBook_rejectsNonexistentBook() {

        UpdateBookRequest request =
                createSampleRequest();

        when(bookRepository.findById(99999L))
                .thenReturn(Optional.empty());

        ResponseStatusException exception =
                assertThrows(
                        ResponseStatusException.class,
                        () -> bookService.updateBook(
                                99999L,
                                request
                        )
                );

        assertEquals(
                HttpStatus.NOT_FOUND,
                exception.getStatusCode()
        );

        assertEquals(
                "Book not found with ID: 99999",
                exception.getReason()
        );

        verify(bookRepository, never())
                .existsByIsbnAndIdNot(
                        request.getIsbn(),
                        99999L
                );

        verify(bookRepository, never())
                .save(any(Book.class));
    }

    // Helper: Create a sample existing book
    private Book createSampleBook() {

        Book book = new Book();

        book.setTitle("Effective Java");

        book.setIsbn("9780134685991");

        book.setDescription(
                "Original Java programming book"
        );

        return book;
    }

    // Helper: Create a sample update request
    private UpdateBookRequest createSampleRequest() {

        UpdateBookRequest request =
                new UpdateBookRequest();

        request.setTitle(
                "Effective Java - Third Edition"
        );

        request.setIsbn("9780134685991");

        request.setDescription(
                "Updated Java programming guide"
        );

        return request;
    }
}
