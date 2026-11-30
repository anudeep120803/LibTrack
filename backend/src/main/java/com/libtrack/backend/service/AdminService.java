
package com.libtrack.backend.service;

import java.nio.charset.StandardCharsets;
import java.util.Locale;
import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.libtrack.backend.dto.request.CreateLibrarianRequest;
import com.libtrack.backend.dto.request.UpdateUserStatusRequest;
import com.libtrack.backend.dto.response.PageResponse;
import com.libtrack.backend.dto.response.UserResponse;
import com.libtrack.backend.entity.Role;
import com.libtrack.backend.entity.User;
import com.libtrack.backend.repository.RoleRepository;
import com.libtrack.backend.repository.UserRepository;

@Service
@Transactional(readOnly = true)
public class AdminService {

    private final UserRepository userRepository;

    private final RoleRepository roleRepository;

    private final PasswordEncoder passwordEncoder;

    public AdminService(
            UserRepository userRepository,
            RoleRepository roleRepository,
            PasswordEncoder passwordEncoder) {

        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.passwordEncoder = passwordEncoder;
    }

    // Retrieve users with pagination, sorting and filtering
    public PageResponse<UserResponse> getAllUsers(
            int page,
            int size,
            String sortBy,
            String sortDir,
            String search,
            String role,
            Boolean enabled) {

        // Validate page number
        if (page < 0) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Page number must not be negative"
            );
        }

        // Limit maximum page size
        if (size < 1 || size > 100) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Page size must be between 1 and 100"
            );
        }

        // Allow only supported sorting fields
        Set<String> allowedSortFields =
                Set.of("id", "fullName", "email", "enabled");

        if (!allowedSortFields.contains(sortBy)) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Invalid sorting field"
            );
        }

        // Validate sorting direction
        if (!"asc".equalsIgnoreCase(sortDir)
                && !"desc".equalsIgnoreCase(sortDir)) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Sort direction must be asc or desc"
            );
        }

        Sort.Direction direction =
                Sort.Direction.fromString(sortDir);

        Sort sort = Sort.by(direction, sortBy);

        // Stable ordering for identical values
        if (!"id".equals(sortBy)) {
            sort = sort.and(Sort.by("id"));
        }

        Pageable pageable = PageRequest.of(
                page,
                size,
                sort
        );

        // Normalize search keyword
        String keyword = search == null
                ? ""
                : search.trim().toLowerCase(Locale.ROOT);

        // Normalize role filter
        String roleFilter =
                role == null || role.isBlank()
                ? null
                : role.trim().toUpperCase(Locale.ROOT);

        if (roleFilter != null
                && !Set.of("ADMIN", "LIBRARIAN", "MEMBER")
                        .contains(roleFilter)) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Invalid role filter"
            );
        }

        // Retrieve matching users
        Page<User> users = userRepository.searchUsers(
                keyword,
                roleFilter,
                enabled,
                pageable
        );

        // Convert entities into safe response DTOs
        Page<UserResponse> responses =
                users.map(this::mapToResponse);

        return new PageResponse<>(responses);
    }

    // Retrieve a specific user by ID
    public UserResponse getUserById(Long id) {

        User user = userRepository.findById(id)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "User not found with ID: " + id
                        )
                );

        return mapToResponse(user);
    }

    // Create a new librarian account
    @Transactional
    public UserResponse createLibrarian(
            CreateLibrarianRequest request) {

        String email = request.getEmail()
                .trim()
                .toLowerCase(Locale.ROOT);

        if (userRepository.existsByEmail(email)) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "An account with this email already exists"
            );
        }

        if (request.getPassword()
                .getBytes(StandardCharsets.UTF_8).length > 72) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Password must not exceed 72 bytes"
            );
        }

        Role librarianRole = roleRepository
                .findByName("LIBRARIAN")
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.INTERNAL_SERVER_ERROR,
                                "LIBRARIAN role is not configured"
                        )
                );

        User librarian = new User();

        librarian.setFullName(
                request.getFullName().trim()
        );

        librarian.setEmail(email);

        librarian.setPasswordHash(
                passwordEncoder.encode(
                        request.getPassword()
                )
        );

        librarian.setEnabled(true);

        librarian.getRoles().add(librarianRole);

        User savedLibrarian =
                userRepository.save(librarian);

        return mapToResponse(savedLibrarian);
    }

    // Enable or disable a user account
    @Transactional
    public UserResponse updateUserStatus(
            Long id,
            UpdateUserStatusRequest request) {

        User user = userRepository.findById(id)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "User not found with ID: " + id
                        )
                );

        boolean isAdmin = user.getRoles()
                .stream()
                .anyMatch(role ->
                        "ADMIN".equals(role.getName())
                );

        if (isAdmin && Boolean.FALSE.equals(
                request.getEnabled())) {

            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Administrator accounts cannot be disabled"
            );
        }

        user.setEnabled(request.getEnabled());

        User updatedUser = userRepository.save(user);

        return mapToResponse(updatedUser);
    }

    // Convert User entity into safe response DTO
    private UserResponse mapToResponse(User user) {

        Set<String> roles = user.getRoles()
                .stream()
                .map(Role::getName)
                .collect(Collectors.toSet());

        return new UserResponse(
                user.getId(),
                user.getFullName(),
                user.getEmail(),
                user.isEnabled(),
                roles
        );
    }
}
