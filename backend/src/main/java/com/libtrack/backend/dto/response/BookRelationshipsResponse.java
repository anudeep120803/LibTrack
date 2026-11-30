
package com.libtrack.backend.dto.response;

import java.util.List;

import com.libtrack.backend.entity.Author;
import com.libtrack.backend.entity.Category;

public record BookRelationshipsResponse(
        Long bookId,
        String title,
        List<Author> authors,
        List<Category> categories
) {
}
