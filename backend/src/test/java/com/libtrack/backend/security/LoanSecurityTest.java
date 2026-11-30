
package com.libtrack.backend.security;

import java.time.Instant;
import java.util.List;

import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import com.libtrack.backend.config.SecurityConfig;
import com.libtrack.backend.controller.LoanController;
import com.libtrack.backend.service.LoanService;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(LoanController.class)
@Import(SecurityConfig.class)
class LoanSecurityTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private LoanService loanService;

    @MockitoBean
    private CustomUserDetailsService userDetailsService;

    @MockitoBean
    private JwtDecoder jwtDecoder;

    // Test 1: Member cannot issue books
    @Test
    void member_cannotBorrowBookDirectly()
            throws Exception {

        mockToken(
                "member-token",
                "rahul@example.com",
                "MEMBER"
        );

        mockMvc.perform(
                post("/api/v1/loans")
                    .header(
                        "Authorization",
                        "Bearer member-token"
                    )
                    .contentType(MediaType.APPLICATION_JSON)
                    .content("""
                        {
                            "memberId": 1,
                            "bookCopyId": 1
                        }
                        """)
        )
        .andExpect(status().isForbidden());

        verifyNoInteractions(loanService);
    }

    // Test 2: Member cannot return books directly
    @Test
    void member_cannotReturnBookDirectly()
            throws Exception {

        mockToken(
                "member-token",
                "rahul@example.com",
                "MEMBER"
        );

        mockMvc.perform(
                patch("/api/v1/loans/1/return")
                    .header(
                        "Authorization",
                        "Bearer member-token"
                    )
        )
        .andExpect(status().isForbidden());

        verifyNoInteractions(loanService);
    }

    // Test 3: Member cannot access all loans
    @Test
    void member_cannotViewAllLoans()
            throws Exception {

        mockToken(
                "member-token",
                "rahul@example.com",
                "MEMBER"
        );

        mockMvc.perform(
                get("/api/v1/loans")
                    .header(
                        "Authorization",
                        "Bearer member-token"
                    )
        )
        .andExpect(status().isForbidden());

        verifyNoInteractions(loanService);
    }

    // Test 4: Member cannot retrieve arbitrary loan
    @Test
    void member_cannotViewLoanById()
            throws Exception {

        mockToken(
                "member-token",
                "rahul@example.com",
                "MEMBER"
        );

        mockMvc.perform(
                get("/api/v1/loans/1")
                    .header(
                        "Authorization",
                        "Bearer member-token"
                    )
        )
        .andExpect(status().isForbidden());

        verifyNoInteractions(loanService);
    }

    // Test 5: Member can view own history
    @Test
    void member_canViewOwnLoans()
            throws Exception {

        mockToken(
                "member-token",
                "rahul@example.com",
                "MEMBER"
        );

        when(loanService.getMyLoans("rahul@example.com"))
                .thenReturn(List.of());

        mockMvc.perform(
                get("/api/v1/loans/me")
                    .header(
                        "Authorization",
                        "Bearer member-token"
                    )
        )
        .andExpect(status().isOk());

        verify(loanService)
                .getMyLoans("rahul@example.com");
    }

    // Test 6: Visitor cannot access loans
    @Test
    void unauthenticatedUser_cannotViewLoans()
            throws Exception {

        mockMvc.perform(
                get("/api/v1/loans")
        )
        .andExpect(status().isUnauthorized());

        verifyNoInteractions(loanService);
    }

    // Test 7: Admin can retrieve all loans
    @Test
    void admin_canViewAllLoans()
            throws Exception {

        mockToken(
                "admin-token",
                "admin@libtrack.com",
                "ADMIN"
        );

        when(loanService.getAllLoans())
                .thenReturn(List.of());

        mockMvc.perform(
                get("/api/v1/loans")
                    .header(
                        "Authorization",
                        "Bearer admin-token"
                    )
        )
        .andExpect(status().isOk());

        verify(loanService).getAllLoans();
    }

    // Test 8: Librarian can retrieve all loans
    @Test
    void librarian_canViewAllLoans()
            throws Exception {

        mockToken(
                "librarian-token",
                "priya@libtrack.com",
                "LIBRARIAN"
        );

        when(loanService.getAllLoans())
                .thenReturn(List.of());

        mockMvc.perform(
                get("/api/v1/loans")
                    .header(
                        "Authorization",
                        "Bearer librarian-token"
                    )
        )
        .andExpect(status().isOk());

        verify(loanService).getAllLoans();
    }

    // Helper: Simulate decoded JWT
    private void mockToken(
            String token,
            String email,
            String role) {

        Instant now = Instant.now();

        Jwt jwt = Jwt.withTokenValue(token)
                .header("alg", "HS256")
                .subject(email)
                .issuedAt(now)
                .expiresAt(now.plusSeconds(1800))
                .claim("roles", List.of(role))
                .build();

        when(jwtDecoder.decode(token))
                .thenReturn(jwt);
    }
}
