
package com.libtrack.backend.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;

import com.libtrack.backend.dto.request.BookRelationshipsRequest;
import com.libtrack.backend.dto.response.BookRelationshipsResponse;
import com.libtrack.backend.service.BookRelationshipService;

@RestController
@RequestMapping("/api/v1/books/{id}/relationships")
public class BookRelationshipController {

    private final BookRelationshipService relationshipService;

    public BookRelationshipController(
            BookRelationshipService relationshipService) {

        this.relationshipService = relationshipService;
    }

    // Retrieve authors and categories
    @GetMapping
    public BookRelationshipsResponse getRelationships(
            @PathVariable("id") Long id) {

        return relationshipService.getRelationships(id);
    }

    // Update authors and categories
    @PutMapping
    public BookRelationshipsResponse updateRelationships(
            @PathVariable("id") Long id,
            @Valid @RequestBody
            BookRelationshipsRequest request) {

        return relationshipService.updateRelationships(
                id,
                request
        );
    }
}
