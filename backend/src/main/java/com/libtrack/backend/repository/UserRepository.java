
package com.libtrack.backend.repository;

import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.libtrack.backend.entity.User;

public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findByEmail(String email);

    boolean existsByEmail(String email);

    boolean existsByRoles_Name(String name);

    // Search, filter and paginate users
    @Query("""
        SELECT u FROM User u
        WHERE (
            :search = ''
            OR LOWER(u.fullName) LIKE CONCAT('%', :search, '%')
            OR LOWER(u.email) LIKE CONCAT('%', :search, '%')
        )
        AND (
            :role IS NULL
            OR EXISTS (
                SELECT r.id FROM User usr
                JOIN usr.roles r
                WHERE usr.id = u.id
                AND r.name = :role
            )
        )
        AND (
            :enabled IS NULL
            OR u.enabled = :enabled
        )
        """)
    Page<User> searchUsers(
            @Param("search") String search,
            @Param("role") String role,
            @Param("enabled") Boolean enabled,
            Pageable pageable);
}
