package com.codeb.mis.user;

import java.time.LocalDateTime;

public record UserSummaryResponse(
        Integer userId,
        String fullName,
        String email,
        Role role,
        UserStatus status,
        boolean emailVerified,
        LocalDateTime createdAt) {

    public static UserSummaryResponse from(User user) {
        return new UserSummaryResponse(
                user.getUserId(),
                user.getFullName(),
                user.getEmail(),
                user.getRole(),
                user.getStatus(),
                user.isEmailVerified(),
                user.getCreatedAt());
    }
}
