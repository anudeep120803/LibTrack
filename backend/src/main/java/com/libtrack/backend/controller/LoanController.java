
package com.libtrack.backend.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;

import com.libtrack.backend.dto.request.BorrowBookRequest;
import com.libtrack.backend.dto.response.LoanResponse;
import com.libtrack.backend.service.LoanService;

@RestController
@RequestMapping("/api/v1/loans")
public class LoanController {

    private final LoanService loanService;

    public LoanController(LoanService loanService) {

        this.loanService = loanService;
    }

    // Staff: issue book
    @PostMapping
    public ResponseEntity<LoanResponse> borrowBook(
            @Valid @RequestBody
            BorrowBookRequest request) {

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(loanService.borrowBook(request));
    }

    // Staff: return book
    @PatchMapping("/{id}/return")
    public LoanResponse returnBook(
            @PathVariable("id") Long id) {

        return loanService.returnBook(id);
    }

    // Staff: view all loans
    @GetMapping
    public List<LoanResponse> getAllLoans() {

        return loanService.getAllLoans();
    }

    // Staff: view individual loan
    @GetMapping("/{id}")
    public LoanResponse getLoanById(
            @PathVariable("id") Long id) {

        return loanService.getLoanById(id);
    }

    // Member: view own borrowing history
    @GetMapping("/me")
    public List<LoanResponse> getMyLoans(
            Authentication authentication) {

        return loanService.getMyLoans(
                authentication.getName()
        );
    }
}
