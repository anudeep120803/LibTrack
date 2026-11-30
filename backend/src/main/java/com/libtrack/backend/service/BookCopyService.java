
package com.libtrack.backend.service;

import java.util.List;
import java.util.Locale;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.libtrack.backend.dto.request.CreateBookCopyRequest;
import com.libtrack.backend.dto.response.BookCopyResponse;
import com.libtrack.backend.dto.response.InventoryResponse;
import com.libtrack.backend.entity.Book;
import com.libtrack.backend.entity.BookCopy;
import com.libtrack.backend.entity.BookCopyStatus;
import com.libtrack.backend.repository.BookCopyRepository;
import com.libtrack.backend.repository.BookRepository;

@Service
public class BookCopyService {

    private final BookCopyRepository bookCopyRepository;

    private final BookRepository bookRepository;

    public BookCopyService(
            BookCopyRepository bookCopyRepository,
            BookRepository bookRepository) {

        this.bookCopyRepository = bookCopyRepository;

        this.bookRepository = bookRepository;
    }

    // Create a physical book copy
    @Transactional
    public BookCopyResponse createBookCopy(
            CreateBookCopyRequest request) {

        Book book = findBook(request.getBookId());

        // Normalize the copy code
        String copyCode = request.getCopyCode()
                .trim()
                .toUpperCase(Locale.ROOT);

        // Prevent duplicate copy codes
        if (bookCopyRepository.existsByCopyCode(copyCode)) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "A book copy with this code already exists"
            );
        }

        // Create the new physical copy
        BookCopy bookCopy = new BookCopy();

        bookCopy.setBook(book);

        bookCopy.setCopyCode(copyCode);

        bookCopy.setStatus(BookCopyStatus.AVAILABLE);

        try {

            BookCopy savedCopy =
                    bookCopyRepository.saveAndFlush(bookCopy);

            return toResponse(savedCopy);

        } catch (DataIntegrityViolationException exception) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Book copy violates a database constraint",
                    exception
            );
        }
    }

    // Retrieve a physical copy by ID
    @Transactional(readOnly = true)
    public BookCopyResponse getBookCopyById(Long copyId) {

        BookCopy bookCopy = bookCopyRepository
                .findById(copyId)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Book copy not found with ID: " + copyId
                        )
                );

        return toResponse(bookCopy);
    }

    // Retrieve all physical copies of a book
    @Transactional(readOnly = true)
    public List<BookCopyResponse> getCopiesByBookId(
            Long bookId) {

        findBook(bookId);

        return bookCopyRepository
                .findByBook_IdOrderByIdAsc(bookId)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    // Retrieve inventory statistics for a book
    @Transactional(
        readOnly = true,
        isolation = Isolation.REPEATABLE_READ
    )
    public InventoryResponse getInventory(Long bookId) {

        Book book = findBook(bookId);

        long totalCopies =
                bookCopyRepository.countByBook_Id(bookId);

        long availableCopies =
                bookCopyRepository.countByBook_IdAndStatus(
                        bookId,
                        BookCopyStatus.AVAILABLE
                );

        long borrowedCopies =
                bookCopyRepository.countByBook_IdAndStatus(
                        bookId,
                        BookCopyStatus.BORROWED
                );

        long maintenanceCopies =
                bookCopyRepository.countByBook_IdAndStatus(
                        bookId,
                        BookCopyStatus.MAINTENANCE
                );

        long lostCopies =
                bookCopyRepository.countByBook_IdAndStatus(
                        bookId,
                        BookCopyStatus.LOST
                );

        return new InventoryResponse(
                book.getId(),
                book.getTitle(),
                totalCopies,
                availableCopies,
                borrowedCopies,
                maintenanceCopies,
                lostCopies
        );
    }

    // Find a book or return 404
    private Book findBook(Long bookId) {

        return bookRepository.findById(bookId)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Book not found with ID: " + bookId
                        )
                );
    }

    // Convert entity to response DTO
    private BookCopyResponse toResponse(BookCopy bookCopy) {

        return new BookCopyResponse(
                bookCopy.getId(),
                bookCopy.getBook().getId(),
                bookCopy.getBook().getTitle(),
                bookCopy.getCopyCode(),
                bookCopy.getStatus(),
                bookCopy.getCreatedAt()
        );
    }
}
