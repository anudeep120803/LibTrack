
package com.libtrack.backend.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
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

import com.libtrack.backend.entity.Book;
import com.libtrack.backend.repository.BookRepository;

@ExtendWith(MockitoExtension.class)
class BookDeleteServiceTest {

    @Mock
    private BookRepository bookRepository;

    @InjectMocks
    private BookService bookService;

    // TEST 1: Successfully delete an existing book
    @Test
    void deleteBook_deletesExistingBook() {

        Book book = new Book();

        book.setTitle("Temporary Delete Test Book");

        book.setIsbn("9780000000002");

        book.setDescription(
                "Temporary record for testing deletion"
        );

        when(bookRepository.findById(4L))
                .thenReturn(Optional.of(book));

        bookService.deleteBook(4L);

        verify(bookRepository).findById(4L);

        verify(bookRepository).delete(book);
    }

    // TEST 2: Reject deletion of a nonexistent book
    @Test
    void deleteBook_rejectsNonexistentBook() {

        when(bookRepository.findById(99999L))
                .thenReturn(Optional.empty());

        ResponseStatusException exception =
                assertThrows(
                        ResponseStatusException.class,
                        () -> bookService.deleteBook(99999L)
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
                .delete(any(Book.class));
    }
}
