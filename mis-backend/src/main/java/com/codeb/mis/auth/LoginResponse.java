package com.codeb.mis.auth;

import com.codeb.mis.user.Role;
import com.codeb.mis.user.User;
import com.codeb.mis.user.UserStatus;

public record LoginResponse(
        String token,
        String tokenType,
        long expiresInSeconds,
        UserInfo user) {

    public static LoginResponse from(User user, String token, long expiresInSeconds) {
        return new LoginResponse(
                token,
                "Bearer",
                expiresInSeconds,
                new UserInfo(
                        user.getUserId(),
                        user.getFullName(),
                        user.getEmail(),
                        user.getRole(),
                        user.getStatus(),
                        user.isEmailVerified()));
    }

    public record UserInfo(
            Integer userId,
            String fullName,
            String email,
            Role role,
            UserStatus status,
            boolean emailVerified) {
    }
}
