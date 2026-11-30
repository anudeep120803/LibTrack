
package com.libtrack.backend.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public class UpdateBookRequest {

    @NotBlank(message = "Book title is required")
    @Size(
        max = 255,
        message = "Book title must not exceed 255 characters"
    )
    private String title;

    @NotBlank(message = "ISBN is required")
    @Pattern(
        regexp = "^(\\d{9}[\\dX]|\\d{13})$",
        message = "ISBN must be a valid 10 or 13 character format"
    )
    private String isbn;

    @Size(
        max = 255,
        message = "Description must not exceed 255 characters"
    )
    private String description;

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getIsbn() {
        return isbn;
    }

    public void setIsbn(String isbn) {
        this.isbn = isbn;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }
}
