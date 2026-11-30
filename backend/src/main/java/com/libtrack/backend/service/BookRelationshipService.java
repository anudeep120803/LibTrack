
package com.libtrack.backend.service;

import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.libtrack.backend.dto.request.BookRelationshipsRequest;
import com.libtrack.backend.dto.response.BookRelationshipsResponse;
import com.libtrack.backend.entity.Author;
import com.libtrack.backend.entity.Book;
import com.libtrack.backend.entity.Category;
import com.libtrack.backend.repository.AuthorRepository;
import com.libtrack.backend.repository.BookRepository;
import com.libtrack.backend.repository.CategoryRepository;

@Service
public class BookRelationshipService {

    private final BookRepository bookRepository;
    private final AuthorRepository authorRepository;
    private final CategoryRepository categoryRepository;

    public BookRelationshipService(
            BookRepository bookRepository,
            AuthorRepository authorRepository,
            CategoryRepository categoryRepository) {

        this.bookRepository = bookRepository;
        this.authorRepository = authorRepository;
        this.categoryRepository = categoryRepository;
    }

    // Retrieve book relationships
    @Transactional(readOnly = true)
    public BookRelationshipsResponse getRelationships(Long bookId) {

        Book book = findBook(bookId);

        return toResponse(book);
    }

    // Replace author and category relationships
    @Transactional
    public BookRelationshipsResponse updateRelationships(
            Long bookId,
            BookRelationshipsRequest request) {

        Book book = findBook(bookId);

        Set<Long> authorIds = request.getAuthorIds();

        Set<Long> categoryIds = request.getCategoryIds();

        // Retrieve requested authors
        List<Author> authors =
                authorRepository.findAllById(authorIds);

        // Verify all author IDs exist
        if (authors.size() != authorIds.size()) {

            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "One or more authors were not found"
            );
        }

        // Retrieve requested categories
        List<Category> categories =
                categoryRepository.findAllById(categoryIds);

        // Verify all category IDs exist
        if (categories.size() != categoryIds.size()) {

            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "One or more categories were not found"
            );
        }

        // Replace existing associations
        book.setAuthors(new HashSet<>(authors));

        book.setCategories(new HashSet<>(categories));

        Book updatedBook = bookRepository.save(book);

        return toResponse(updatedBook);
    }

    // Find book or return 404
    private Book findBook(Long bookId) {

        return bookRepository.findById(bookId)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Book not found with ID: " + bookId
                        )
                );
    }

    // Convert entity into response DTO
    private BookRelationshipsResponse toResponse(Book book) {

        List<Author> authors = book.getAuthors()
                .stream()
                .sorted(Comparator.comparing(Author::getId))
                .toList();

        List<Category> categories = book.getCategories()
                .stream()
                .sorted(Comparator.comparing(Category::getId))
                .toList();

        return new BookRelationshipsResponse(
                book.getId(),
                book.getTitle(),
                authors,
                categories
        );
    }
}
