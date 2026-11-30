
package com.libtrack.backend.service;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import com.libtrack.backend.dto.request.CreateBookCopyRequest;
import com.libtrack.backend.dto.response.BookCopyResponse;
import com.libtrack.backend.dto.response.InventoryResponse;
import com.libtrack.backend.entity.Book;
import com.libtrack.backend.entity.BookCopy;
import com.libtrack.backend.entity.BookCopyStatus;
import com.libtrack.backend.repository.BookCopyRepository;
import com.libtrack.backend.repository.BookRepository;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class BookCopyServiceTest {

    @Mock
    private BookCopyRepository bookCopyRepository;

    @Mock
    private BookRepository bookRepository;

    @InjectMocks
    private BookCopyService bookCopyService;

    // Test 1: Successfully create a physical copy
    @Test
    void createBookCopy_createsAvailableCopy() {

        Book book = createBook();

        CreateBookCopyRequest request =
                createRequest("cc-001");

        when(bookRepository.findById(1L))
                .thenReturn(Optional.of(book));

        when(bookCopyRepository.existsByCopyCode("CC-001"))
                .thenReturn(false);

        when(bookCopyRepository.saveAndFlush(
                any(BookCopy.class)))
                .thenAnswer(invocation -> {

                    BookCopy copy = invocation.getArgument(0);

                    copy.setId(1L);

                    return copy;
                });

        BookCopyResponse response =
                bookCopyService.createBookCopy(request);

        assertEquals(1L, response.id());

        assertEquals(1L, response.bookId());

        assertEquals("Clean Code", response.bookTitle());

        assertEquals("CC-001", response.copyCode());

        assertEquals(
                BookCopyStatus.AVAILABLE,
                response.status()
        );

        verify(bookCopyRepository)
                .saveAndFlush(any(BookCopy.class));
    }

    // Test 2: Reject nonexistent book ID
    @Test
    void createBookCopy_rejectsMissingBook() {

        CreateBookCopyRequest request =
                createRequest("CC-001");

        when(bookRepository.findById(1L))
                .thenReturn(Optional.empty());

        ResponseStatusException exception =
                assertThrows(
                        ResponseStatusException.class,
                        () -> bookCopyService.createBookCopy(request)
                );

        assertEquals(
                HttpStatus.NOT_FOUND,
                exception.getStatusCode()
        );

        verify(bookCopyRepository, never())
                .saveAndFlush(any(BookCopy.class));
    }

    // Test 3: Reject duplicate copy codes
    @Test
    void createBookCopy_rejectsDuplicateCode() {

        Book book = createBook();

        CreateBookCopyRequest request =
                createRequest("cc-001");

        when(bookRepository.findById(1L))
                .thenReturn(Optional.of(book));

        when(bookCopyRepository.existsByCopyCode("CC-001"))
                .thenReturn(true);

        ResponseStatusException exception =
                assertThrows(
                        ResponseStatusException.class,
                        () -> bookCopyService.createBookCopy(request)
                );

        assertEquals(
                HttpStatus.CONFLICT,
                exception.getStatusCode()
        );

        verify(bookCopyRepository, never())
                .saveAndFlush(any(BookCopy.class));
    }

    // Test 4: Handle database constraint conflicts
    @Test
    void createBookCopy_handlesDatabaseConflict() {

        Book book = createBook();

        CreateBookCopyRequest request =
                createRequest("CC-001");

        when(bookRepository.findById(1L))
                .thenReturn(Optional.of(book));

        when(bookCopyRepository.existsByCopyCode("CC-001"))
                .thenReturn(false);

        when(bookCopyRepository.saveAndFlush(
                any(BookCopy.class)))
                .thenThrow(
                        new DataIntegrityViolationException(
                                "Duplicate copy code"
                        )
                );

        ResponseStatusException exception =
                assertThrows(
                        ResponseStatusException.class,
                        () -> bookCopyService.createBookCopy(request)
                );

        assertEquals(
                HttpStatus.CONFLICT,
                exception.getStatusCode()
        );
    }

    // Test 5: Retrieve an individual copy
    @Test
    void getBookCopyById_returnsCopy() {

        BookCopy copy = createCopy();

        when(bookCopyRepository.findById(1L))
                .thenReturn(Optional.of(copy));

        BookCopyResponse response =
                bookCopyService.getBookCopyById(1L);

        assertEquals(1L, response.id());

        assertEquals("CC-001", response.copyCode());

        assertEquals(
                BookCopyStatus.AVAILABLE,
                response.status()
        );
    }

    // Test 6: Reject nonexistent physical copy
    @Test
    void getBookCopyById_rejectsMissingCopy() {

        when(bookCopyRepository.findById(999L))
                .thenReturn(Optional.empty());

        ResponseStatusException exception =
                assertThrows(
                        ResponseStatusException.class,
                        () -> bookCopyService.getBookCopyById(999L)
                );

        assertEquals(
                HttpStatus.NOT_FOUND,
                exception.getStatusCode()
        );
    }

    // Test 7: Retrieve copies belonging to a book
    @Test
    void getCopiesByBookId_returnsCopies() {

        Book book = createBook();

        BookCopy copy = createCopy();

        when(bookRepository.findById(1L))
                .thenReturn(Optional.of(book));

        when(bookCopyRepository
                .findByBook_IdOrderByIdAsc(1L))
                .thenReturn(List.of(copy));

        List<BookCopyResponse> response =
                bookCopyService.getCopiesByBookId(1L);

        assertEquals(1, response.size());

        assertEquals(
                "CC-001",
                response.get(0).copyCode()
        );
    }

    // Test 8: Verify inventory statistics
    @Test
    void getInventory_returnsCorrectCounts() {

        Book book = createBook();

        when(bookRepository.findById(1L))
                .thenReturn(Optional.of(book));

        when(bookCopyRepository.countByBook_Id(1L))
                .thenReturn(5L);

        when(bookCopyRepository.countByBook_IdAndStatus(
                1L, BookCopyStatus.AVAILABLE))
                .thenReturn(2L);

        when(bookCopyRepository.countByBook_IdAndStatus(
                1L, BookCopyStatus.BORROWED))
                .thenReturn(1L);

        when(bookCopyRepository.countByBook_IdAndStatus(
                1L, BookCopyStatus.MAINTENANCE))
                .thenReturn(1L);

        when(bookCopyRepository.countByBook_IdAndStatus(
                1L, BookCopyStatus.LOST))
                .thenReturn(1L);

        InventoryResponse response =
                bookCopyService.getInventory(1L);

        assertEquals(1L, response.bookId());

        assertEquals("Clean Code", response.bookTitle());

        assertEquals(5L, response.totalCopies());

        assertEquals(2L, response.availableCopies());

        assertEquals(1L, response.borrowedCopies());

        assertEquals(1L, response.maintenanceCopies());

        assertEquals(1L, response.lostCopies());
    }

    // Helper method: Create sample book
    private Book createBook() {

        Book book = new Book();

        book.setId(1L);

        book.setTitle("Clean Code");

        book.setIsbn("9780132350884");

        book.setDescription("A programming book");

        return book;
    }

    // Helper method: Create request DTO
    private CreateBookCopyRequest createRequest(
            String copyCode) {

        CreateBookCopyRequest request =
                new CreateBookCopyRequest();

        request.setBookId(1L);

        request.setCopyCode(copyCode);

        return request;
    }

    // Helper method: Create physical copy
    private BookCopy createCopy() {

        BookCopy copy = new BookCopy();

        copy.setId(1L);

        copy.setBook(createBook());

        copy.setCopyCode("CC-001");

        copy.setStatus(BookCopyStatus.AVAILABLE);

        return copy;
    }
}
