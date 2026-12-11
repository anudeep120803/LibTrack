package com.libtrack.backend.config;

import java.util.Arrays;
import java.util.List;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import org.springframework.http.HttpMethod;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.ProviderManager;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;

import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.oauth2.server.resource.authentication.JwtGrantedAuthoritiesConverter;

import org.springframework.security.web.SecurityFilterChain;

import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import com.libtrack.backend.security.CustomUserDetailsService;

@Configuration
public class SecurityConfig {

    @Value("${APP_CORS_ALLOWED_ORIGINS:http://localhost:5173,http://127.0.0.1:5173}")
    private String allowedOrigins;

    // BCrypt password hashing
    @Bean
    public PasswordEncoder passwordEncoder() {

        return new BCryptPasswordEncoder();
    }

    // Database-backed authentication provider
    @Bean
    public DaoAuthenticationProvider authenticationProvider(
            CustomUserDetailsService userDetailsService,
            PasswordEncoder passwordEncoder) {

        DaoAuthenticationProvider provider =
                new DaoAuthenticationProvider(userDetailsService);

        provider.setPasswordEncoder(passwordEncoder);

        return provider;
    }

    // Authentication manager used during login
    @Bean
    public AuthenticationManager authenticationManager(
            DaoAuthenticationProvider authenticationProvider) {

        return new ProviderManager(authenticationProvider);
    }

    // Convert JWT roles into Spring Security authorities
    @Bean
    public JwtAuthenticationConverter jwtAuthenticationConverter() {

        JwtGrantedAuthoritiesConverter authoritiesConverter =
                new JwtGrantedAuthoritiesConverter();

        authoritiesConverter.setAuthoritiesClaimName("roles");

        authoritiesConverter.setAuthorityPrefix("ROLE_");

        JwtAuthenticationConverter authenticationConverter =
                new JwtAuthenticationConverter();

        authenticationConverter.setJwtGrantedAuthoritiesConverter(
                authoritiesConverter
        );

        return authenticationConverter;
    }

    // Allow configured frontend origins
    @Bean
    public CorsConfigurationSource corsConfigurationSource() {

        CorsConfiguration configuration =
                new CorsConfiguration();

        List<String> origins = Arrays.stream(
                        allowedOrigins.split(",")
                )
                .map(String::trim)
                .filter(origin -> !origin.isEmpty())
                .toList();

        configuration.setAllowedOrigins(origins);

        configuration.setAllowedMethods(
                List.of(
                        "GET",
                        "POST",
                        "PUT",
                        "PATCH",
                        "DELETE",
                        "OPTIONS"
                )
        );

        configuration.setAllowedHeaders(
                List.of(
                        "Authorization",
                        "Content-Type",
                        "Accept"
                )
        );

        configuration.setAllowCredentials(false);

        configuration.setMaxAge(3600L);

        UrlBasedCorsConfigurationSource source =
                new UrlBasedCorsConfigurationSource();

        source.registerCorsConfiguration(
                "/api/**",
                configuration
        );

        return source;
    }

