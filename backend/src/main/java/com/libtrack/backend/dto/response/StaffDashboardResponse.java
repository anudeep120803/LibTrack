
package com.libtrack.backend.dto.response;

public record StaffDashboardResponse(

        long totalBooks,
        long totalAuthors,
        long totalCategories,

        long totalMembers,
        long enabledMembers,

        long totalCopies,
        long availableCopies,
        long borrowedCopies,
        long maintenanceCopies,
        long lostCopies,

        long totalLoans,
        long activeLoans,
        long returnedLoans,
        long overdueLoans

) {
}
