
package com.libtrack.backend.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;

import static org.mockito.Mockito.when;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;

import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;

import java.util.List;
import java.util.Set;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.Mock;
import org.mockito.InjectMocks;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;

import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;

import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.server.ResponseStatusException;

import com.libtrack.backend.dto.request.CreateLibrarianRequest;
import com.libtrack.backend.dto.request.UpdateUserStatusRequest;
import com.libtrack.backend.dto.response.PageResponse;
import com.libtrack.backend.dto.response.UserResponse;
import com.libtrack.backend.service.AdminService;

@ExtendWith(MockitoExtension.class)
class AdminControllerTest {

    private MockMvc mockMvc;

    @Mock
    private AdminService adminService;

    @InjectMocks
    private AdminController adminController;

    // Prepare MockMvc before every test
    @BeforeEach
    void setUp() {

        mockMvc = MockMvcBuilders
                .standaloneSetup(adminController)
                .build();
    }

    // TEST 1: Retrieve paginated users
    @Test
    void getAllUsers_returns200WithPaginatedUsers()
            throws Exception {

        UserResponse rahul = new UserResponse(
                1L,
                "Rahul Kumar",
                "rahul@example.com",
                true,
                Set.of("MEMBER")
        );

        UserResponse arjun = new UserResponse(
                2L,
                "Arjun Kumar",
                "arjun@example.com",
                true,
                Set.of("MEMBER")
        );

        PageResponse<UserResponse> response =
                new PageResponse<>(
                        new PageImpl<>(
                                List.of(rahul, arjun),
                                PageRequest.of(0, 2),
                                4
                        )
                );

        when(adminService.getAllUsers(
                eq(0),
                eq(2),
                eq("id"),
                eq("asc"),
                eq(""),
                isNull(),
                isNull()
        )).thenReturn(response);

        mockMvc.perform(
                get("/api/v1/admin/users")
                        .param("page", "0")
                        .param("size", "2")
        )
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content.length()")
                        .value(2))
                .andExpect(jsonPath("$.content[0].fullName")
                        .value("Rahul Kumar"))
                .andExpect(jsonPath("$.content[1].fullName")
                        .value("Arjun Kumar"))
                .andExpect(jsonPath("$.page").value(0))
                .andExpect(jsonPath("$.size").value(2))
                .andExpect(jsonPath("$.totalElements").value(4))
                .andExpect(jsonPath("$.totalPages").value(2))
                .andExpect(jsonPath("$.first").value(true))
                .andExpect(jsonPath("$.last").value(false))
                .andExpect(jsonPath("$.content[0].passwordHash")
                        .doesNotExist());

        verify(adminService).getAllUsers(
                0, 2, "id", "asc", "", null, null
        );
    }

    // TEST 2: Retrieve an existing user
    @Test
    void getUserById_returns200WithUser()
            throws Exception {

        UserResponse response = new UserResponse(
                1L,
                "Rahul Kumar",
                "rahul@example.com",
                true,
                Set.of("MEMBER")
        );

        when(adminService.getUserById(1L))
                .thenReturn(response);

        mockMvc.perform(
                get("/api/v1/admin/users/1")
        )
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.fullName")
                        .value("Rahul Kumar"))
                .andExpect(jsonPath("$.email")
                        .value("rahul@example.com"))
                .andExpect(jsonPath("$.enabled").value(true))
                .andExpect(jsonPath("$.roles[0]")
                        .value("MEMBER"))
                .andExpect(jsonPath("$.password")
                        .doesNotExist())
                .andExpect(jsonPath("$.passwordHash")
                        .doesNotExist());
    }

    // TEST 3: Retrieve a nonexistent user
    @Test
    void getUserById_returns404WhenUserNotFound()
            throws Exception {

        when(adminService.getUserById(999L))
                .thenThrow(
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "User not found with ID: 999"
                        )
                );

        mockMvc.perform(
                get("/api/v1/admin/users/999")
        )
                .andExpect(status().isNotFound());
    }

    // TEST 4: Create a librarian successfully
    @Test
    void createLibrarian_returns201Created()
            throws Exception {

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

        String requestBody = """
                {
                    "fullName": "Priya Sharma",
                    "email": "priya@libtrack.com",
                    "password": "LibrarianTest123"
                }
                """;

        mockMvc.perform(
                post("/api/v1/admin/librarians")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody)
        )
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(4))
                .andExpect(jsonPath("$.fullName")
                        .value("Priya Sharma"))
                .andExpect(jsonPath("$.email")
                        .value("priya@libtrack.com"))
                .andExpect(jsonPath("$.enabled").value(true))
                .andExpect(jsonPath("$.roles[0]")
                        .value("LIBRARIAN"))
                .andExpect(jsonPath("$.password")
                        .doesNotExist())
                .andExpect(jsonPath("$.passwordHash")
                        .doesNotExist());

        verify(adminService).createLibrarian(
                any(CreateLibrarianRequest.class)
        );
    }

    // TEST 5: Reject invalid librarian email
    @Test
    void createLibrarian_returns400ForInvalidEmail()
            throws Exception {

        String requestBody = """
                {
                    "fullName": "Priya Sharma",
                    "email": "invalid-email",
                    "password": "LibrarianTest123"
                }
                """;

        mockMvc.perform(
                post("/api/v1/admin/librarians")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody)
        )
                .andExpect(status().isBadRequest());

        verifyNoInteractions(adminService);
    }

    // TEST 6: Disable a member account
    @Test
    void updateUserStatus_returns200WhenDisabled()
            throws Exception {

        UserResponse response = new UserResponse(
                2L,
                "Arjun Kumar",
                "arjun@example.com",
                false,
                Set.of("MEMBER")
        );

        when(adminService.updateUserStatus(
                eq(2L),
                any(UpdateUserStatusRequest.class)
        )).thenReturn(response);

        String requestBody = """
                {
                    "enabled": false
                }
                """;

        mockMvc.perform(
                patch("/api/v1/admin/users/2/status")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody)
        )
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(2))
                .andExpect(jsonPath("$.fullName")
                        .value("Arjun Kumar"))
                .andExpect(jsonPath("$.enabled").value(false));

        verify(adminService).updateUserStatus(
                eq(2L),
                any(UpdateUserStatusRequest.class)
        );
    }

    // TEST 7: Reject missing account status
    @Test
    void updateUserStatus_returns400ForMissingStatus()
            throws Exception {

        String requestBody = """
                {}
                """;

        mockMvc.perform(
                patch("/api/v1/admin/users/2/status")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody)
        )
                .andExpect(status().isBadRequest());

        verifyNoInteractions(adminService);
    }

    // TEST 8: Prevent administrator suspension
    @Test
    void updateUserStatus_returns403ForAdminSuspension()
            throws Exception {

        when(adminService.updateUserStatus(
                eq(3L),
                any(UpdateUserStatusRequest.class)
        )).thenThrow(
                new ResponseStatusException(
                        HttpStatus.FORBIDDEN,
                        "Administrator accounts cannot be disabled"
                )
        );

        String requestBody = """
                {
                    "enabled": false
                }
                """;

        mockMvc.perform(
                patch("/api/v1/admin/users/3/status")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody)
        )
                .andExpect(status().isForbidden());
    }
}
