package com.codeb.mis.invoice;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record InvoicePaymentResponse(
        Integer paymentId,
        Integer estimatedId,
        Integer invoiceId,
        Long invoiceNo,
        BigDecimal amountPaid,
        BigDecimal balanceAfter,
        LocalDateTime paymentDate,
        boolean invoiced
) {
    public static InvoicePaymentResponse from(InvoicePayment payment) {
        Invoice linkedInvoice = payment.getInvoice();
        return new InvoicePaymentResponse(
                payment.getPaymentId(),
                payment.getEstimate().getEstimatedId(),
                linkedInvoice == null ? null : linkedInvoice.getId(),
                linkedInvoice == null ? null : linkedInvoice.getInvoiceNo(),
                payment.getAmountPaid(),
                payment.getBalanceAfter(),
                payment.getPaymentDate(),
                linkedInvoice != null);
    }
}
