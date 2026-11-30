
package com.libtrack.backend.security;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;

import static org.mockito.Mockito.when;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;

import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;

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
import com.libtrack.backend.controller.BookController;

import com.libtrack.backend.dto.request.UpdateBookRequest;

import com.libtrack.backend.entity.Book;

import com.libtrack.backend.service.BookService;

@WebMvcTest(controllers = BookController.class)
@Import(SecurityConfig.class)
class BookUpdateSecurityTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private BookService bookService;

    @MockitoBean
    private CustomUserDetailsService customUserDetailsService;

    @MockitoBean
    private JwtDecoder jwtDecoder;

    private static final String BOOK_URL =
            "/api/v1/books/2";

    private static final String BOOK_JSON = """
            {
                "title": "Effective Java - Third Edition",
                "isbn": "9780134685991",
                "description": "Updated Java programming guide"
            }
            """;

    // TEST 1: ADMIN can update books
    @Test
    void updateBook_allowsAdmin()
            throws Exception {

        mockJwt(
                "admin-token",
                "admin@libtrack.com",
                "ADMIN"
        );

        when(bookService.updateBook(
                eq(2L),
                any(UpdateBookRequest.class)
        )).thenReturn(createSampleBook());

        mockMvc.perform(
                put(BOOK_URL)
                        .header(
                                "Authorization",
                                "Bearer admin-token"
                        )
                        .contentType(
                                MediaType.APPLICATION_JSON
                        )
                        .content(BOOK_JSON)
        )
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title")
                        .value("Effective Java - Third Edition"));

        verify(bookService).updateBook(
                eq(2L),
                any(UpdateBookRequest.class)
        );
    }

    // TEST 2: LIBRARIAN can update books
    @Test
    void updateBook_allowsLibrarian()
            throws Exception {

        mockJwt(
                "librarian-token",
                "priya@libtrack.com",
                "LIBRARIAN"
        );

        when(bookService.updateBook(
                eq(2L),
                any(UpdateBookRequest.class)
        )).thenReturn(createSampleBook());

        mockMvc.perform(
                put(BOOK_URL)
                        .header(
                                "Authorization",
                                "Bearer librarian-token"
                        )
                        .contentType(
                                MediaType.APPLICATION_JSON
                        )
                        .content(BOOK_JSON)
        )
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.isbn")
                        .value("9780134685991"));

        verify(bookService).updateBook(
                eq(2L),
                any(UpdateBookRequest.class)
        );
    }

    // TEST 3: MEMBER cannot update books
    @Test
    void updateBook_rejectsMember()
            throws Exception {

        mockJwt(
                "member-token",
                "rahul@example.com",
                "MEMBER"
        );

        mockMvc.perform(
                put(BOOK_URL)
                        .header(
                                "Authorization",
                                "Bearer member-token"
                        )
                        .contentType(
                                MediaType.APPLICATION_JSON
                        )
                        .content(BOOK_JSON)
        )
                .andExpect(status().isForbidden());

        verifyNoInteractions(bookService);
    }

    // TEST 4: Unauthenticated visitor cannot update books
    @Test
    void updateBook_rejectsUnauthenticatedVisitor()
            throws Exception {

        mockMvc.perform(
                put(BOOK_URL)
                        .contentType(
                                MediaType.APPLICATION_JSON
                        )
                        .content(BOOK_JSON)
        )
                .andExpect(status().isUnauthorized());

        verifyNoInteractions(bookService);

        verifyNoInteractions(jwtDecoder);
    }

    // Helper: Simulate successfully decoded JWT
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

    // Helper: Create sample updated book
    private Book createSampleBook() {

        Book book = new Book();

        book.setTitle(
                "Effective Java - Third Edition"
        );

        book.setIsbn("9780134685991");

        book.setDescription(
                "Updated Java programming guide"
        );

        return book;
    }
}
