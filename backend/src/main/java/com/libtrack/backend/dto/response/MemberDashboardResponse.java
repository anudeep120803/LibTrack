
package com.libtrack.backend.dto.response;

import java.util.List;

public record MemberDashboardResponse(

        long totalLoans,
        long activeLoans,
        long returnedLoans,
        long overdueLoans,

        List<LoanResponse> recentLoans

) {
}
