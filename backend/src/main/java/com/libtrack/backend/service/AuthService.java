
package com.libtrack.backend.service;

import java.nio.charset.StandardCharsets;
import java.util.Locale;
import java.util.Set;

import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AccountStatusException;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.libtrack.backend.dto.request.LoginRequest;
import com.libtrack.backend.dto.request.RegisterRequest;
import com.libtrack.backend.dto.response.LoginResponse;
import com.libtrack.backend.dto.response.RegisterResponse;
import com.libtrack.backend.entity.Role;
import com.libtrack.backend.entity.User;
import com.libtrack.backend.repository.RoleRepository;
import com.libtrack.backend.repository.UserRepository;
import com.libtrack.backend.security.JwtService;

@Service
public class AuthService {

    private final UserRepository userRepository;

    private final RoleRepository roleRepository;

    private final PasswordEncoder passwordEncoder;

    private final AuthenticationManager authenticationManager;

    private final JwtService jwtService;

    public AuthService(
            UserRepository userRepository,
            RoleRepository roleRepository,
            PasswordEncoder passwordEncoder,
            AuthenticationManager authenticationManager,
            JwtService jwtService) {

        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.passwordEncoder = passwordEncoder;
        this.authenticationManager = authenticationManager;
        this.jwtService = jwtService;
    }

    // Register a new library member
    @Transactional
    public RegisterResponse register(RegisterRequest request) {

        String email = request.getEmail()
                .trim()
                .toLowerCase(Locale.ROOT);

        // Check for duplicate email
        if (userRepository.existsByEmail(email)) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "An account with this email already exists"
            );
        }

        // Check BCrypt password byte limit
        if (request.getPassword()
                .getBytes(StandardCharsets.UTF_8).length > 72) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Password must not exceed 72 bytes"
            );
        }

        // Retrieve the default MEMBER role
        Role memberRole = roleRepository.findByName("MEMBER")
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.INTERNAL_SERVER_ERROR,
                                "Default member role is not configured"
                        )
                );

        User user = new User();

        user.setFullName(request.getFullName().trim());
        user.setEmail(email);

        // Hash password before saving
        user.setPasswordHash(
                passwordEncoder.encode(request.getPassword())
        );

        user.setEnabled(true);

        // Assign MEMBER role
        user.getRoles().add(memberRole);

        User savedUser = userRepository.save(user);

        return new RegisterResponse(
                savedUser.getId(),
                savedUser.getFullName(),
                savedUser.getEmail(),
                Set.of(memberRole.getName()),
                "Registration successful"
        );
    }

    // Authenticate a user and generate a JWT
    public LoginResponse login(LoginRequest request) {

        String email = request.getEmail()
                .trim()
                .toLowerCase(Locale.ROOT);

        // Check BCrypt password byte limit
        if (request.getPassword()
                .getBytes(StandardCharsets.UTF_8).length > 72) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Password must not exceed 72 bytes"
            );
        }

        Authentication authentication;

        try {

            authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(
                            email,
                            request.getPassword()
                    )
            );

        } catch (BadCredentialsException | AccountStatusException exception) {

            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Invalid email or password"
            );
        }

        // Generate JWT after successful authentication
        String accessToken =
                jwtService.generateToken(authentication);

        // Retrieve authenticated user's roles
        Set<String> roles =
                jwtService.extractRoles(authentication);

        // Return the login response
        return new LoginResponse(
                accessToken,
                jwtService.getExpiration(),
                authentication.getName(),
                roles
        );
    }
}
