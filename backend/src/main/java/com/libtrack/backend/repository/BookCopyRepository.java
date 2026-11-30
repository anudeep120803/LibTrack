
package com.libtrack.backend.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.libtrack.backend.entity.BookCopy;
import com.libtrack.backend.entity.BookCopyStatus;

public interface BookCopyRepository
        extends JpaRepository<BookCopy, Long> {

    boolean existsByCopyCode(String copyCode);

    boolean existsByBook_Id(Long bookId);

    List<BookCopy> findByBook_IdOrderByIdAsc(
            Long bookId
    );

    long countByBook_Id(Long bookId);

    long countByBook_IdAndStatus(
            Long bookId,
            BookCopyStatus status
    );
}
