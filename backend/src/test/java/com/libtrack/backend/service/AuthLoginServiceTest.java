
package com.libtrack.backend.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import static org.mockito.ArgumentMatchers.any;

import static org.mockito.Mockito.when;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;

import java.util.Set;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.http.HttpStatus;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.AuthenticationServiceException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;

import org.springframework.security.core.Authentication;

import org.springframework.security.crypto.password.PasswordEncoder;

import org.springframework.web.server.ResponseStatusException;

import com.libtrack.backend.dto.request.LoginRequest;
import com.libtrack.backend.dto.response.LoginResponse;

import com.libtrack.backend.repository.UserRepository;
import com.libtrack.backend.repository.RoleRepository;

import com.libtrack.backend.security.JwtService;

@ExtendWith(MockitoExtension.class)
class AuthLoginServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private RoleRepository roleRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private AuthenticationManager authenticationManager;

    @Mock
    private JwtService jwtService;

    @Mock
    private Authentication authentication;

    @InjectMocks
    private AuthService authService;

    // TEST 1: Successful login generates JWT
    @Test
    void login_returnsJwtForValidCredentials() {

        LoginRequest request = createLoginRequest();

        when(authenticationManager.authenticate(
                any(UsernamePasswordAuthenticationToken.class)
        )).thenReturn(authentication);

        when(authentication.getName())
                .thenReturn("rahul@example.com");

        when(jwtService.generateToken(authentication))
                .thenReturn("sample-jwt-token");

        when(jwtService.extractRoles(authentication))
                .thenReturn(Set.of("MEMBER"));

        LoginResponse response = authService.login(request);

        assertEquals(
                "sample-jwt-token",
                response.getAccessToken()
        );

        assertEquals(
                "rahul@example.com",
                response.getEmail()
        );

        assertEquals(
                Set.of("MEMBER"),
                response.getRoles()
        );

        verify(jwtService).generateToken(authentication);

        verify(jwtService).extractRoles(authentication);
    }

    // TEST 2: Normalize email before authentication
    @Test
    void login_normalizesEmailBeforeAuthentication() {

        LoginRequest request = createLoginRequest();

        request.setEmail("  RAHUL@EXAMPLE.COM  ");

        when(authenticationManager.authenticate(
                any(UsernamePasswordAuthenticationToken.class)
        )).thenReturn(authentication);

        when(authentication.getName())
                .thenReturn("rahul@example.com");

        when(jwtService.generateToken(authentication))
                .thenReturn("sample-jwt-token");

        when(jwtService.extractRoles(authentication))
                .thenReturn(Set.of("MEMBER"));

        authService.login(request);

        ArgumentCaptor<UsernamePasswordAuthenticationToken>
                tokenCaptor = ArgumentCaptor.forClass(
                        UsernamePasswordAuthenticationToken.class
                );

        verify(authenticationManager)
                .authenticate(tokenCaptor.capture());

        UsernamePasswordAuthenticationToken capturedToken =
                tokenCaptor.getValue();

        assertEquals(
                "rahul@example.com",
                capturedToken.getPrincipal()
        );

        assertEquals(
                "LibraryTest123",
                capturedToken.getCredentials()
        );
    }

    // TEST 3: Reject incorrect credentials
    @Test
    void login_rejectsIncorrectPassword() {

        LoginRequest request = createLoginRequest();

        request.setPassword("WrongPassword123");

        when(authenticationManager.authenticate(
                any(UsernamePasswordAuthenticationToken.class)
        )).thenThrow(
                new BadCredentialsException(
                        "Bad credentials"
                )
        );

        ResponseStatusException exception =
                assertThrows(
                        ResponseStatusException.class,
                        () -> authService.login(request)
                );

        assertEquals(
                HttpStatus.UNAUTHORIZED,
                exception.getStatusCode()
        );

        assertEquals(
                "Invalid email or password",
                exception.getReason()
        );

        verifyNoInteractions(jwtService);
    }

    // TEST 4: Reject disabled user account
    @Test
    void login_rejectsDisabledAccount() {

        LoginRequest request = createLoginRequest();

        when(authenticationManager.authenticate(
                any(UsernamePasswordAuthenticationToken.class)
        )).thenThrow(
                new DisabledException(
                        "Account is disabled"
                )
        );

        ResponseStatusException exception =
                assertThrows(
                        ResponseStatusException.class,
                        () -> authService.login(request)
                );

        assertEquals(
                HttpStatus.UNAUTHORIZED,
                exception.getStatusCode()
        );

        assertEquals(
                "Invalid email or password",
                exception.getReason()
        );

        verifyNoInteractions(jwtService);
    }

    // TEST 5: Reject passwords exceeding 72 bytes
    @Test
    void login_rejectsPasswordOver72Bytes() {

        LoginRequest request = createLoginRequest();

        request.setPassword("\u00E9".repeat(40));

        ResponseStatusException exception =
                assertThrows(
                        ResponseStatusException.class,
                        () -> authService.login(request)
                );

        assertEquals(
                HttpStatus.BAD_REQUEST,
                exception.getStatusCode()
        );

        assertEquals(
                "Password must not exceed 72 bytes",
                exception.getReason()
        );

        verifyNoInteractions(authenticationManager);

        verifyNoInteractions(jwtService);
    }

    // TEST 6: Never generate JWT when authentication
    // fails due to an internal service problem
    @Test
    void login_doesNotGenerateJwtWhenAuthenticationFails() {

        LoginRequest request = createLoginRequest();

        when(authenticationManager.authenticate(
                any(UsernamePasswordAuthenticationToken.class)
        )).thenThrow(
                new AuthenticationServiceException(
                        "Authentication service unavailable"
                )
        );

        assertThrows(
                AuthenticationServiceException.class,
                () -> authService.login(request)
        );

        verifyNoInteractions(jwtService);
    }

    // Helper method: Create a sample login request
    private LoginRequest createLoginRequest() {

        LoginRequest request = new LoginRequest();

        request.setEmail("rahul@example.com");

        request.setPassword("LibraryTest123");

        return request;
    }
}
