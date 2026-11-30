
package com.libtrack.backend.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import org.springframework.data.repository.query.Param;

import com.libtrack.backend.entity.Book;

public interface BookRepository
        extends JpaRepository<Book, Long> {

    // Check whether an ISBN already exists
    boolean existsByIsbn(String isbn);

    // Check whether another book uses the ISBN
    boolean existsByIsbnAndIdNot(
            String isbn,
            Long id
    );

    // Search books by title or ISBN
    @Query("""
            SELECT b
            FROM Book b
            WHERE (
                :search = ''
                OR LOWER(b.title) LIKE
                    LOWER(CONCAT('%', :search, '%'))
                OR b.isbn LIKE
                    CONCAT('%', :search, '%')
            )
            """)
    Page<Book> searchBooks(
            @Param("search") String search,
            Pageable pageable
    );
}
