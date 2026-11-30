
package com.libtrack.backend.dto.request;

import java.util.Set;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public class BookRelationshipsRequest {

    @NotNull(message = "Author IDs are required")
    @Size(max = 50, message = "Maximum 50 authors allowed")
    private Set<
            @NotNull @Positive Long
            > authorIds;

    @NotNull(message = "Category IDs are required")
    @Size(max = 50, message = "Maximum 50 categories allowed")
    private Set<
            @NotNull @Positive Long
            > categoryIds;

    public Set<Long> getAuthorIds() {
        return authorIds;
    }

    public void setAuthorIds(Set<Long> authorIds) {
        this.authorIds = authorIds;
    }

    public Set<Long> getCategoryIds() {
        return categoryIds;
    }

    public void setCategoryIds(Set<Long> categoryIds) {
        this.categoryIds = categoryIds;
    }
}
