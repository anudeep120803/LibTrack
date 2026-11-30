
package com.libtrack.backend.service;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.libtrack.backend.dto.request.BorrowBookRequest;
import com.libtrack.backend.dto.response.LoanResponse;
import com.libtrack.backend.entity.BookCopy;
import com.libtrack.backend.entity.BookCopyStatus;
import com.libtrack.backend.entity.Loan;
import com.libtrack.backend.entity.LoanStatus;
import com.libtrack.backend.entity.User;
import com.libtrack.backend.repository.BookCopyRepository;
import com.libtrack.backend.repository.LoanRepository;
import com.libtrack.backend.repository.UserRepository;

@Service
public class LoanService {

    private static final int LOAN_PERIOD_DAYS = 14;

    private final LoanRepository loanRepository;

    private final BookCopyRepository bookCopyRepository;

    private final UserRepository userRepository;

    public LoanService(
            LoanRepository loanRepository,
            BookCopyRepository bookCopyRepository,
            UserRepository userRepository) {

        this.loanRepository = loanRepository;
        this.bookCopyRepository = bookCopyRepository;
        this.userRepository = userRepository;
    }

    // Issue a physical book copy to a member
    @Transactional
    public LoanResponse borrowBook(BorrowBookRequest request) {

        User member = userRepository
                .findById(request.getMemberId())
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Member not found with ID: "
                                + request.getMemberId()
                        )
                );

        // Only enabled members can borrow
        if (!member.isEnabled()) {

            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Disabled accounts cannot borrow books"
            );
        }

        boolean isMember = member.getRoles()
                .stream()
                .anyMatch(role ->
                        "MEMBER".equals(role.getName())
                );

        if (!isMember) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Only members can borrow books"
            );
        }

        // Retrieve requested physical copy
        BookCopy bookCopy = bookCopyRepository
                .findById(request.getBookCopyId())
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Book copy not found with ID: "
                                + request.getBookCopyId()
                        )
                );

        // Verify availability
        if (bookCopy.getStatus()
                != BookCopyStatus.AVAILABLE) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "This book copy is not available"
            );
        }

        // Additional active loan protection
        if (loanRepository.existsByBookCopy_IdAndStatus(
                bookCopy.getId(),
                LoanStatus.BORROWED)) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "This book copy already has an active loan"
            );
        }

        Instant borrowedAt = Instant.now();

        Instant dueAt = borrowedAt.plus(
                LOAN_PERIOD_DAYS,
                ChronoUnit.DAYS
        );

        Loan loan = new Loan();

        loan.setMember(member);
        loan.setBookCopy(bookCopy);
        loan.setBorrowedAt(borrowedAt);
        loan.setDueAt(dueAt);
        loan.setStatus(LoanStatus.BORROWED);

        try {

            // Update inventory using optimistic locking
            bookCopy.setStatus(BookCopyStatus.BORROWED);

            bookCopyRepository.saveAndFlush(bookCopy);

            // Create the loan record
            Loan savedLoan =
                    loanRepository.saveAndFlush(loan);

            return toResponse(savedLoan);

        } catch (OptimisticLockingFailureException exception) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Book copy was modified by another request. "
                    + "Please try again",
                    exception
            );

        } catch (DataIntegrityViolationException exception) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Unable to create loan due to a database conflict",
                    exception
            );
        }
    }

    // Return a borrowed physical copy
    @Transactional
    public LoanResponse returnBook(Long loanId) {

        Loan loan = findLoan(loanId);

        // Prevent duplicate returns
        if (loan.getStatus() != LoanStatus.BORROWED) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "This loan has already been returned"
            );
        }

        BookCopy bookCopy = loan.getBookCopy();

        // Verify consistent inventory state
        if (bookCopy.getStatus()
                != BookCopyStatus.BORROWED) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Book copy status does not match the active loan"
            );
        }

        try {

            // Make the physical copy available again
            bookCopy.setStatus(BookCopyStatus.AVAILABLE);

            bookCopyRepository.saveAndFlush(bookCopy);

            // Preserve the loan history
            loan.setReturnedAt(Instant.now());

            loan.setStatus(LoanStatus.RETURNED);

            Loan returnedLoan =
                    loanRepository.saveAndFlush(loan);

            return toResponse(returnedLoan);

        } catch (OptimisticLockingFailureException exception) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Loan was modified by another request. "
                    + "Please try again",
                    exception
            );

        } catch (DataIntegrityViolationException exception) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Unable to return loan due to a database conflict",
                    exception
            );
        }
    }

    // Staff: retrieve all loan records
    @Transactional(readOnly = true)
    public List<LoanResponse> getAllLoans() {

        return loanRepository
                .findAllByOrderByBorrowedAtDescIdDesc()
                .stream()
                .map(this::toResponse)
                .toList();
    }

    // Staff: retrieve an individual loan
    @Transactional(readOnly = true)
    public LoanResponse getLoanById(Long loanId) {

        return toResponse(findLoan(loanId));
    }

    // Member: retrieve own borrowing history
    @Transactional(readOnly = true)
    public List<LoanResponse> getMyLoans(String email) {

        return loanRepository
                .findByMember_EmailOrderByBorrowedAtDescIdDesc(email)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    // Find loan or return 404
    private Loan findLoan(Long loanId) {

        return loanRepository.findById(loanId)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Loan not found with ID: " + loanId
                        )
                );
    }

    // Convert Loan entity to response DTO
    private LoanResponse toResponse(Loan loan) {

        boolean overdue =
                loan.getStatus() == LoanStatus.BORROWED
                && Instant.now().isAfter(loan.getDueAt());

        return new LoanResponse(
                loan.getId(),
                loan.getMember().getId(),
                loan.getMember().getFullName(),
                loan.getBookCopy().getBook().getId(),
                loan.getBookCopy().getBook().getTitle(),
                loan.getBookCopy().getId(),
                loan.getBookCopy().getCopyCode(),
                loan.getBorrowedAt(),
                loan.getDueAt(),
                loan.getReturnedAt(),
                loan.getStatus(),
                overdue
        );
    }
}
