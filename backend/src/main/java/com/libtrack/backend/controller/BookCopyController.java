
package com.libtrack.backend.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;

import com.libtrack.backend.dto.request.CreateBookCopyRequest;
import com.libtrack.backend.dto.response.BookCopyResponse;
import com.libtrack.backend.dto.response.InventoryResponse;
import com.libtrack.backend.service.BookCopyService;

@RestController
@RequestMapping("/api/v1")
public class BookCopyController {

    private final BookCopyService bookCopyService;

    public BookCopyController(
            BookCopyService bookCopyService) {

        this.bookCopyService = bookCopyService;
    }

    // Create physical copy
    @PostMapping("/inventory/copies")
    public ResponseEntity<BookCopyResponse> createBookCopy(
            @Valid @RequestBody
            CreateBookCopyRequest request) {

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(bookCopyService.createBookCopy(request));
    }

    // Retrieve individual physical copy
    @GetMapping("/inventory/copies/{id}")
    public BookCopyResponse getBookCopyById(
            @PathVariable("id") Long id) {

        return bookCopyService.getBookCopyById(id);
    }

    // Retrieve all copies belonging to a book
    @GetMapping("/inventory/books/{bookId}/copies")
    public List<BookCopyResponse> getCopiesByBookId(
            @PathVariable("bookId") Long bookId) {

        return bookCopyService.getCopiesByBookId(bookId);
    }

    // Public availability statistics
    @GetMapping("/books/{bookId}/availability")
    public InventoryResponse getInventory(
            @PathVariable("bookId") Long bookId) {

        return bookCopyService.getInventory(bookId);
    }
}
