
package com.libtrack.backend.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.libtrack.backend.entity.Loan;
import com.libtrack.backend.entity.LoanStatus;

public interface LoanRepository
        extends JpaRepository<Loan, Long> {

    List<Loan> findAllByOrderByBorrowedAtDescIdDesc();

    List<Loan> findByMember_EmailOrderByBorrowedAtDescIdDesc(
            String email
    );

    boolean existsByBookCopy_IdAndStatus(
            Long bookCopyId,
            LoanStatus status
    );
}
