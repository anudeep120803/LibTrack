
package com.libtrack.backend.dto.request;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public class CreateBookCopyRequest {

    @NotNull(message = "Book ID is required")
    @Positive(message = "Book ID must be positive")
    private Long bookId;

    @NotBlank(message = "Copy code is required")
    @Size(
        max = 50,
        message = "Copy code must not exceed 50 characters"
    )
    @Pattern(
        regexp = "^[a-zA-Z0-9-]+$",
        message = "Copy code must contain only letters, numbers and hyphens"
    )
    private String copyCode;

    public Long getBookId() {
        return bookId;
    }

    public void setBookId(Long bookId) {
        this.bookId = bookId;
    }

    public String getCopyCode() {
        return copyCode;
    }

    public void setCopyCode(String copyCode) {
        this.copyCode = copyCode;
    }
}
