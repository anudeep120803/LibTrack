
package com.libtrack.backend.dto.response;

import java.util.Set;

public class UserResponse {

    private final Long id;

    private final String fullName;

    private final String email;

    private final boolean enabled;

    private final Set<String> roles;

    public UserResponse(
            Long id,
            String fullName,
            String email,
            boolean enabled,
            Set<String> roles) {

        this.id = id;
        this.fullName = fullName;
        this.email = email;
        this.enabled = enabled;
        this.roles = Set.copyOf(roles);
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

    public boolean isEnabled() {
        return enabled;
    }

    public Set<String> getRoles() {
        return roles;
    }
}
