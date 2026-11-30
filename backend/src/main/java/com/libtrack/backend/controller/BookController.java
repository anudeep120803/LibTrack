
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
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;

import com.libtrack.backend.dto.request.CreateBookRequest;
import com.libtrack.backend.dto.request.UpdateBookRequest;
import com.libtrack.backend.dto.response.PageResponse;

import com.libtrack.backend.entity.Book;
import com.libtrack.backend.service.BookService;

@RestController
@RequestMapping("/api/v1/books")
public class BookController {

    private final BookService bookService;

    public BookController(BookService bookService) {

        this.bookService = bookService;
    }

    // Retrieve all books using our existing API
    @GetMapping(params = {
        "!search",
        "!page",
        "!size",
        "!sortBy",
        "!direction"
    })
    public List<Book> getAllBooks() {

        return bookService.getAllBooks();
    }

    // Search, sort and paginate books
    @GetMapping
    public PageResponse<Book> searchBooks(

            @RequestParam(
                name = "page",
                defaultValue = "0"
            )
            int page,

            @RequestParam(
                name = "size",
                defaultValue = "10"
            )
            int size,

            @RequestParam(
                name = "sortBy",
                defaultValue = "id"
            )
            String sortBy,

            @RequestParam(
                name = "direction",
                defaultValue = "asc"
            )
            String direction,

            @RequestParam(
                name = "search",
                defaultValue = ""
            )
            String search) {

        return bookService.searchBooks(
                page,
                size,
                sortBy,
                direction,
                search
        );
    }

    // Retrieve a specific book by ID
    @GetMapping("/{id}")
    public ResponseEntity<Book> getBookById(
            @PathVariable("id") Long id) {

        return ResponseEntity.ok(
                bookService.getBookById(id)
        );
    }

    // Create a new book
    @PostMapping
    public ResponseEntity<Book> createBook(
            @Valid @RequestBody
            CreateBookRequest request) {

        Book savedBook =
                bookService.createBook(request);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(savedBook);
    }

    // Update an existing book
    @PutMapping("/{id}")
    public ResponseEntity<Book> updateBook(
            @PathVariable("id") Long id,
            @Valid @RequestBody
            UpdateBookRequest request) {

        Book updatedBook =
                bookService.updateBook(id, request);

        return ResponseEntity.ok(updatedBook);
    }

    // Delete an existing book
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteBook(
            @PathVariable("id") Long id) {

        bookService.deleteBook(id);

        return ResponseEntity
                .noContent()
                .build();
    }
}
