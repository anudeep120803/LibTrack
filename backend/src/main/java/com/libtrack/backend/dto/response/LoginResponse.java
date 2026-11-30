
package com.libtrack.backend.dto.response;

import java.util.Set;

public class LoginResponse {

    private final String accessToken;

    private final String tokenType;

    private final long expiresIn;

    private final String email;

    private final Set<String> roles;

    public LoginResponse(
            String accessToken,
            long expiresIn,
            String email,
            Set<String> roles) {

        this.accessToken = accessToken;
        this.tokenType = "Bearer";
        this.expiresIn = expiresIn;
        this.email = email;
        this.roles = Set.copyOf(roles);
    }

    public String getAccessToken() {
        return accessToken;
    }

    public String getTokenType() {
        return tokenType;
    }

    public long getExpiresIn() {
        return expiresIn;
    }

    public String getEmail() {
        return email;
    }

    public Set<String> getRoles() {
        return roles;
    }
}
