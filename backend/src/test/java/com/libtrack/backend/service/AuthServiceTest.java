
package com.libtrack.backend.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Optional;
import java.util.Set;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.server.ResponseStatusException;

import com.libtrack.backend.dto.request.RegisterRequest;
import com.libtrack.backend.dto.response.RegisterResponse;
import com.libtrack.backend.entity.Role;
import com.libtrack.backend.entity.User;
import com.libtrack.backend.repository.RoleRepository;
import com.libtrack.backend.repository.UserRepository;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private RoleRepository roleRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private AuthService authService;

    // TEST 1: Successful registration
    @Test
    void register_whenValidRequest_returnsResponse() {

        RegisterRequest request = createRequest();

        prepareSuccessfulRegistration();

        RegisterResponse response =
                authService.register(request);

        assertEquals(1L, response.getId());
        assertEquals("Rahul Kumar", response.getFullName());
        assertEquals("rahul@example.com", response.getEmail());
        assertEquals("Registration successful", response.getMessage());
    }

    // TEST 2: Duplicate email
    @Test
    void register_whenEmailExists_throws409() {

        RegisterRequest request = createRequest();

        when(userRepository.existsByEmail("rahul@example.com"))
                .thenReturn(true);

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> authService.register(request)
        );

        assertEquals(
                HttpStatus.CONFLICT,
                exception.getStatusCode()
        );

        verify(userRepository, never())
                .save(any(User.class));
    }

    // TEST 3: Password must be hashed before saving
    @Test
    void register_shouldSaveHashedPassword() {

        RegisterRequest request = createRequest();

        prepareSuccessfulRegistration();

        authService.register(request);

        ArgumentCaptor<User> captor =
                ArgumentCaptor.forClass(User.class);

        verify(userRepository).save(captor.capture());

        User savedUser = captor.getValue();

        assertEquals(
                "mocked-bcrypt-hash",
                savedUser.getPasswordHash()
        );

        assertNotEquals(
                request.getPassword(),
                savedUser.getPasswordHash()
        );

        verify(passwordEncoder)
                .encode(request.getPassword());
    }

    // TEST 4: Assign only MEMBER role
    @Test
    void register_shouldAssignMemberRole() {

        RegisterRequest request = createRequest();

        prepareSuccessfulRegistration();

        RegisterResponse response =
                authService.register(request);

        ArgumentCaptor<User> captor =
                ArgumentCaptor.forClass(User.class);

        verify(userRepository).save(captor.capture());

        User savedUser = captor.getValue();

        assertEquals(1, savedUser.getRoles().size());

        assertEquals(
                "MEMBER",
                savedUser.getRoles().iterator().next().getName()
        );

        assertEquals(
                Set.of("MEMBER"),
                response.getRoles()
        );
    }

    // TEST 5: Normalize email
    @Test
    void register_shouldNormalizeEmail() {

        RegisterRequest request = createRequest();

        request.setEmail("RAHUL@Example.COM");

        prepareSuccessfulRegistration();

        authService.register(request);

        ArgumentCaptor<User> captor =
                ArgumentCaptor.forClass(User.class);

        verify(userRepository).save(captor.capture());

        assertEquals(
                "rahul@example.com",
                captor.getValue().getEmail()
        );

        verify(userRepository)
                .existsByEmail("rahul@example.com");
    }

    // TEST 6: Reject passwords exceeding 72 bytes
    @Test
    void register_whenPasswordExceeds72Bytes_throws400() {

        RegisterRequest request = createRequest();

        request.setPassword("é".repeat(37));

        when(userRepository.existsByEmail("rahul@example.com"))
                .thenReturn(false);

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> authService.register(request)
        );

        assertEquals(
                HttpStatus.BAD_REQUEST,
                exception.getStatusCode()
        );

        verify(userRepository, never())
                .save(any(User.class));

        verify(passwordEncoder, never())
                .encode(any());
    }

    // Helper method: Create a registration request
    private RegisterRequest createRequest() {

        RegisterRequest request = new RegisterRequest();

        request.setFullName("Rahul Kumar");
        request.setEmail("rahul@example.com");
        request.setPassword("LibraryTest123");

        return request;
    }

    // Helper method: Prepare mocked dependencies
    private void prepareSuccessfulRegistration() {

        Role memberRole = new Role("MEMBER");

        memberRole.setId(3L);

        when(userRepository.existsByEmail("rahul@example.com"))
                .thenReturn(false);

        when(roleRepository.findByName("MEMBER"))
                .thenReturn(Optional.of(memberRole));

        when(passwordEncoder.encode("LibraryTest123"))
                .thenReturn("mocked-bcrypt-hash");

        when(userRepository.save(any(User.class)))
                .thenAnswer(invocation -> {

                    User user = invocation.getArgument(0);

                    user.setId(1L);

                    return user;
                });
    }
}
