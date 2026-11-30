
package com.libtrack.backend.dto.response;

import java.util.Set;

public class RegisterResponse {

    private Long id;

    private String fullName;

    private String email;

    private Set<String> roles;

    private String message;

    public RegisterResponse(
            Long id,
            String fullName,
            String email,
            Set<String> roles,
            String message) {

        this.id = id;
        this.fullName = fullName;
        this.email = email;
        this.roles = roles;
        this.message = message;
    }

    public Long getId() {
        return id;
    }

    public String getFullName() {
        return fullName;
    }

    public String getEmail() {
        return email;
    }

    public Set<String> getRoles() {
        return roles;
    }

    public String getMessage() {
        return message;
    }
}
