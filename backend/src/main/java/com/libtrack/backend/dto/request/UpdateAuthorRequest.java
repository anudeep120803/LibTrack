
package com.libtrack.backend.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class UpdateAuthorRequest {

    @NotBlank(message = "Author name is required")
    @Size(
        max = 150,
        message = "Author name must not exceed 150 characters"
    )
    private String name;

    @Size(
        max = 2000,
        message = "Biography must not exceed 2000 characters"
    )
    private String biography;

    public String getName() {

        return name;
    }

    public void setName(String name) {

        this.name = name;
    }

    public String getBiography() {

        return biography;
    }

    public void setBiography(String biography) {

        this.biography = biography;
    }
}
