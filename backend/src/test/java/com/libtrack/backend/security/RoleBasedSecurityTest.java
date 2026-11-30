
package com.libtrack.backend.security;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;

import static org.mockito.Mockito.when;
import static org.mockito.Mockito.verifyNoInteractions;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;

import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;

import java.time.Instant;
import java.util.List;
import java.util.Set;

import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;

import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;

import org.springframework.http.MediaType;

import org.springframework.security.oauth2.jwt.BadJwtException;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtDecoder;

import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import com.libtrack.backend.config.SecurityConfig;
import com.libtrack.backend.controller.AdminController;
import com.libtrack.backend.controller.BookController;

import com.libtrack.backend.dto.request.CreateBookRequest;
import com.libtrack.backend.dto.request.CreateLibrarianRequest;

import com.libtrack.backend.dto.response.PageResponse;
import com.libtrack.backend.dto.response.UserResponse;

import com.libtrack.backend.entity.Book;

import com.libtrack.backend.service.AdminService;
import com.libtrack.backend.service.BookService;

@WebMvcTest(controllers = {
        BookController.class,
        AdminController.class
})
@Import(SecurityConfig.class)
class RoleBasedSecurityTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private BookService bookService;

    @MockitoBean
    private AdminService adminService;

    @MockitoBean
    private CustomUserDetailsService customUserDetailsService;

    @MockitoBean
    private JwtDecoder jwtDecoder;

    private static final String BOOK_URL =
            "/api/v1/books";

    private static final String ADMIN_USERS_URL =
            "/api/v1/admin/users";

    private static final String LIBRARIAN_URL =
            "/api/v1/admin/librarians";

    private static final String BOOK_JSON = """
            {
                "title": "Effective Java",
                "isbn": "9780134685991",
                "description": "A Java programming book"
            }
            """;

    private static final String LIBRARIAN_JSON = """
            {
                "fullName": "Priya Sharma",
                "email": "priya@libtrack.com",
                "password": "LibrarianTest123"
            }
            """;

    // TEST 1: Visitors can view the book catalog
    @Test
    void getBooks_allowsUnauthenticatedVisitor()
            throws Exception {

        when(bookService.getAllBooks())
                .thenReturn(List.of());

        mockMvc.perform(
                get(BOOK_URL)
        )
                .andExpect(status().isOk());

        verifyNoInteractions(jwtDecoder);
    }

    // TEST 2: Visitors cannot create books
    @Test
    void createBook_rejectsUnauthenticatedVisitor()
            throws Exception {

        mockMvc.perform(
                post(BOOK_URL)
                        .contentType(
                                MediaType.APPLICATION_JSON
                        )
                        .content(BOOK_JSON)
        )
                .andExpect(status().isUnauthorized());

        verifyNoInteractions(bookService);
    }

    // TEST 3: MEMBER cannot create books
    @Test
    void createBook_rejectsMember()
            throws Exception {

        mockJwt(
                "member-token",
                "rahul@example.com",
                "MEMBER"
        );

        mockMvc.perform(
                post(BOOK_URL)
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

    // TEST 4: LIBRARIAN can create books
    @Test
    void createBook_allowsLibrarian()
            throws Exception {

        mockJwt(
                "librarian-token",
                "priya@libtrack.com",
                "LIBRARIAN"
        );

        when(bookService.createBook(
                any(CreateBookRequest.class)
        )).thenReturn(createSampleBook());

        mockMvc.perform(
                post(BOOK_URL)
                        .header(
                                "Authorization",
                                "Bearer librarian-token"
                        )
                        .contentType(
                                MediaType.APPLICATION_JSON
                        )
                        .content(BOOK_JSON)
        )
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.title")
                        .value("Effective Java"));
    }

    // TEST 5: ADMIN can create books
    @Test
    void createBook_allowsAdmin()
            throws Exception {

        mockJwt(
                "admin-token",
                "admin@libtrack.com",
                "ADMIN"
        );

        when(bookService.createBook(
                any(CreateBookRequest.class)
        )).thenReturn(createSampleBook());

        mockMvc.perform(
                post(BOOK_URL)
                        .header(
                                "Authorization",
                                "Bearer admin-token"
                        )
                        .contentType(
                                MediaType.APPLICATION_JSON
                        )
                        .content(BOOK_JSON)
        )
                .andExpect(status().isCreated());
    }

    // TEST 6: Visitors cannot view registered users
    @Test
    void getUsers_rejectsUnauthenticatedVisitor()
            throws Exception {

        mockMvc.perform(
                get(ADMIN_USERS_URL)
        )
                .andExpect(status().isUnauthorized());

        verifyNoInteractions(adminService);
    }

    // TEST 7: MEMBER cannot view registered users
    @Test
    void getUsers_rejectsMember()
            throws Exception {

        mockJwt(
                "member-token",
                "rahul@example.com",
                "MEMBER"
        );

        mockMvc.perform(
                get(ADMIN_USERS_URL)
                        .header(
                                "Authorization",
                                "Bearer member-token"
                        )
        )
                .andExpect(status().isForbidden());

        verifyNoInteractions(adminService);
    }

    // TEST 8: LIBRARIAN cannot view registered users
    @Test
    void getUsers_rejectsLibrarian()
            throws Exception {

        mockJwt(
                "librarian-token",
                "priya@libtrack.com",
                "LIBRARIAN"
        );

        mockMvc.perform(
                get(ADMIN_USERS_URL)
                        .header(
                                "Authorization",
                                "Bearer librarian-token"
                        )
        )
                .andExpect(status().isForbidden());

        verifyNoInteractions(adminService);
    }

    // TEST 9: ADMIN can view registered users
    @Test
    void getUsers_allowsAdmin()
            throws Exception {

        mockJwt(
                "admin-token",
                "admin@libtrack.com",
                "ADMIN"
        );

        UserResponse user = new UserResponse(
                1L,
                "Rahul Kumar",
                "rahul@example.com",
                true,
                Set.of("MEMBER")
        );

        PageResponse<UserResponse> response =
                new PageResponse<>(
                        new PageImpl<>(
                                List.of(user),
                                PageRequest.of(0, 10),
                                1
                        )
                );

        when(adminService.getAllUsers(
                eq(0),
                eq(10),
                eq("id"),
                eq("asc"),
                eq(""),
                isNull(),
                isNull()
        )).thenReturn(response);

        mockMvc.perform(
                get(ADMIN_USERS_URL)
                        .header(
                                "Authorization",
                                "Bearer admin-token"
                        )
        )
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalElements")
                        .value(1))
                .andExpect(
                        jsonPath("$.content[0].fullName")
                                .value("Rahul Kumar")
                );
    }

    // TEST 10: Visitors cannot create librarians
    @Test
    void createLibrarian_rejectsVisitor()
            throws Exception {

        mockMvc.perform(
                post(LIBRARIAN_URL)
                        .contentType(
                                MediaType.APPLICATION_JSON
                        )
                        .content(LIBRARIAN_JSON)
        )
                .andExpect(status().isUnauthorized());

        verifyNoInteractions(adminService);
    }

    // TEST 11: MEMBER cannot create librarians
    @Test
    void createLibrarian_rejectsMember()
            throws Exception {

        mockJwt(
                "member-token",
                "rahul@example.com",
                "MEMBER"
        );

        mockMvc.perform(
                post(LIBRARIAN_URL)
                        .header(
                                "Authorization",
                                "Bearer member-token"
                        )
                        .contentType(
                                MediaType.APPLICATION_JSON
                        )
                        .content(LIBRARIAN_JSON)
        )
                .andExpect(status().isForbidden());

        verifyNoInteractions(adminService);
    }

    // TEST 12: LIBRARIAN cannot create librarians
    @Test
    void createLibrarian_rejectsLibrarian()
            throws Exception {

        mockJwt(
                "librarian-token",
                "priya@libtrack.com",
                "LIBRARIAN"
        );

        mockMvc.perform(
                post(LIBRARIAN_URL)
                        .header(
                                "Authorization",
                                "Bearer librarian-token"
                        )
                        .contentType(
                                MediaType.APPLICATION_JSON
                        )
                        .content(LIBRARIAN_JSON)
        )
                .andExpect(status().isForbidden());

        verifyNoInteractions(adminService);
    }

    // TEST 13: ADMIN can create librarians
    @Test
    void createLibrarian_allowsAdmin()
            throws Exception {

        mockJwt(
                "admin-token",
                "admin@libtrack.com",
                "ADMIN"
        );

        UserResponse response = new UserResponse(
                4L,
                "Priya Sharma",
                "priya@libtrack.com",
                true,
                Set.of("LIBRARIAN")
        );

        when(adminService.createLibrarian(
                any(CreateLibrarianRequest.class)
        )).thenReturn(response);

        mockMvc.perform(
                post(LIBRARIAN_URL)
                        .header(
                                "Authorization",
                                "Bearer admin-token"
                        )
                        .contentType(
                                MediaType.APPLICATION_JSON
                        )
                        .content(LIBRARIAN_JSON)
        )
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.roles[0]")
                        .value("LIBRARIAN"));
    }

    // TEST 14: Reject an invalid JWT
    @Test
    void protectedEndpoint_rejectsInvalidJwt()
            throws Exception {

        when(jwtDecoder.decode("invalid-token"))
                .thenThrow(
                        new BadJwtException(
                                "Invalid JWT signature"
                        )
                );

        mockMvc.perform(
                get(ADMIN_USERS_URL)
                        .header(
                                "Authorization",
                                "Bearer invalid-token"
                        )
        )
                .andExpect(status().isUnauthorized());

        verifyNoInteractions(adminService);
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

    // Helper: Create a sample book
    private Book createSampleBook() {

        Book book = new Book();

        book.setTitle("Effective Java");

        book.setIsbn("9780134685991");

        book.setDescription(
                "A Java programming book"
        );

        return book;
    }
}
