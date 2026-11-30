
package com.libtrack.backend.controller;

import org.springframework.security.core.Authentication;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.libtrack.backend.dto.response.MemberDashboardResponse;
import com.libtrack.backend.dto.response.StaffDashboardResponse;

import com.libtrack.backend.service.DashboardService;

@RestController
@RequestMapping("/api/v1/dashboard")
public class DashboardController {

    private final DashboardService dashboardService;

    public DashboardController(
            DashboardService dashboardService) {

        this.dashboardService = dashboardService;
    }

    // ADMIN and LIBRARIAN dashboard
    @GetMapping("/staff")
    public StaffDashboardResponse getStaffDashboard() {

        return dashboardService.getStaffDashboard();
    }

    // MEMBER dashboard
    @GetMapping("/member")
    public MemberDashboardResponse getMemberDashboard(
            Authentication authentication) {

        return dashboardService.getMemberDashboard(
                authentication.getName()
        );
    }
}
