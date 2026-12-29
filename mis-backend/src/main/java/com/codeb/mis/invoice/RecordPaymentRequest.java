package com.codeb.mis.invoice;

import java.math.BigDecimal;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;

public record RecordPaymentRequest(
        @NotNull(message = "Payment amount is required.")
        @DecimalMin(value = "0.01", message = "Payment amount must be greater than zero.")
        @Digits(integer = 10, fraction = 2, message = "Payment amount must have at most 10 digits and 2 decimal places.")
        BigDecimal amountPaid
) {
}
