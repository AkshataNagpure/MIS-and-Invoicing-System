package com.codeb.mis.user;

import java.util.List;

public record AdminDashboardResponse(
        long totalUsers,
        long activeUsers,
        long inactiveUsers,
        List<UserSummaryResponse> recentUsers) {
}
