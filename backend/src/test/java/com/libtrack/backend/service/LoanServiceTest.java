
package com.libtrack.backend.service;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import com.libtrack.backend.dto.request.BorrowBookRequest;
import com.libtrack.backend.dto.response.LoanResponse;
import com.libtrack.backend.entity.Book;
import com.libtrack.backend.entity.BookCopy;
import com.libtrack.backend.entity.BookCopyStatus;
import com.libtrack.backend.entity.Loan;
import com.libtrack.backend.entity.LoanStatus;
import com.libtrack.backend.entity.Role;
import com.libtrack.backend.entity.User;
import com.libtrack.backend.repository.BookCopyRepository;
import com.libtrack.backend.repository.LoanRepository;
import com.libtrack.backend.repository.UserRepository;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class LoanServiceTest {

    @Mock
    private LoanRepository loanRepository;

    @Mock
    private BookCopyRepository bookCopyRepository;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private LoanService loanService;

    // Test 1: Successfully borrow a book
    @Test
    void borrowBook_createsLoan() {

        User member = createMember();
        BookCopy copy = createCopy();

        mockBorrowing(member, copy);

        when(loanRepository.saveAndFlush(any(Loan.class)))
                .thenAnswer(invocation -> {

                    Loan loan = invocation.getArgument(0);
                    loan.setId(1L);

                    return loan;
                });

        LoanResponse response =
                loanService.borrowBook(createRequest());

        assertEquals(1L, response.id());
        assertEquals(1L, response.memberId());
        assertEquals(1L, response.bookCopyId());
        assertEquals(LoanStatus.BORROWED, response.status());

        assertEquals(
                BookCopyStatus.BORROWED,
                copy.getStatus()
        );

        assertEquals(
                response.borrowedAt().plus(14, ChronoUnit.DAYS),
                response.dueAt()
        );

        assertNull(response.returnedAt());
        assertFalse(response.overdue());

        verify(bookCopyRepository).saveAndFlush(copy);
        verify(loanRepository).saveAndFlush(any(Loan.class));
    }

    // Test 2: Reject nonexistent member
    @Test
    void borrowBook_rejectsMissingMember() {

        when(userRepository.findById(1L))
                .thenReturn(Optional.empty());

        ResponseStatusException exception =
                assertThrows(
                        ResponseStatusException.class,
                        () -> loanService.borrowBook(createRequest())
                );

        assertEquals(
                HttpStatus.NOT_FOUND,
                exception.getStatusCode()
        );

        verifyNoInteractions(bookCopyRepository);
        verifyNoInteractions(loanRepository);
    }

    // Test 3: Reject disabled member
    @Test
    void borrowBook_rejectsDisabledMember() {

        User member = createMember();

        member.setEnabled(false);

        when(userRepository.findById(1L))
                .thenReturn(Optional.of(member));

        ResponseStatusException exception =
                assertThrows(
                        ResponseStatusException.class,
                        () -> loanService.borrowBook(createRequest())
                );

        assertEquals(
                HttpStatus.FORBIDDEN,
                exception.getStatusCode()
        );

        verifyNoInteractions(bookCopyRepository);
        verifyNoInteractions(loanRepository);
    }

    // Test 4: Reject non-member accounts
    @Test
    void borrowBook_rejectsNonMember() {

        User member = createMember();

        member.getRoles().clear();
        member.getRoles().add(new Role("ADMIN"));

        when(userRepository.findById(1L))
                .thenReturn(Optional.of(member));

        ResponseStatusException exception =
                assertThrows(
                        ResponseStatusException.class,
                        () -> loanService.borrowBook(createRequest())
                );

        assertEquals(
                HttpStatus.BAD_REQUEST,
                exception.getStatusCode()
        );

        verifyNoInteractions(bookCopyRepository);
        verifyNoInteractions(loanRepository);
    }

    // Test 5: Reject nonexistent physical copy
    @Test
    void borrowBook_rejectsMissingCopy() {

        when(userRepository.findById(1L))
                .thenReturn(Optional.of(createMember()));

        when(bookCopyRepository.findById(1L))
                .thenReturn(Optional.empty());

        ResponseStatusException exception =
                assertThrows(
                        ResponseStatusException.class,
                        () -> loanService.borrowBook(createRequest())
                );

        assertEquals(
                HttpStatus.NOT_FOUND,
                exception.getStatusCode()
        );

        verifyNoInteractions(loanRepository);
    }

    // Test 6: Reject unavailable physical copy
    @Test
    void borrowBook_rejectsUnavailableCopy() {

        BookCopy copy = createCopy();

        copy.setStatus(BookCopyStatus.BORROWED);

        when(userRepository.findById(1L))
                .thenReturn(Optional.of(createMember()));

        when(bookCopyRepository.findById(1L))
                .thenReturn(Optional.of(copy));

        ResponseStatusException exception =
                assertThrows(
                        ResponseStatusException.class,
                        () -> loanService.borrowBook(createRequest())
                );

        assertEquals(
                HttpStatus.CONFLICT,
                exception.getStatusCode()
        );

        verifyNoInteractions(loanRepository);
    }

    // Test 7: Reject duplicate active loan
    @Test
    void borrowBook_rejectsExistingActiveLoan() {

        BookCopy copy = createCopy();

        mockBorrowing(createMember(), copy);

        when(loanRepository.existsByBookCopy_IdAndStatus(
                1L, LoanStatus.BORROWED))
                .thenReturn(true);

        ResponseStatusException exception =
                assertThrows(
                        ResponseStatusException.class,
                        () -> loanService.borrowBook(createRequest())
                );

        assertEquals(
                HttpStatus.CONFLICT,
                exception.getStatusCode()
        );

        verify(loanRepository, never())
                .saveAndFlush(any(Loan.class));
    }

    // Test 8: Handle concurrent borrowing conflicts
    @Test
    void borrowBook_handlesOptimisticLockingConflict() {

        BookCopy copy = createCopy();

        mockBorrowing(createMember(), copy);

        when(bookCopyRepository.saveAndFlush(copy))
                .thenThrow(
                        new OptimisticLockingFailureException(
                                "Concurrent update"
                        )
                );

        ResponseStatusException exception =
                assertThrows(
                        ResponseStatusException.class,
                        () -> loanService.borrowBook(createRequest())
                );

        assertEquals(
                HttpStatus.CONFLICT,
                exception.getStatusCode()
        );

        verify(loanRepository, never())
                .saveAndFlush(any(Loan.class));
    }

    // Test 9: Successfully return a book
    @Test
    void returnBook_restoresAvailability() {

        Loan loan = createLoan();

        when(loanRepository.findById(1L))
                .thenReturn(Optional.of(loan));

        when(loanRepository.saveAndFlush(loan))
                .thenReturn(loan);

        LoanResponse response =
                loanService.returnBook(1L);

        assertEquals(
                LoanStatus.RETURNED,
                response.status()
        );

        assertEquals(
                BookCopyStatus.AVAILABLE,
                loan.getBookCopy().getStatus()
        );

        assertNotNull(response.returnedAt());
        assertFalse(response.overdue());

        verify(bookCopyRepository)
                .saveAndFlush(loan.getBookCopy());

        verify(loanRepository).saveAndFlush(loan);
    }

    // Test 10: Reject duplicate return
    @Test
    void returnBook_rejectsAlreadyReturnedLoan() {

        Loan loan = createLoan();

        loan.setStatus(LoanStatus.RETURNED);

        when(loanRepository.findById(1L))
                .thenReturn(Optional.of(loan));

        ResponseStatusException exception =
                assertThrows(
                        ResponseStatusException.class,
                        () -> loanService.returnBook(1L)
                );

        assertEquals(
                HttpStatus.CONFLICT,
                exception.getStatusCode()
        );

        verifyNoInteractions(bookCopyRepository);
    }

    // Test 11: Detect overdue loans
    @Test
    void getLoanById_detectsOverdueLoan() {

        Loan loan = createLoan();

        loan.setDueAt(
                Instant.now().minus(1, ChronoUnit.DAYS)
        );

        when(loanRepository.findById(1L))
                .thenReturn(Optional.of(loan));

        LoanResponse response =
                loanService.getLoanById(1L);

        assertTrue(response.overdue());
    }

    // Test 12: Retrieve member borrowing history
    @Test
    void getMyLoans_returnsMemberHistory() {

        Loan loan = createLoan();

        when(loanRepository
                .findByMember_EmailOrderByBorrowedAtDescIdDesc(
                        "rahul@example.com"))
                .thenReturn(List.of(loan));

        List<LoanResponse> response =
                loanService.getMyLoans("rahul@example.com");

        assertEquals(1, response.size());

        assertEquals(
                "Rahul Kumar",
                response.get(0).memberName()
        );

        verify(loanRepository)
                .findByMember_EmailOrderByBorrowedAtDescIdDesc(
                        "rahul@example.com"
                );
    }

    // Helper methods

    private User createMember() {

        User member = new User();

        member.setId(1L);
        member.setFullName("Rahul Kumar");
        member.setEmail("rahul@example.com");
        member.setEnabled(true);

        member.getRoles().add(new Role("MEMBER"));

        return member;
    }

    private BookCopy createCopy() {

        Book book = new Book();

        book.setId(1L);
        book.setTitle("Clean Code");
        book.setIsbn("9780132350884");

        BookCopy copy = new BookCopy();

        copy.setId(1L);
        copy.setBook(book);
        copy.setCopyCode("CC-001");
        copy.setStatus(BookCopyStatus.AVAILABLE);

        return copy;
    }

    private BorrowBookRequest createRequest() {

        BorrowBookRequest request =
                new BorrowBookRequest();

        request.setMemberId(1L);
        request.setBookCopyId(1L);

        return request;
    }

    private Loan createLoan() {

        BookCopy copy = createCopy();

        copy.setStatus(BookCopyStatus.BORROWED);

        Instant borrowedAt =
                Instant.now().minus(2, ChronoUnit.DAYS);

        Loan loan = new Loan();

        loan.setId(1L);
        loan.setMember(createMember());
        loan.setBookCopy(copy);
        loan.setBorrowedAt(borrowedAt);

        loan.setDueAt(
                borrowedAt.plus(14, ChronoUnit.DAYS)
        );

        loan.setStatus(LoanStatus.BORROWED);

        return loan;
    }

    private void mockBorrowing(
            User member,
            BookCopy copy) {

        when(userRepository.findById(1L))
                .thenReturn(Optional.of(member));

        when(bookCopyRepository.findById(1L))
                .thenReturn(Optional.of(copy));
    }
}
