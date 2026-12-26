package com.codeb.mis.auth;

import com.codeb.mis.user.Role;
import com.codeb.mis.user.User;
import com.codeb.mis.user.UserStatus;

public record RegisterResponse(
        String message,
        Integer userId,
        String fullName,
        String email,
        Role role,
        UserStatus status,
        boolean emailVerified) {

    public static RegisterResponse from(User user) {
        return new RegisterResponse(
                "Registration successful.",
                user.getUserId(),
                user.getFullName(),
                user.getEmail(),
                user.getRole(),
                user.getStatus(),
                user.isEmailVerified());
    }
}
