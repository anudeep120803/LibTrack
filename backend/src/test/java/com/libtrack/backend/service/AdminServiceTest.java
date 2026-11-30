
package com.libtrack.backend.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;

import static org.mockito.Mockito.when;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verifyNoInteractions;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.server.ResponseStatusException;

import com.libtrack.backend.dto.request.CreateLibrarianRequest;
import com.libtrack.backend.dto.request.UpdateUserStatusRequest;
import com.libtrack.backend.dto.response.PageResponse;
import com.libtrack.backend.dto.response.UserResponse;

import com.libtrack.backend.entity.Role;
import com.libtrack.backend.entity.User;

import com.libtrack.backend.repository.RoleRepository;
import com.libtrack.backend.repository.UserRepository;

@ExtendWith(MockitoExtension.class)
class AdminServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private RoleRepository roleRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private AdminService adminService;

    // TEST 1: Retrieve an existing user
    @Test
    void getUserById_returnsUserSuccessfully() {

        User user = new User();

        user.setFullName("Rahul Kumar");
        user.setEmail("rahul@example.com");
        user.setEnabled(true);

        user.getRoles().add(new Role("MEMBER"));

        when(userRepository.findById(1L))
                .thenReturn(Optional.of(user));

        UserResponse response =
                adminService.getUserById(1L);

        assertEquals(
                "Rahul Kumar",
                response.getFullName()
        );

        assertEquals(
                "rahul@example.com",
                response.getEmail()
        );

        assertTrue(response.isEnabled());

        assertTrue(
                response.getRoles().contains("MEMBER")
        );
    }

    // TEST 2: User does not exist
    @Test
    void getUserById_throws404WhenUserNotFound() {

        when(userRepository.findById(999L))
                .thenReturn(Optional.empty());

        ResponseStatusException exception =
                assertThrows(
                        ResponseStatusException.class,
                        () -> adminService.getUserById(999L)
                );

        assertEquals(
                HttpStatus.NOT_FOUND,
                exception.getStatusCode()
        );

        assertEquals(
                "User not found with ID: 999",
                exception.getReason()
        );
    }

    // TEST 3: Retrieve paginated users
    @Test
    void getAllUsers_returnsPaginatedResponse() {

        User user = new User();

        user.setFullName("Rahul Kumar");
        user.setEmail("rahul@example.com");
        user.setEnabled(true);

        user.getRoles().add(new Role("MEMBER"));

        User secondUser = new User();

        secondUser.setFullName("Arjun Kumar");
        secondUser.setEmail("arjun@example.com");
        secondUser.setEnabled(true);

        secondUser.getRoles().add(new Role("MEMBER"));

        when(userRepository.searchUsers(
                eq(""),
                isNull(),
                isNull(),
                any(Pageable.class)
        )).thenReturn(
                new PageImpl<>(
                        List.of(user, secondUser),
                        PageRequest.of(0, 2),
                        4
                )
        );

        PageResponse<UserResponse> response =
                adminService.getAllUsers(
                        0,
                        2,
                        "id",
                        "asc",
                        "",
                        null,
                        null
                );

        assertEquals(0, response.getPage());

        assertEquals(2, response.getSize());

        assertEquals(4L, response.getTotalElements());

        assertEquals(2, response.getTotalPages());

        assertEquals(2, response.getContent().size());

        assertTrue(response.isFirst());

        assertFalse(response.isLast());

        assertEquals(
                "Rahul Kumar",
                response.getContent().get(0).getFullName()
        );
    }

    // TEST 4: Reject negative page number
    @Test
    void getAllUsers_rejectsNegativePage() {

        ResponseStatusException exception =
                assertThrows(
                        ResponseStatusException.class,
                        () -> adminService.getAllUsers(
                                -1,
                                10,
                                "id",
                                "asc",
                                "",
                                null,
                                null
                        )
                );

        assertEquals(
                HttpStatus.BAD_REQUEST,
                exception.getStatusCode()
        );

        verifyNoInteractions(userRepository);
    }

    // TEST 5: Reject excessive page size
    @Test
    void getAllUsers_rejectsInvalidPageSize() {

        ResponseStatusException exception =
                assertThrows(
                        ResponseStatusException.class,
                        () -> adminService.getAllUsers(
                                0,
                                500,
                                "id",
                                "asc",
                                "",
                                null,
                                null
                        )
                );

        assertEquals(
                HttpStatus.BAD_REQUEST,
                exception.getStatusCode()
        );

        assertEquals(
                "Page size must be between 1 and 100",
                exception.getReason()
        );

        verifyNoInteractions(userRepository);
    }

    // TEST 6: Reject unsupported sorting field
    @Test
    void getAllUsers_rejectsInvalidSortField() {

        ResponseStatusException exception =
                assertThrows(
                        ResponseStatusException.class,
                        () -> adminService.getAllUsers(
                                0,
                                10,
                                "passwordHash",
                                "asc",
                                "",
                                null,
                                null
                        )
                );

        assertEquals(
                HttpStatus.BAD_REQUEST,
                exception.getStatusCode()
        );

        assertEquals(
                "Invalid sorting field",
                exception.getReason()
        );

        verifyNoInteractions(userRepository);
    }

    // TEST 7: Successfully create a librarian
    @Test
    void createLibrarian_createsAccountSuccessfully() {

        CreateLibrarianRequest request =
                createSampleLibrarianRequest();

        Role librarianRole = new Role("LIBRARIAN");

        when(userRepository.existsByEmail(
                "priya@libtrack.com"
        )).thenReturn(false);

        when(roleRepository.findByName("LIBRARIAN"))
                .thenReturn(Optional.of(librarianRole));

        when(passwordEncoder.encode("LibrarianTest123"))
                .thenReturn("mocked-password-hash");

        when(userRepository.save(any(User.class)))
                .thenAnswer(invocation ->
                        invocation.getArgument(0)
                );

        UserResponse response =
                adminService.createLibrarian(request);

        assertEquals(
                "Priya Sharma",
                response.getFullName()
        );

        assertEquals(
                "priya@libtrack.com",
                response.getEmail()
        );

        assertTrue(response.isEnabled());

        assertTrue(
                response.getRoles().contains("LIBRARIAN")
        );

        assertEquals(1, response.getRoles().size());

        // Capture the actual user passed to save()
        ArgumentCaptor<User> userCaptor =
                ArgumentCaptor.forClass(User.class);

        verify(userRepository).save(userCaptor.capture());

        User savedUser = userCaptor.getValue();

        assertEquals(
                "mocked-password-hash",
                savedUser.getPasswordHash()
        );

        verify(passwordEncoder)
                .encode("LibrarianTest123");
    }

    // TEST 8: Reject duplicate librarian email
    @Test
    void createLibrarian_rejectsDuplicateEmail() {

        CreateLibrarianRequest request =
                createSampleLibrarianRequest();

        when(userRepository.existsByEmail(
                "priya@libtrack.com"
        )).thenReturn(true);

        ResponseStatusException exception =
                assertThrows(
                        ResponseStatusException.class,
                        () -> adminService.createLibrarian(request)
                );

        assertEquals(
                HttpStatus.CONFLICT,
                exception.getStatusCode()
        );

        assertEquals(
                "An account with this email already exists",
                exception.getReason()
        );

        verify(userRepository, never())
                .save(any(User.class));

        verifyNoInteractions(passwordEncoder);
    }

    // TEST 9: Reject passwords exceeding BCrypt byte limit
    @Test
    void createLibrarian_rejectsPasswordOver72Bytes() {

        CreateLibrarianRequest request =
                createSampleLibrarianRequest();

        request.setPassword("é".repeat(40));

        when(userRepository.existsByEmail(
                "priya@libtrack.com"
        )).thenReturn(false);

        ResponseStatusException exception =
                assertThrows(
                        ResponseStatusException.class,
                        () -> adminService.createLibrarian(request)
                );

        assertEquals(
                HttpStatus.BAD_REQUEST,
                exception.getStatusCode()
        );

        assertEquals(
                "Password must not exceed 72 bytes",
                exception.getReason()
        );

        verify(userRepository, never())
                .save(any(User.class));

        verifyNoInteractions(passwordEncoder);
    }

    // TEST 10: LIBRARIAN role is missing
    @Test
    void createLibrarian_rejectsMissingRole() {

        CreateLibrarianRequest request =
                createSampleLibrarianRequest();

        when(userRepository.existsByEmail(
                "priya@libtrack.com"
        )).thenReturn(false);

        when(roleRepository.findByName("LIBRARIAN"))
                .thenReturn(Optional.empty());

        ResponseStatusException exception =
                assertThrows(
                        ResponseStatusException.class,
                        () -> adminService.createLibrarian(request)
                );

        assertEquals(
                HttpStatus.INTERNAL_SERVER_ERROR,
                exception.getStatusCode()
        );

        verify(userRepository, never())
                .save(any(User.class));

        verifyNoInteractions(passwordEncoder);
    }

    // TEST 11: Disable a member account
    @Test
    void updateUserStatus_disablesMemberSuccessfully() {

        User user = createSampleMember();

        UpdateUserStatusRequest request =
                new UpdateUserStatusRequest();

        request.setEnabled(false);

        when(userRepository.findById(2L))
                .thenReturn(Optional.of(user));

        when(userRepository.save(any(User.class)))
                .thenAnswer(invocation ->
                        invocation.getArgument(0)
                );

        UserResponse response =
                adminService.updateUserStatus(2L, request);

        assertFalse(response.isEnabled());

        assertFalse(user.isEnabled());

        verify(userRepository).save(user);
    }

    // TEST 12: Restore a disabled member account
    @Test
    void updateUserStatus_enablesMemberSuccessfully() {

        User user = createSampleMember();

        user.setEnabled(false);

        UpdateUserStatusRequest request =
                new UpdateUserStatusRequest();

        request.setEnabled(true);

        when(userRepository.findById(2L))
                .thenReturn(Optional.of(user));

        when(userRepository.save(any(User.class)))
                .thenAnswer(invocation ->
                        invocation.getArgument(0)
                );

        UserResponse response =
                adminService.updateUserStatus(2L, request);

        assertTrue(response.isEnabled());

        assertTrue(user.isEnabled());

        verify(userRepository).save(user);
    }

    // TEST 13: Prevent administrator suspension
    @Test
    void updateUserStatus_preventsAdminSuspension() {

        User admin = new User();

        admin.setFullName("LibTrack Administrator");
        admin.setEmail("admin@libtrack.com");
        admin.setEnabled(true);

        admin.getRoles().add(new Role("ADMIN"));

        UpdateUserStatusRequest request =
                new UpdateUserStatusRequest();

        request.setEnabled(false);

        when(userRepository.findById(3L))
                .thenReturn(Optional.of(admin));

        ResponseStatusException exception =
                assertThrows(
                        ResponseStatusException.class,
                        () -> adminService.updateUserStatus(
                                3L,
                                request
                        )
                );

        assertEquals(
                HttpStatus.FORBIDDEN,
                exception.getStatusCode()
        );

        assertEquals(
                "Administrator accounts cannot be disabled",
                exception.getReason()
        );

        assertTrue(admin.isEnabled());

        verify(userRepository, never())
                .save(any(User.class));
    }

    // TEST 14: Update a nonexistent user
    @Test
    void updateUserStatus_rejectsNonexistentUser() {

        UpdateUserStatusRequest request =
                new UpdateUserStatusRequest();

        request.setEnabled(false);

        when(userRepository.findById(999L))
                .thenReturn(Optional.empty());

        ResponseStatusException exception =
                assertThrows(
                        ResponseStatusException.class,
                        () -> adminService.updateUserStatus(
                                999L,
                                request
                        )
                );

        assertEquals(
                HttpStatus.NOT_FOUND,
                exception.getStatusCode()
        );

        verify(userRepository, never())
                .save(any(User.class));
    }

    // Helper method: Create sample librarian request
    private CreateLibrarianRequest
            createSampleLibrarianRequest() {

        CreateLibrarianRequest request =
                new CreateLibrarianRequest();

        request.setFullName("Priya Sharma");
        request.setEmail("priya@libtrack.com");
        request.setPassword("LibrarianTest123");

        return request;
    }

    // Helper method: Create sample member
    private User createSampleMember() {

        User user = new User();

        user.setFullName("Arjun Kumar");
        user.setEmail("arjun@example.com");
        user.setEnabled(true);

        user.getRoles().add(new Role("MEMBER"));

        return user;
    }
}
