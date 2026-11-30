
package com.libtrack.backend.dto.response;

import java.time.Instant;

import com.libtrack.backend.entity.LoanStatus;

public record LoanResponse(

        Long id,
        Long memberId,
        String memberName,
        Long bookId,
        String bookTitle,
        Long bookCopyId,
        String copyCode,
        Instant borrowedAt,
        Instant dueAt,
        Instant returnedAt,
        LoanStatus status,
        boolean overdue

) {
}
