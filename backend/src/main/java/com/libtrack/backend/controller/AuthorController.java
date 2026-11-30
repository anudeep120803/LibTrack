
package com.libtrack.backend.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;

import com.libtrack.backend.dto.request.CreateAuthorRequest;
import com.libtrack.backend.dto.request.UpdateAuthorRequest;
import com.libtrack.backend.entity.Author;
import com.libtrack.backend.service.AuthorService;

@RestController
@RequestMapping("/api/v1/authors")
public class AuthorController {

    private final AuthorService authorService;

    public AuthorController(
            AuthorService authorService) {

        this.authorService = authorService;
    }

    // Retrieve all authors
    @GetMapping
    public List<Author> getAllAuthors() {

        return authorService.getAllAuthors();
    }

    // Retrieve author by ID
    @GetMapping("/{id}")
    public ResponseEntity<Author> getAuthorById(
            @PathVariable("id") Long id) {

        return ResponseEntity.ok(
                authorService.getAuthorById(id)
        );
    }

    // Create author
    @PostMapping
    public ResponseEntity<Author> createAuthor(
            @Valid @RequestBody
            CreateAuthorRequest request) {

        Author author =
                authorService.createAuthor(request);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(author);
    }

    // Update author
    @PutMapping("/{id}")
    public ResponseEntity<Author> updateAuthor(
            @PathVariable("id") Long id,
            @Valid @RequestBody
            UpdateAuthorRequest request) {

        Author author =
                authorService.updateAuthor(id, request);

        return ResponseEntity.ok(author);
    }

    // Delete author
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteAuthor(
            @PathVariable("id") Long id) {

        authorService.deleteAuthor(id);

        return ResponseEntity
                .noContent()
                .build();
    }
}
