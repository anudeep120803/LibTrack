
package com.libtrack.backend.dto.response;

import java.time.Instant;

import com.libtrack.backend.entity.BookCopyStatus;

public record BookCopyResponse(

        Long id,
        Long bookId,
        String bookTitle,
        String copyCode,
        BookCopyStatus status,
        Instant createdAt

) {
}
