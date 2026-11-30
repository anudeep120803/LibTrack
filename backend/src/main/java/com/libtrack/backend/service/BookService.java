
package com.libtrack.backend.service;

import java.util.List;
import java.util.Locale;
import java.util.Set;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.libtrack.backend.dto.request.CreateBookRequest;
import com.libtrack.backend.dto.request.UpdateBookRequest;
import com.libtrack.backend.dto.response.PageResponse;

import com.libtrack.backend.entity.Book;
import com.libtrack.backend.repository.BookRepository;

@Service
public class BookService {

    private final BookRepository bookRepository;

    private static final Set<String> ALLOWED_SORT_FIELDS =
            Set.of("id", "title", "isbn");

    public BookService(BookRepository bookRepository) {

        this.bookRepository = bookRepository;
    }

    // Retrieve all books
    public List<Book> getAllBooks() {

        return bookRepository.findAll();
    }

    // Retrieve a specific book by ID
    public Book getBookById(Long id) {

        return bookRepository.findById(id)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Book not found with ID: " + id
                        )
                );
    }

    // Create a new book
    @Transactional
    public Book createBook(CreateBookRequest request) {

        if (bookRepository.existsByIsbn(
                request.getIsbn())) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "A book with this ISBN already exists"
            );
        }

        Book book = new Book();

        book.setTitle(request.getTitle());

        book.setIsbn(request.getIsbn());

        book.setDescription(
                request.getDescription()
        );

        return bookRepository.save(book);
    }

    // Update an existing book
    @Transactional
    public Book updateBook(
            Long id,
            UpdateBookRequest request) {

        Book book = getBookById(id);

        if (bookRepository.existsByIsbnAndIdNot(
                request.getIsbn(),
                id)) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "A book with this ISBN already exists"
            );
        }

        book.setTitle(request.getTitle());

        book.setIsbn(request.getIsbn());

        book.setDescription(
                request.getDescription()
        );

        return bookRepository.save(book);
    }

    // Delete an existing book
    @Transactional
    public void deleteBook(Long id) {

        Book book = getBookById(id);

        try {

            bookRepository.delete(book);

            // Execute pending database changes immediately
            bookRepository.flush();

        } catch (DataIntegrityViolationException exception) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Cannot delete a book that has physical copies "
                    + "or other dependent records",
                    exception
            );
        }
    }

    // Search, sort and paginate books
    @Transactional(readOnly = true)
    public PageResponse<Book> searchBooks(
            int page,
            int size,
            String sortBy,
            String direction,
            String search) {

        // Validate page number
        if (page < 0) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Page number must not be negative"
            );
        }

        // Validate page size
        if (size < 1 || size > 100) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Page size must be between 1 and 100"
            );
        }

        // Validate sorting field
        if (sortBy == null
                || !ALLOWED_SORT_FIELDS.contains(sortBy)) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Sort field must be id, title or isbn"
            );
        }

        // Normalize sorting direction
        String normalizedDirection =
                direction == null
                        ? ""
                        : direction.trim()
                                .toLowerCase(Locale.ROOT);

        // Validate sorting direction
        if (!normalizedDirection.equals("asc")
                && !normalizedDirection.equals("desc")) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Sort direction must be asc or desc"
            );
        }

        // Normalize search text
        String normalizedSearch =
                search == null ? "" : search.trim();

        // Determine sorting direction
        Sort.Direction sortDirection =
                normalizedDirection.equals("asc")
                        ? Sort.Direction.ASC
                        : Sort.Direction.DESC;

        // Create sorting information
        Sort sort = Sort.by(sortDirection, sortBy);

        // Ensure stable ordering for duplicate values
        if (!sortBy.equals("id")) {

            sort = sort.and(
                    Sort.by(Sort.Direction.ASC, "id")
            );
        }

        // Create pagination information
        Pageable pageable = PageRequest.of(
                page,
                size,
                sort
        );

        // Retrieve matching books
        Page<Book> bookPage =
                bookRepository.searchBooks(
                        normalizedSearch,
                        pageable
                );

        // Convert to our reusable pagination response
        return new PageResponse<>(bookPage);
    }
}
