package com.codeb.mis.auth.passwordreset;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record ResetPasswordRequest(
        @NotBlank(message = "Reset token is required.")
        @Size(max = 64, message = "Reset token is invalid.")
        String token,

        @NotBlank(message = "Password is required.")
        @Pattern(
                regexp = "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[^A-Za-z0-9\\s])\\S{8,72}$",
                message = "Password must be 8-72 characters and include uppercase, lowercase, a number, and a symbol.")
        String password,

        @NotBlank(message = "Confirm password is required.")
        @Size(max = 72, message = "Confirm password must be at most 72 characters.")
        String confirmPassword) {
}
