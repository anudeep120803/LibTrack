
package com.libtrack.backend.service;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import com.libtrack.backend.dto.response.LoanResponse;
import com.libtrack.backend.dto.response.MemberDashboardResponse;
import com.libtrack.backend.dto.response.StaffDashboardResponse;

import com.libtrack.backend.entity.LoanStatus;
import com.libtrack.backend.entity.Role;
import com.libtrack.backend.entity.User;

import com.libtrack.backend.repository.DashboardRepository;
import com.libtrack.backend.repository.UserRepository;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class DashboardServiceTest {

    @Mock
    private DashboardRepository dashboardRepository;

    @Mock
    private LoanService loanService;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private DashboardService dashboardService;

    // Test 1: Staff dashboard statistics
    @Test
    void getStaffDashboard_returnsStatistics() {

        StaffDashboardResponse expected =
                new StaffDashboardResponse(
                        3, 4, 3,
                        2, 1,
                        6, 6, 0, 0, 0,
                        1, 0, 1, 0
                );

        when(dashboardRepository.getStaffStatistics(
                any(Instant.class)))
                .thenReturn(expected);

        StaffDashboardResponse response =
                dashboardService.getStaffDashboard();

        assertEquals(3, response.totalBooks());
        assertEquals(6, response.totalCopies());
        assertEquals(6, response.availableCopies());
        assertEquals(1, response.returnedLoans());
        assertEquals(0, response.overdueLoans());

        verify(dashboardRepository)
                .getStaffStatistics(any(Instant.class));
    }

    // Test 2: Member dashboard statistics
    @Test
    void getMemberDashboard_returnsCorrectCounts() {

        User member = createMember();

        when(userRepository.findByEmail(
                "rahul@example.com"))
                .thenReturn(Optional.of(member));

        when(loanService.getMyLoans(
                "rahul@example.com"))
                .thenReturn(List.of(

                        createLoan(
                                1L,
                                LoanStatus.RETURNED,
                                false
                        ),

                        createLoan(
                                2L,
                                LoanStatus.BORROWED,
                                false
                        ),

                        createLoan(
                                3L,
                                LoanStatus.BORROWED,
                                true
                        )
                ));

        MemberDashboardResponse response =
                dashboardService.getMemberDashboard(
                        "rahul@example.com"
                );

        assertEquals(3, response.totalLoans());
        assertEquals(2, response.activeLoans());
        assertEquals(1, response.returnedLoans());
        assertEquals(1, response.overdueLoans());
        assertEquals(3, response.recentLoans().size());
    }

    // Test 3: Member without borrowing history
    @Test
    void getMemberDashboard_handlesEmptyHistory() {

        when(userRepository.findByEmail(
                "rahul@example.com"))
                .thenReturn(Optional.of(createMember()));

        when(loanService.getMyLoans(
                "rahul@example.com"))
                .thenReturn(List.of());

        MemberDashboardResponse response =
                dashboardService.getMemberDashboard(
                        "rahul@example.com"
                );

        assertEquals(0, response.totalLoans());
        assertEquals(0, response.activeLoans());
        assertEquals(0, response.returnedLoans());
        assertEquals(0, response.overdueLoans());

        assertTrue(response.recentLoans().isEmpty());
    }

    // Test 4: Reject disabled member
    @Test
    void getMemberDashboard_rejectsDisabledMember() {

        User member = createMember();

        member.setEnabled(false);

        when(userRepository.findByEmail(
                "rahul@example.com"))
                .thenReturn(Optional.of(member));

        ResponseStatusException exception =
                assertThrows(
                        ResponseStatusException.class,

                        () -> dashboardService
                                .getMemberDashboard(
                                        "rahul@example.com"
                                )
                );

        assertEquals(
                HttpStatus.FORBIDDEN,
                exception.getStatusCode()
        );

        verifyNoInteractions(loanService);
    }

    // Test 5: Reject missing member
    @Test
    void getMemberDashboard_rejectsMissingMember() {

        when(userRepository.findByEmail(
                "rahul@example.com"))
                .thenReturn(Optional.empty());

        ResponseStatusException exception =
                assertThrows(
                        ResponseStatusException.class,

                        () -> dashboardService
                                .getMemberDashboard(
                                        "rahul@example.com"
                                )
                );

        assertEquals(
                HttpStatus.NOT_FOUND,
                exception.getStatusCode()
        );

        verifyNoInteractions(loanService);
    }

    // Test 6: Reject non-member account
    @Test
    void getMemberDashboard_rejectsNonMember() {

        User member = createMember();

        member.getRoles().clear();
        member.getRoles().add(new Role("ADMIN"));

        when(userRepository.findByEmail(
                "rahul@example.com"))
                .thenReturn(Optional.of(member));

        ResponseStatusException exception =
                assertThrows(
                        ResponseStatusException.class,

                        () -> dashboardService
                                .getMemberDashboard(
                                        "rahul@example.com"
                                )
                );

        assertEquals(
                HttpStatus.FORBIDDEN,
                exception.getStatusCode()
        );

        verifyNoInteractions(loanService);
    }

    // Test 7: Limit recent history to five loans
    @Test
    void getMemberDashboard_limitsRecentLoans() {

        when(userRepository.findByEmail(
                "rahul@example.com"))
                .thenReturn(Optional.of(createMember()));

        when(loanService.getMyLoans(
                "rahul@example.com"))
                .thenReturn(List.of(
                        createLoan(6L, LoanStatus.RETURNED, false),
                        createLoan(5L, LoanStatus.RETURNED, false),
                        createLoan(4L, LoanStatus.RETURNED, false),
                        createLoan(3L, LoanStatus.RETURNED, false),
                        createLoan(2L, LoanStatus.RETURNED, false),
                        createLoan(1L, LoanStatus.RETURNED, false)
                ));

        MemberDashboardResponse response =
                dashboardService.getMemberDashboard(
                        "rahul@example.com"
                );

        assertEquals(6, response.totalLoans());
        assertEquals(5, response.recentLoans().size());
        assertEquals(6L, response.recentLoans().get(0).id());
    }

    // Helper: Create sample member
    private User createMember() {

        User member = new User();

        member.setId(1L);
        member.setFullName("Rahul Kumar");
        member.setEmail("rahul@example.com");
        member.setEnabled(true);

        member.getRoles().add(new Role("MEMBER"));

        return member;
    }

    // Helper: Create sample loan response
    private LoanResponse createLoan(
            Long id,
            LoanStatus status,
            boolean overdue) {

        Instant now = Instant.now();

        Instant dueAt = overdue
                ? now.minusSeconds(86400)
                : now.plusSeconds(86400);

        return new LoanResponse(

                id,
                1L,
                "Rahul Kumar",
                1L,
                "Clean Code",
                1L,
                "CC-001",

                now.minusSeconds(172800),
                dueAt,

                status == LoanStatus.RETURNED
                        ? now
                        : null,

                status,
                overdue
        );
    }
}
