
package com.libtrack.backend.security;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

class PasswordEncoderTest {

    private final PasswordEncoder passwordEncoder =
            new BCryptPasswordEncoder();

    // TEST 1: Password should be hashed
    @Test
    void encode_shouldNotReturnPlainTextPassword() {

        String rawPassword = "TestPassword123";

        String hashedPassword =
                passwordEncoder.encode(rawPassword);

        assertNotEquals(rawPassword, hashedPassword);
    }

    // TEST 2: Correct password should match
    @Test
    void matches_whenPasswordIsCorrect_returnsTrue() {

        String rawPassword = "TestPassword123";

        String hashedPassword =
                passwordEncoder.encode(rawPassword);

        assertTrue(
                passwordEncoder.matches(rawPassword, hashedPassword)
        );
    }

    // TEST 3: Incorrect password should not match
    @Test
    void matches_whenPasswordIsIncorrect_returnsFalse() {

        String hashedPassword =
                passwordEncoder.encode("TestPassword123");

        assertFalse(
                passwordEncoder.matches(
                        "WrongPassword",
                        hashedPassword
                )
        );
    }

    // TEST 4: Same password produces different hashes
    @Test
    void encode_samePassword_producesDifferentHashes() {

        String rawPassword = "TestPassword123";

        String firstHash =
                passwordEncoder.encode(rawPassword);

        String secondHash =
                passwordEncoder.encode(rawPassword);

        assertNotEquals(firstHash, secondHash);

        assertTrue(passwordEncoder.matches(rawPassword, firstHash));
        assertTrue(passwordEncoder.matches(rawPassword, secondHash));
    }
}
