package com.codeb.mis.invoice;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

public record InvoiceResponse(
        Integer id,
        Long invoiceNo,
        Integer estimatedId,
        Integer chainId,
        String companyName,
        String groupName,
        String brandName,
        String zoneName,
        String gstin,
        String serviceDetails,
        Integer qty,
        BigDecimal costPerQty,
        BigDecimal amountPayable,
        BigDecimal amountPaid,
        BigDecimal balance,
        LocalDateTime dateOfPayment,
        LocalDate dateOfService,
        String deliveryDetails,
        String emailId,
        Boolean emailSent,
        String emailMessage
) {
    public static InvoiceResponse from(Invoice invoice) {
        return from(invoice, null, null);
    }

    public static InvoiceResponse from(Invoice invoice, Boolean emailSent, String emailMessage) {
        return new InvoiceResponse(
                invoice.getId(),
                invoice.getInvoiceNo(),
                invoice.getEstimate().getEstimatedId(),
                invoice.getChain().getChainId(),
                invoice.getChain().getCompanyName(),
                invoice.getChain().getGroup().getGroupName(),
                invoice.getEstimate().getBrandName(),
                invoice.getEstimate().getZoneName(),
                invoice.getChain().getGstnNo(),
                invoice.getServiceDetails(),
                invoice.getQty(),
                invoice.getCostPerQty(),
                invoice.getAmountPayable(),
                invoice.calculateAmountPaid(),
                invoice.getBalance(),
                invoice.getDateOfPayment(),
                invoice.getDateOfService(),
                invoice.getDeliveryDetails(),
                invoice.getEmailId(),
                emailSent,
                emailMessage);
    }
}
