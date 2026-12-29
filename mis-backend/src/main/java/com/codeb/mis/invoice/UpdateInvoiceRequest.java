package com.codeb.mis.invoice;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record UpdateInvoiceRequest(
        @NotBlank(message = "Email ID is required.")
        @Email(message = "Please enter a valid email address.")
        @Size(max = 255, message = "Email ID must not exceed 255 characters.")
        String emailId
) {
    public UpdateInvoiceRequest {
        emailId = emailId == null ? null : emailId.trim();
    }
}
