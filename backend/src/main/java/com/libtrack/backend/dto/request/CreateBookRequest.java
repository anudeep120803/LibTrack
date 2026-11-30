
package com.libtrack.backend.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public class CreateBookRequest {

    @NotBlank(message = "Book title is required")
    private String title;

    @NotBlank(message = "ISBN is required")
    @Pattern(
        regexp = "^(?:[0-9]{13}|[0-9]{9}[0-9Xx])$",
        message = "ISBN must be a valid 10 or 13 character format"
    )
    private String isbn;

    @Size(
        max = 1000,
        message = "Description must not exceed 1000 characters"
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
