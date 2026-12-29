package com.codeb.mis.invoice;

import java.math.BigDecimal;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record CreateInvoiceRequest(
        @NotNull(message = "Estimate ID is required.")
        Integer estimatedId,

        /**
         * Optional existing payment ID when generating (or regenerating) an invoice
         * for a previously recorded payment.
         */
        Integer paymentId,

        /**
         * New payment amount received when recording a partial or full payment
         * together with invoice generation. Required when {@code paymentId} is null.
         */
        @DecimalMin(value = "0.01", message = "Amount paid must be greater than zero.")
        @Digits(integer = 10, fraction = 2, message = "Amount paid must have at most 10 digits and 2 decimal places.")
        BigDecimal amountPaid,

        @NotBlank(message = "Email ID is required.")
        @Email(message = "Please enter a valid email address.")
        @Size(max = 255, message = "Email ID must not exceed 255 characters.")
        String emailId
) {
    public CreateInvoiceRequest {
        emailId = emailId == null ? null : emailId.trim();
    }
}
