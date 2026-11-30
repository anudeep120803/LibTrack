
package com.libtrack.backend.security;

import org.springframework.security.oauth2.core.OAuth2Error;
import org.springframework.security.oauth2.core.OAuth2TokenValidator;
import org.springframework.security.oauth2.core.OAuth2TokenValidatorResult;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Component;

import com.libtrack.backend.entity.User;
import com.libtrack.backend.repository.UserRepository;

@Component
public class AccountStatusValidator
        implements OAuth2TokenValidator<Jwt> {

    private final UserRepository userRepository;

    public AccountStatusValidator(
            UserRepository userRepository) {

        this.userRepository = userRepository;
    }

    @Override
    public OAuth2TokenValidatorResult validate(Jwt jwt) {

        // Retrieve the user's email from the JWT
        String email = jwt.getSubject();

        // Reject tokens without required claims
        if (email == null || email.isBlank()
                || jwt.getExpiresAt() == null) {

            return invalidToken();
        }

        // Check whether the account exists and is enabled
        boolean accountEnabled = userRepository
                .findByEmail(email)
                .map(User::isEnabled)
                .orElse(false);

        if (!accountEnabled) {

            return invalidToken();
        }

        return OAuth2TokenValidatorResult.success();
    }

    private OAuth2TokenValidatorResult invalidToken() {

        OAuth2Error error = new OAuth2Error(
                "invalid_token",
                "Token is invalid or account is unavailable",
                null
        );

        return OAuth2TokenValidatorResult.failure(error);
    }
}
