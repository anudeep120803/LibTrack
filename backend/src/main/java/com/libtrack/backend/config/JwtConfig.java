
package com.libtrack.backend.config;

import java.util.Base64;

import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import org.springframework.security.oauth2.core.OAuth2TokenValidator;
import org.springframework.security.oauth2.core.OAuth2TokenValidatorResult;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtValidators;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.security.oauth2.jwt.NimbusJwtEncoder;

import com.libtrack.backend.security.AccountStatusValidator;

@Configuration
public class JwtConfig {

    @Value("${app.jwt.secret}")
    private String jwtSecret;

    @Value("${app.jwt.issuer}")
    private String issuer;

    // Convert the Base64 secret into a signing key
    @Bean
    public SecretKey jwtSecretKey() {

        byte[] keyBytes = Base64.getDecoder()
                .decode(jwtSecret);

        if (keyBytes.length < 32) {

            throw new IllegalArgumentException(
                    "JWT secret must contain at least 32 bytes"
            );
        }

        return new SecretKeySpec(
                keyBytes,
                "HmacSHA256"
        );
    }

    // Create and sign JWT tokens
    @Bean
    public JwtEncoder jwtEncoder(
            SecretKey jwtSecretKey) {

        return NimbusJwtEncoder
                .withSecretKey(jwtSecretKey)
                .algorithm(MacAlgorithm.HS256)
                .build();
    }

    // Verify and decode JWT tokens
    @Bean
    public JwtDecoder jwtDecoder(
            SecretKey jwtSecretKey,
            AccountStatusValidator accountStatusValidator) {

        NimbusJwtDecoder decoder = NimbusJwtDecoder
                .withSecretKey(jwtSecretKey)
                .macAlgorithm(MacAlgorithm.HS256)
                .build();

        // Standard JWT validation
        OAuth2TokenValidator<Jwt> standardValidator =
                JwtValidators.createDefaultWithIssuer(issuer);

        // Run standard validation before checking the account
        decoder.setJwtValidator(jwt -> {

            OAuth2TokenValidatorResult result =
                    standardValidator.validate(jwt);

            if (result.hasErrors()) {

                return result;
            }

            return accountStatusValidator.validate(jwt);
        });

        return decoder;
    }
}
