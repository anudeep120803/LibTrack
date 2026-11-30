
package com.libtrack.backend.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import com.libtrack.backend.dto.request.CreateBookRequest;
import com.libtrack.backend.entity.Book;
import com.libtrack.backend.repository.BookRepository;

@ExtendWith(MockitoExtension.class)
class BookServiceTest {

    @Mock
    private BookRepository bookRepository;

    @InjectMocks
    private BookService bookService;

    // TEST 1: Find an existing book
    @Test
    void getBookById_whenBookExists_returnsBook() {

        Book book = new Book();
        book.setId(1L);
        book.setTitle("Clean Code");
        book.setIsbn("9780132350884");

        when(bookRepository.findById(1L))
                .thenReturn(Optional.of(book));

        Book result = bookService.getBookById(1L);

        assertEquals(1L, result.getId());
        assertEquals("Clean Code", result.getTitle());
    }

    // TEST 2: Book does not exist
    @Test
    void getBookById_whenBookDoesNotExist_throws404() {

        when(bookRepository.findById(99999L))
                .thenReturn(Optional.empty());

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> bookService.getBookById(99999L)
        );

        assertEquals(
                HttpStatus.NOT_FOUND,
                exception.getStatusCode()
        );
    }

    // TEST 3: Create a book with a new ISBN
    @Test
    void createBook_whenValidRequest_savesBook() {

        CreateBookRequest request = new CreateBookRequest();
        request.setTitle("Effective Java");
        request.setIsbn("9780134685991");
        request.setDescription("A Java programming book");

        Book savedBook = new Book();
        savedBook.setId(2L);
        savedBook.setTitle("Effective Java");
        savedBook.setIsbn("9780134685991");
        savedBook.setDescription("A Java programming book");

        when(bookRepository.existsByIsbn("9780134685991"))
                .thenReturn(false);

        when(bookRepository.save(any(Book.class)))
                .thenReturn(savedBook);

        Book result = bookService.createBook(request);

        assertEquals(2L, result.getId());
        assertEquals("Effective Java", result.getTitle());
        assertEquals("9780134685991", result.getIsbn());

        verify(bookRepository).save(any(Book.class));
    }

    // TEST 4: Reject a duplicate ISBN
    @Test
    void createBook_whenIsbnAlreadyExists_throws409() {

        CreateBookRequest request = new CreateBookRequest();
        request.setTitle("Clean Code");
        request.setIsbn("9780132350884");
        request.setDescription("Duplicate book");

        when(bookRepository.existsByIsbn("9780132350884"))
                .thenReturn(true);

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> bookService.createBook(request)
        );

        assertEquals(
                HttpStatus.CONFLICT,
                exception.getStatusCode()
        );

        verify(bookRepository, never()).save(any(Book.class));
    }
}
