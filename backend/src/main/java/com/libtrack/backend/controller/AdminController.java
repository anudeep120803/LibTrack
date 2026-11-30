
package com.libtrack.backend.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;

import com.libtrack.backend.dto.request.CreateLibrarianRequest;
import com.libtrack.backend.dto.request.UpdateUserStatusRequest;
import com.libtrack.backend.dto.response.PageResponse;
import com.libtrack.backend.dto.response.UserResponse;
import com.libtrack.backend.service.AdminService;

@RestController
@RequestMapping("/api/v1/admin")
public class AdminController {

    private final AdminService adminService;

    public AdminController(AdminService adminService) {

        this.adminService = adminService;
    }

    // Retrieve users with pagination and filtering
    @GetMapping("/users")
    public ResponseEntity<PageResponse<UserResponse>> getAllUsers(

            @RequestParam(
                name = "page",
                defaultValue = "0"
            ) int page,

            @RequestParam(
                name = "size",
                defaultValue = "10"
            ) int size,

            @RequestParam(
                name = "sortBy",
                defaultValue = "id"
            ) String sortBy,

            @RequestParam(
                name = "sortDir",
                defaultValue = "asc"
            ) String sortDir,

            @RequestParam(
                name = "search",
                defaultValue = ""
            ) String search,

            @RequestParam(
                name = "role",
                required = false
            ) String role,

            @RequestParam(
                name = "enabled",
                required = false
            ) Boolean enabled) {

        return ResponseEntity.ok(
                adminService.getAllUsers(
                        page,
                        size,
                        sortBy,
                        sortDir,
                        search,
                        role,
                        enabled
                )
        );
    }

    // Retrieve a specific user by ID
    @GetMapping("/users/{id}")
    public ResponseEntity<UserResponse> getUserById(
            @PathVariable("id") Long id) {

        return ResponseEntity.ok(
                adminService.getUserById(id)
        );
    }

    // Create a new librarian
    @PostMapping("/librarians")
    public ResponseEntity<UserResponse> createLibrarian(
            @Valid @RequestBody
            CreateLibrarianRequest request) {

        UserResponse response =
                adminService.createLibrarian(request);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }

    // Enable or disable a user account
    @PatchMapping("/users/{id}/status")
    public ResponseEntity<UserResponse> updateUserStatus(
            @PathVariable("id") Long id,
            @Valid @RequestBody
            UpdateUserStatusRequest request) {

        UserResponse response =
                adminService.updateUserStatus(id, request);

        return ResponseEntity.ok(response);
    }
}
