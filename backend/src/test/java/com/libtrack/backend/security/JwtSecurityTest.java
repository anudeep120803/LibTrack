
package com.libtrack.backend.security;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import static org.mockito.Mockito.when;
import static org.mockito.Mockito.verifyNoInteractions;

import java.nio.charset.StandardCharsets;
import java.security.SecureRandom;
import java.time.Instant;
import java.util.Base64;
import java.util.List;
import java.util.Optional;

import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.security.oauth2.jwt.JwtException;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.NimbusJwtEncoder;

import org.springframework.test.util.ReflectionTestUtils;

import com.libtrack.backend.config.JwtConfig;
import com.libtrack.backend.entity.User;
import com.libtrack.backend.repository.UserRepository;

@ExtendWith(MockitoExtension.class)
class JwtSecurityTest {

    @Mock
    private UserRepository userRepository;

    private JwtEncoder jwtEncoder;

    private JwtDecoder jwtDecoder;

    private static final String ISSUER = "libtrack";

    private static final String EMAIL =
            "rahul@example.com";

    @BeforeEach
    void setUp() {

        // Generate a temporary secret for testing
        byte[] keyBytes = new byte[32];

        new SecureRandom().nextBytes(keyBytes);

        String testSecret = Base64.getEncoder()
                .encodeToString(keyBytes);

        // Use our actual JWT configuration
        JwtConfig jwtConfig = new JwtConfig();

        ReflectionTestUtils.setField(
                jwtConfig,
                "jwtSecret",
                testSecret
        );

        ReflectionTestUtils.setField(
                jwtConfig,
                "issuer",
                ISSUER
        );

        SecretKey secretKey =
                jwtConfig.jwtSecretKey();

        AccountStatusValidator accountValidator =
                new AccountStatusValidator(userRepository);

        jwtEncoder =
                jwtConfig.jwtEncoder(secretKey);

        jwtDecoder = jwtConfig.jwtDecoder(
                secretKey,
                accountValidator
        );
    }

    // TEST 1: Generate a real signed JWT
    @Test
    void generateToken_createsSignedJwt() {

        String token = createValidToken();

        assertNotNull(token);

        assertEquals(
                3,
                token.split("\\.").length
        );
    }

    // TEST 2: Decode a valid JWT
    @Test
    void decodeToken_acceptsValidJwt() {

        mockEnabledUser();

        String token = createValidToken();

        Jwt decodedJwt = jwtDecoder.decode(token);

        assertEquals(
                EMAIL,
                decodedJwt.getSubject()
        );

        // FIXED: Read issuer as a String, not a URL
        assertEquals(
                ISSUER,
                decodedJwt.getClaimAsString("iss")
        );

        assertEquals(
                List.of("MEMBER"),
                decodedJwt.getClaimAsStringList("roles")
        );

        assertEquals(
                "HS256",
                decodedJwt.getHeaders().get("alg")
        );

        assertNotNull(decodedJwt.getIssuedAt());

        assertNotNull(decodedJwt.getExpiresAt());

        assertTrue(
                decodedJwt.getExpiresAt()
                        .isAfter(Instant.now())
        );
    }

    // TEST 3: Reject a tampered JWT
    @Test
    void decodeToken_rejectsTamperedPayload() {

        String token = createValidToken();

        String[] parts = token.split("\\.");

        // Modify the payload without re-signing the token
        String payload = new String(
                Base64.getUrlDecoder().decode(parts[1]),
                StandardCharsets.UTF_8
        );

        String modifiedPayload =
                payload.replace("MEMBER", "ADMIN");

        String encodedPayload =
                Base64.getUrlEncoder()
                        .withoutPadding()
                        .encodeToString(
                            modifiedPayload.getBytes(
                                StandardCharsets.UTF_8
                            )
                        );

        String tamperedToken =
                parts[0] + "."
                + encodedPayload + "."
                + parts[2];

        assertThrows(
                JwtException.class,
                () -> jwtDecoder.decode(tamperedToken)
        );

        verifyNoInteractions(userRepository);
    }

    // TEST 4: Reject JWT signed with another secret
    @Test
    void decodeToken_rejectsWrongSigningKey() {

        byte[] differentKeyBytes = new byte[32];

        new SecureRandom().nextBytes(
                differentKeyBytes
        );

        SecretKey differentKey = new SecretKeySpec(
                differentKeyBytes,
                "HmacSHA256"
        );

        JwtEncoder differentEncoder =
                NimbusJwtEncoder
                        .withSecretKey(differentKey)
                        .algorithm(MacAlgorithm.HS256)
                        .build();

        Instant now = Instant.now();

        String token = createToken(
                differentEncoder,
                ISSUER,
                now,
                now.plusSeconds(1800)
        );

        assertThrows(
                JwtException.class,
                () -> jwtDecoder.decode(token)
        );

        verifyNoInteractions(userRepository);
    }

    // TEST 5: Reject an expired JWT
    @Test
    void decodeToken_rejectsExpiredJwt() {

        Instant now = Instant.now();

        String expiredToken = createToken(
                jwtEncoder,
                ISSUER,
                now.minusSeconds(3600),
                now.minusSeconds(120)
        );

        assertThrows(
                JwtException.class,
                () -> jwtDecoder.decode(expiredToken)
        );

        verifyNoInteractions(userRepository);
    }

    // TEST 6: Reject an incorrect issuer
    @Test
    void decodeToken_rejectsIncorrectIssuer() {

        Instant now = Instant.now();

        String token = createToken(
                jwtEncoder,
                "unknown-application",
                now,
                now.plusSeconds(1800)
        );

        assertThrows(
                JwtException.class,
                () -> jwtDecoder.decode(token)
        );

        verifyNoInteractions(userRepository);
    }

    // TEST 7: Reject JWT of a disabled account
    @Test
    void decodeToken_rejectsDisabledUser() {

        User user = new User();

        user.setEmail(EMAIL);
        user.setEnabled(false);

        when(userRepository.findByEmail(EMAIL))
                .thenReturn(Optional.of(user));

        String token = createValidToken();

        assertThrows(
                JwtException.class,
                () -> jwtDecoder.decode(token)
        );
    }

    // TEST 8: Reject JWT of a nonexistent account
    @Test
    void decodeToken_rejectsNonexistentUser() {

        when(userRepository.findByEmail(EMAIL))
                .thenReturn(Optional.empty());

        String token = createValidToken();

        assertThrows(
                JwtException.class,
                () -> jwtDecoder.decode(token)
        );
    }

    // Helper: Simulate an enabled account
    private void mockEnabledUser() {

        User user = new User();

        user.setEmail(EMAIL);
        user.setEnabled(true);

        when(userRepository.findByEmail(EMAIL))
                .thenReturn(Optional.of(user));
    }

    // Helper: Generate a valid JWT
    private String createValidToken() {

        Instant now = Instant.now();

        return createToken(
                jwtEncoder,
                ISSUER,
                now,
                now.plusSeconds(1800)
        );
    }

    // Helper: Generate a signed JWT with custom claims
    private String createToken(
            JwtEncoder encoder,
            String issuer,
            Instant issuedAt,
            Instant expiresAt) {

        JwtClaimsSet claims = JwtClaimsSet.builder()
                .issuer(issuer)
                .subject(EMAIL)
                .issuedAt(issuedAt)
                .expiresAt(expiresAt)
                .claim("roles", List.of("MEMBER"))
                .build();

        JwsHeader header = JwsHeader
                .with(MacAlgorithm.HS256)
                .build();

        return encoder.encode(
                JwtEncoderParameters.from(
                        header,
                        claims
                )
        ).getTokenValue();
    }
}
