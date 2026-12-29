package com.codeb.mis.invoice;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record InvoicePaymentResponse(
        Integer paymentId,
        Integer estimatedId,
        BigDecimal amountPaid,
        BigDecimal balanceAfter,
        LocalDateTime paymentDate,
        boolean invoiced
) {
    public static InvoicePaymentResponse from(InvoicePayment payment, boolean invoiced) {
        return new InvoicePaymentResponse(
                payment.getPaymentId(),
                payment.getEstimate().getEstimatedId(),
                payment.getAmountPaid(),
                payment.getBalanceAfter(),
                payment.getPaymentDate(),
                invoiced);
    }
}
