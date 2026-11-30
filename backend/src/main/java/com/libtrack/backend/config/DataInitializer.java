
package com.libtrack.backend.config;

import java.nio.charset.StandardCharsets;
import java.util.Locale;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import com.libtrack.backend.entity.Role;
import com.libtrack.backend.entity.User;
import com.libtrack.backend.repository.RoleRepository;
import com.libtrack.backend.repository.UserRepository;

@Component
public class DataInitializer implements CommandLineRunner {

    private final RoleRepository roleRepository;

    private final UserRepository userRepository;

    private final PasswordEncoder passwordEncoder;

    @Value("${ADMIN_EMAIL:}")
    private String adminEmail;

    @Value("${ADMIN_PASSWORD:}")
    private String adminPassword;

    public DataInitializer(
            RoleRepository roleRepository,
            UserRepository userRepository,
            PasswordEncoder passwordEncoder) {

        this.roleRepository = roleRepository;
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional
    public void run(String... args) {

        // Initialize application roles
        createRoleIfNotExists("ADMIN");
        createRoleIfNotExists("LIBRARIAN");
        createRoleIfNotExists("MEMBER");

        // Initialize the first administrator
        createAdminIfNotExists();
    }

    private void createRoleIfNotExists(String roleName) {

        if (roleRepository.findByName(roleName).isEmpty()) {

            Role role = new Role(roleName);

            roleRepository.save(role);

            System.out.println("Role created: " + roleName);
        }
    }

    private void createAdminIfNotExists() {

        // Do not create another initial administrator
        if (userRepository.existsByRoles_Name("ADMIN")) {
            return;
        }

        // Skip administrator creation if credentials are missing
        if (adminEmail.isBlank() || adminPassword.isBlank()) {

            System.out.println(
                    "Admin initialization skipped: credentials not configured"
            );

            return;
        }

        String email = adminEmail.trim()
                .toLowerCase(Locale.ROOT);

        // Never promote an existing member automatically
        if (userRepository.existsByEmail(email)) {

            throw new IllegalStateException(
                    "Admin email is already registered"
            );
        }

        // Validate administrator password length
        if (adminPassword.length() < 12
                || adminPassword.getBytes(
                        StandardCharsets.UTF_8
                ).length > 72) {

            throw new IllegalStateException(
                    "Admin password must contain at least 12 characters "
                    + "and must not exceed 72 bytes"
            );
        }

        // Retrieve ADMIN role
        Role adminRole = roleRepository.findByName("ADMIN")
                .orElseThrow(() ->
                        new IllegalStateException(
                                "ADMIN role is not configured"
                        )
                );

        // Create administrator account
        User admin = new User();

        admin.setFullName("LibTrack Administrator");
        admin.setEmail(email);

        // Hash the administrator password
        admin.setPasswordHash(
                passwordEncoder.encode(adminPassword)
        );

        admin.setEnabled(true);

        // Assign ADMIN role
        admin.getRoles().add(adminRole);

        // Save administrator
        userRepository.save(admin);

        System.out.println(
                "Initial administrator created successfully"
        );
    }
}