    // Configure JWT authentication and API permissions
    @Bean
    public SecurityFilterChain securityFilterChain(
            HttpSecurity http,
            JwtAuthenticationConverter jwtAuthenticationConverter)
            throws Exception {

        http
            .cors(cors -> cors.configurationSource(
                    corsConfigurationSource()
            ))

            .csrf(csrf -> csrf.disable())

            .sessionManagement(session -> session
                .sessionCreationPolicy(SessionCreationPolicy.STATELESS)
            )

            .httpBasic(basic -> basic.disable())
            .formLogin(form -> form.disable())

            .authorizeHttpRequests(auth -> auth

                // Public health endpoint
                .requestMatchers(
                    "/api/v1/health"
                ).permitAll()

                // Public authentication endpoints
                .requestMatchers(
                    HttpMethod.POST,
                    "/api/v1/auth/register",
                    "/api/v1/auth/login"
                ).permitAll()

                // Administrator-only APIs
                .requestMatchers(
                    "/api/v1/admin/**"
                ).hasRole("ADMIN")

                // Staff-only member lookup
                .requestMatchers(
                    HttpMethod.GET,
                    "/api/v1/members"
                ).hasAnyRole("ADMIN", "LIBRARIAN")

                // Reject unsupported member operations
                .requestMatchers(
                    "/api/v1/members",
                    "/api/v1/members/**"
                ).denyAll()

                // Staff dashboard
                .requestMatchers(
                    HttpMethod.GET,
                    "/api/v1/dashboard/staff"
                ).hasAnyRole("ADMIN", "LIBRARIAN")

                // Member dashboard
                .requestMatchers(
                    HttpMethod.GET,
                    "/api/v1/dashboard/member"
                ).hasRole("MEMBER")

                // Reject unsupported dashboard operations
                .requestMatchers(
                    "/api/v1/dashboard",
                    "/api/v1/dashboard/**"
                ).denyAll()

                // Member borrowing history
                .requestMatchers(
                    HttpMethod.GET,
                    "/api/v1/loans/me"
                ).hasRole("MEMBER")

                // Staff loan read operations
                .requestMatchers(
                    HttpMethod.GET,
                    "/api/v1/loans",
                    "/api/v1/loans/**"
                ).hasAnyRole("ADMIN", "LIBRARIAN")

                // Staff book issuing
                .requestMatchers(
                    HttpMethod.POST,
                    "/api/v1/loans"
                ).hasAnyRole("ADMIN", "LIBRARIAN")

                // Staff book returns
                .requestMatchers(
                    HttpMethod.PATCH,
                    "/api/v1/loans/*/return"
                ).hasAnyRole("ADMIN", "LIBRARIAN")

                // Reject unsupported loan operations
                .requestMatchers(
                    "/api/v1/loans",
                    "/api/v1/loans/**"
                ).denyAll()

                // Inventory read operations
                .requestMatchers(
                    HttpMethod.GET,
                    "/api/v1/inventory/**"
                ).hasAnyRole("ADMIN", "LIBRARIAN")

                // Create physical book copies
                .requestMatchers(
                    HttpMethod.POST,
                    "/api/v1/inventory/copies"
                ).hasAnyRole("ADMIN", "LIBRARIAN")

                // Reject unsupported inventory operations
                .requestMatchers(
                    "/api/v1/inventory",
                    "/api/v1/inventory/**"
                ).denyAll()

                // Public catalog and availability
                .requestMatchers(
                    HttpMethod.GET,
                    "/api/v1/books",
                    "/api/v1/books/**",
                    "/api/v1/authors",
                    "/api/v1/authors/**",
                    "/api/v1/categories",
                    "/api/v1/categories/**"
                ).permitAll()

                // Create catalog records
                .requestMatchers(
                    HttpMethod.POST,
                    "/api/v1/books",
                    "/api/v1/authors",
                    "/api/v1/categories"
                ).hasAnyRole("ADMIN", "LIBRARIAN")

                // Update catalog records
                .requestMatchers(
                    HttpMethod.PUT,
                    "/api/v1/books/**",
                    "/api/v1/authors/**",
                    "/api/v1/categories/**"
                ).hasAnyRole("ADMIN", "LIBRARIAN")

                // Delete catalog records
                .requestMatchers(
                    HttpMethod.DELETE,
                    "/api/v1/books/**",
                    "/api/v1/authors/**",
                    "/api/v1/categories/**"
                ).hasAnyRole("ADMIN", "LIBRARIAN")

                // Deny unsupported catalog operations
                .requestMatchers(
                    "/api/v1/books",
                    "/api/v1/books/**",
                    "/api/v1/authors",
                    "/api/v1/authors/**",
                    "/api/v1/categories",
                    "/api/v1/categories/**"
                ).denyAll()

                // Remaining APIs require authentication
                .anyRequest().authenticated()
            )

            // JWT Bearer token authentication
            .oauth2ResourceServer(oauth2 -> oauth2
                .jwt(jwt -> jwt
                    .jwtAuthenticationConverter(
                        jwtAuthenticationConverter
                    )
                )
            );

        return http.build();
    }
}