
package com.libtrack.backend.security;

import static org.mockito.Mockito.when;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;

import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;

import java.time.Instant;
import java.util.List;

import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;

import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtDecoder;

import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import com.libtrack.backend.config.SecurityConfig;
import com.libtrack.backend.controller.BookController;
import com.libtrack.backend.service.BookService;

@WebMvcTest(controllers = BookController.class)
@Import(SecurityConfig.class)
class BookDeleteSecurityTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private BookService bookService;

    @MockitoBean
    private CustomUserDetailsService customUserDetailsService;

    @MockitoBean
    private JwtDecoder jwtDecoder;

    private static final String BOOK_URL =
            "/api/v1/books/4";

    // TEST 1: ADMIN can delete books
    @Test
    void deleteBook_allowsAdmin()
            throws Exception {

        mockJwt(
                "admin-token",
                "admin@libtrack.com",
                "ADMIN"
        );

        mockMvc.perform(
                delete(BOOK_URL)
                        .header(
                                "Authorization",
                                "Bearer admin-token"
                        )
        )
                .andExpect(status().isNoContent())
                .andExpect(content().string(""));

        verify(bookService).deleteBook(4L);
    }

    // TEST 2: LIBRARIAN can delete books
    @Test
    void deleteBook_allowsLibrarian()
            throws Exception {

        mockJwt(
                "librarian-token",
                "priya@libtrack.com",
                "LIBRARIAN"
        );

        mockMvc.perform(
                delete(BOOK_URL)
                        .header(
                                "Authorization",
                                "Bearer librarian-token"
                        )
        )
                .andExpect(status().isNoContent())
                .andExpect(content().string(""));

        verify(bookService).deleteBook(4L);
    }

    // TEST 3: MEMBER cannot delete books
    @Test
    void deleteBook_rejectsMember()
            throws Exception {

        mockJwt(
                "member-token",
                "rahul@example.com",
                "MEMBER"
        );

        mockMvc.perform(
                delete(BOOK_URL)
                        .header(
                                "Authorization",
                                "Bearer member-token"
                        )
        )
                .andExpect(status().isForbidden());

        verifyNoInteractions(bookService);
    }

    // TEST 4: Visitor cannot delete books
    @Test
    void deleteBook_rejectsUnauthenticatedVisitor()
            throws Exception {

        mockMvc.perform(
                delete(BOOK_URL)
        )
                .andExpect(status().isUnauthorized());

        verifyNoInteractions(bookService);

        verifyNoInteractions(jwtDecoder);
    }

    // Helper: Simulate a successfully decoded JWT
    private void mockJwt(
            String token,
            String email,
            String role) {

        Instant now = Instant.now();

        Jwt jwt = Jwt.withTokenValue(token)
                .header("alg", "HS256")
                .issuer("libtrack")
                .subject(email)
                .issuedAt(now)
                .expiresAt(now.plusSeconds(1800))
                .claim("roles", List.of(role))
                .build();

        when(jwtDecoder.decode(token))
                .thenReturn(jwt);
    }
}
