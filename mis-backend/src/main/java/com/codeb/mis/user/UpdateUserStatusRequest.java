package com.codeb.mis.user;

import jakarta.validation.constraints.NotNull;

public record UpdateUserStatusRequest(
        @NotNull(message = "Status is required.")
        UserStatus status) {
}
