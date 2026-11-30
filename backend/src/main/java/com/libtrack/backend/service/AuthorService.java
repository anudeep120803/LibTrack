
package com.libtrack.backend.service;

import java.util.List;

import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.libtrack.backend.dto.request.CreateAuthorRequest;
import com.libtrack.backend.dto.request.UpdateAuthorRequest;
import com.libtrack.backend.entity.Author;
import com.libtrack.backend.repository.AuthorRepository;
import org.springframework.dao.DataIntegrityViolationException;

@Service
public class AuthorService {

    private final AuthorRepository authorRepository;

    public AuthorService(
            AuthorRepository authorRepository) {

        this.authorRepository = authorRepository;
    }

    // Retrieve all authors
    @Transactional(readOnly = true)
    public List<Author> getAllAuthors() {

        return authorRepository.findAll(
                Sort.by("name").ascending()
                    .and(Sort.by("id").ascending())
        );
    }

    // Retrieve author by ID
    @Transactional(readOnly = true)
    public Author getAuthorById(Long id) {

        return authorRepository.findById(id)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Author not found with ID: " + id
                        )
                );
    }

    // Create a new author
    @Transactional
    public Author createAuthor(
            CreateAuthorRequest request) {

        Author author = new Author();

        author.setName(
                request.getName().trim()
        );

        author.setBiography(
                normalizeBiography(
                        request.getBiography()
                )
        );

        return authorRepository.save(author);
    }

    // Update an existing author
    @Transactional
    public Author updateAuthor(
            Long id,
            UpdateAuthorRequest request) {

        Author author = getAuthorById(id);

        author.setName(
                request.getName().trim()
        );

        author.setBiography(
                normalizeBiography(
                        request.getBiography()
                )
        );

        return authorRepository.save(author);
    }

    // Delete an existing author
    
    @Transactional
    public void deleteAuthor(Long id) {

    Author author = getAuthorById(id);

    try {

        authorRepository.delete(author);

        authorRepository.flush();

    } catch (DataIntegrityViolationException exception) {

        throw new ResponseStatusException(
                HttpStatus.CONFLICT,
                "Cannot delete an author that is linked to books",
                exception
        );
    }
}


    // Normalize optional biography
    private String normalizeBiography(
            String biography) {

        if (biography == null
                || biography.isBlank()) {

            return null;
        }

        return biography.trim();
    }
}
