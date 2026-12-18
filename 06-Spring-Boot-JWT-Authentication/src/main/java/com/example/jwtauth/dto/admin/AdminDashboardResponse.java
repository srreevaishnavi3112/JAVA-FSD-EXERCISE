package com.example.jwtauth.dto.admin;

import java.util.List;

import com.example.jwtauth.dto.user.UserSummaryResponse;

/* What GET /api/admin/dashboard returns: user statistics and the newest accounts. */
public record AdminDashboardResponse(
        long totalUsers,
        long adminCount,
        long userCount,
        List<UserSummaryResponse> recentUsers
) {}
