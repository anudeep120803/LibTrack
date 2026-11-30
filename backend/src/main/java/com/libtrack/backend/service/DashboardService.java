
package com.libtrack.backend.service;

import java.time.Instant;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.libtrack.backend.dto.response.LoanResponse;
import com.libtrack.backend.dto.response.MemberDashboardResponse;
import com.libtrack.backend.dto.response.StaffDashboardResponse;

import com.libtrack.backend.entity.LoanStatus;
import com.libtrack.backend.entity.User;

import com.libtrack.backend.repository.DashboardRepository;
import com.libtrack.backend.repository.UserRepository;

@Service
public class DashboardService {

    private final DashboardRepository dashboardRepository;

    private final LoanService loanService;

    private final UserRepository userRepository;

    public DashboardService(
            DashboardRepository dashboardRepository,
            LoanService loanService,
            UserRepository userRepository) {

        this.dashboardRepository = dashboardRepository;
        this.loanService = loanService;
        this.userRepository = userRepository;
    }

    // Staff dashboard statistics
    @Transactional(readOnly = true)
    public StaffDashboardResponse getStaffDashboard() {

        return dashboardRepository
                .getStaffStatistics(Instant.now());
    }

    // Personal dashboard for authenticated member
    @Transactional(readOnly = true)
    public MemberDashboardResponse getMemberDashboard(
            String email) {

        User member = userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Member account not found"
                        )
                );

        if (!member.isEnabled()) {

            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Member account is disabled"
            );
        }

        boolean isMember = member.getRoles()
                .stream()
                .anyMatch(role ->
                        "MEMBER".equals(role.getName())
                );

        if (!isMember) {

            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Only members can access this dashboard"
            );
        }

        List<LoanResponse> loans =
                loanService.getMyLoans(email);

        long totalLoans = loans.size();

        long activeLoans = loans.stream()
                .filter(loan ->
                        loan.status() == LoanStatus.BORROWED
                )
                .count();

        long returnedLoans = loans.stream()
                .filter(loan ->
                        loan.status() == LoanStatus.RETURNED
                )
                .count();

        long overdueLoans = loans.stream()
                .filter(LoanResponse::overdue)
                .count();

        // Latest five loans
        List<LoanResponse> recentLoans = loans.stream()
                .limit(5)
                .toList();

        return new MemberDashboardResponse(

                totalLoans,
                activeLoans,
                returnedLoans,
                overdueLoans,
                recentLoans
        );
    }
}
