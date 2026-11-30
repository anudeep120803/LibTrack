
package com.libtrack.backend.service;

import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import com.libtrack.backend.entity.Book;
import com.libtrack.backend.repository.BookRepository;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class BookInventoryProtectionTest {

    @Mock
    private BookRepository bookRepository;

    @InjectMocks
    private BookService bookService;

    @Test
    void deleteBook_rejectsBookWithDependentRecords() {

        Book book = new Book();

        book.setId(1L);

        book.setTitle("Clean Code");

        when(bookRepository.findById(1L))
                .thenReturn(Optional.of(book));

        doThrow(
                new DataIntegrityViolationException(
                        "Foreign key constraint violation"
                )
        ).when(bookRepository).flush();

        ResponseStatusException exception =
                assertThrows(
                        ResponseStatusException.class,
                        () -> bookService.deleteBook(1L)
                );

        assertEquals(
                HttpStatus.CONFLICT,
                exception.getStatusCode()
        );

        assertEquals(
                "Cannot delete a book that has physical copies "
                + "or other dependent records",
                exception.getReason()
        );

        verify(bookRepository).delete(book);

        verify(bookRepository).flush();
    }

    @Test
    void deleteBook_succeedsWithoutDependentRecords() {

        Book book = new Book();

        book.setId(10L);

        when(bookRepository.findById(10L))
                .thenReturn(Optional.of(book));

        assertDoesNotThrow(
                () -> bookService.deleteBook(10L)
        );

        verify(bookRepository).delete(book);

        verify(bookRepository).flush();
    }
}
