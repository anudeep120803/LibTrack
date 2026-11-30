
package com.libtrack.backend.repository;

import java.time.Instant;
import java.sql.Timestamp;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import com.libtrack.backend.dto.response.StaffDashboardResponse;

@Repository
public class DashboardRepository {

    private final JdbcTemplate jdbcTemplate;

    public DashboardRepository(
            JdbcTemplate jdbcTemplate) {

        this.jdbcTemplate = jdbcTemplate;
    }

    // Retrieve library-wide statistics
    public StaffDashboardResponse getStaffStatistics(
            Instant now) {

        String sql = """
                SELECT
                    (SELECT COUNT(*) FROM books)
                        AS total_books,

                    (SELECT COUNT(*) FROM authors)
                        AS total_authors,

                    (SELECT COUNT(*) FROM categories)
                        AS total_categories,

                    (
                        SELECT COUNT(DISTINCT u.id)
                        FROM users u
                        JOIN user_roles ur
                            ON u.id = ur.user_id
                        JOIN roles r
                            ON ur.role_id = r.id
                        WHERE r.name = 'MEMBER'
                    ) AS total_members,

                    (
                        SELECT COUNT(DISTINCT u.id)
                        FROM users u
                        JOIN user_roles ur
                            ON u.id = ur.user_id
                        JOIN roles r
                            ON ur.role_id = r.id
                        WHERE r.name = 'MEMBER'
                        AND u.enabled = true
                    ) AS enabled_members,

                    copies.total_copies,
                    copies.available_copies,
                    copies.borrowed_copies,
                    copies.maintenance_copies,
                    copies.lost_copies,

                    loans.total_loans,
                    loans.active_loans,
                    loans.returned_loans,
                    loans.overdue_loans

                FROM (
                    SELECT
                        COUNT(*) AS total_copies,

                        COUNT(*) FILTER (
                            WHERE status = 'AVAILABLE'
                        ) AS available_copies,

                        COUNT(*) FILTER (
                            WHERE status = 'BORROWED'
                        ) AS borrowed_copies,

                        COUNT(*) FILTER (
                            WHERE status = 'MAINTENANCE'
                        ) AS maintenance_copies,

                        COUNT(*) FILTER (
                            WHERE status = 'LOST'
                        ) AS lost_copies

                    FROM book_copies
                ) copies

                CROSS JOIN (
                    SELECT
                        COUNT(*) AS total_loans,

                        COUNT(*) FILTER (
                            WHERE status = 'BORROWED'
                        ) AS active_loans,

                        COUNT(*) FILTER (
                            WHERE status = 'RETURNED'
                        ) AS returned_loans,

                        COUNT(*) FILTER (
                            WHERE status = 'BORROWED'
                            AND due_at < ?
                        ) AS overdue_loans

                    FROM loans
                ) loans
                """;

        return jdbcTemplate.queryForObject(
                sql,

                (rs, rowNum) ->
                        new StaffDashboardResponse(

                                rs.getLong("total_books"),
                                rs.getLong("total_authors"),
                                rs.getLong("total_categories"),

                                rs.getLong("total_members"),
                                rs.getLong("enabled_members"),

                                rs.getLong("total_copies"),
                                rs.getLong("available_copies"),
                                rs.getLong("borrowed_copies"),
                                rs.getLong("maintenance_copies"),
                                rs.getLong("lost_copies"),

                                rs.getLong("total_loans"),
                                rs.getLong("active_loans"),
                                rs.getLong("returned_loans"),
                                rs.getLong("overdue_loans")
                        ),

                Timestamp.from(now)
        );
    }
}
