package com.codeb.mis.invoice;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public record InvoiceEstimateDetailsResponse(
        Integer nextInvoiceNo,
        Integer estimatedId,
        boolean estimateActive,
        Integer chainId,
        String companyName,
        String groupName,
        String brandName,
        String zoneName,
        String gstnNo,
        String serviceDetails,
        Integer qty,
        BigDecimal costPerQty,
        BigDecimal amountPayable,
        BigDecimal totalAmountPaid,
        BigDecimal currentBalance,
        LocalDate deliveryDate,
        String deliveryDetails,
        List<InvoicePaymentResponse> payments,
        List<InvoiceResponse> invoices
) {
}
