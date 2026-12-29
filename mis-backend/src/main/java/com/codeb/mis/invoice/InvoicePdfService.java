package com.codeb.mis.invoice;

import java.awt.Color;
import java.io.ByteArrayOutputStream;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.format.DateTimeFormatter;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.lowagie.text.Document;
import com.lowagie.text.DocumentException;
import com.lowagie.text.Element;
import com.lowagie.text.Font;
import com.lowagie.text.FontFactory;
import com.lowagie.text.PageSize;
import com.lowagie.text.Paragraph;
import com.lowagie.text.Phrase;
import com.lowagie.text.Rectangle;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;

@Service
public class InvoicePdfService {

    private static final Color PRIMARY = new Color(23, 63, 109);
    private static final Color LIGHT_BG = new Color(241, 245, 250);
    private static final Color BORDER = new Color(210, 220, 232);
    private static final Color TEXT_MUTED = new Color(95, 112, 132);

    private static final DateTimeFormatter DATE_FMT = DateTimeFormatter.ofPattern("dd MMM yyyy");
    private static final DateTimeFormatter DATE_TIME_FMT = DateTimeFormatter.ofPattern("dd MMM yyyy, hh:mm a");

    public byte[] generateInvoicePdf(Invoice invoice, List<InvoicePayment> paymentHistoryUpToInvoice) {
        try (ByteArrayOutputStream outputStream = new ByteArrayOutputStream()) {
            Document document = new Document(PageSize.A4, 40, 40, 42, 42);
            PdfWriter.getInstance(document, outputStream);
            document.open();

            Font titleFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 20, PRIMARY);
            Font subtitleFont = FontFactory.getFont(FontFactory.HELVETICA, 9, TEXT_MUTED);
            Font sectionFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 11, PRIMARY);
            Font labelFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 9, TEXT_MUTED);
            Font valueFont = FontFactory.getFont(FontFactory.HELVETICA, 10, Color.DARK_GRAY);
            Font tableHeaderFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 9, Color.WHITE);
            Font totalLabelFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 10, PRIMARY);
            Font totalValueFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 10, Color.BLACK);

            // Header bar
            PdfPTable headerTable = new PdfPTable(2);
            headerTable.setWidthPercentage(100);
            headerTable.setWidths(new float[] { 60f, 40f });

            PdfPCell brandCell = new PdfPCell();
            brandCell.setBorder(Rectangle.BOTTOM);
            brandCell.setBorderColor(PRIMARY);
            brandCell.setBorderWidthBottom(2f);
            brandCell.setPaddingBottom(10f);
            brandCell.addElement(new Paragraph("MIS and Invoicing System", titleFont));
            brandCell.addElement(new Paragraph("Official Invoice Document", subtitleFont));
            headerTable.addCell(brandCell);

            PdfPCell invoiceMetaCell = new PdfPCell();
            invoiceMetaCell.setBorder(Rectangle.BOTTOM);
            invoiceMetaCell.setBorderColor(PRIMARY);
            invoiceMetaCell.setBorderWidthBottom(2f);
            invoiceMetaCell.setPaddingBottom(10f);

            Paragraph invHeading = new Paragraph("INVOICE #" + invoice.getInvoiceNo(), sectionFont);
            invHeading.setAlignment(Element.ALIGN_RIGHT);
            invoiceMetaCell.addElement(invHeading);

            Paragraph invDate = new Paragraph(
                    "Invoice Date: " + invoice.getDateOfPayment().toLocalDate().format(DATE_FMT), subtitleFont);
            invDate.setAlignment(Element.ALIGN_RIGHT);
            invoiceMetaCell.addElement(invDate);

            Paragraph estMeta = new Paragraph("Estimate ID: #" + invoice.getEstimate().getEstimatedId(), subtitleFont);
            estMeta.setAlignment(Element.ALIGN_RIGHT);
            invoiceMetaCell.addElement(estMeta);

            Paragraph payDateMeta = new Paragraph(
                    "Payment Date: " + invoice.getDateOfPayment().format(DATE_TIME_FMT), subtitleFont);
            payDateMeta.setAlignment(Element.ALIGN_RIGHT);
            invoiceMetaCell.addElement(payDateMeta);

            headerTable.addCell(invoiceMetaCell);
            document.add(headerTable);

            document.add(spacer(16));

            // Bill To & Service / Delivery details
            PdfPTable infoTable = new PdfPTable(2);
            infoTable.setWidthPercentage(100);
            infoTable.setWidths(new float[] { 55f, 45f });

            PdfPCell billToCell = boxCell();
            billToCell.addElement(new Paragraph("BILL TO (CHAIN / COMPANY)", labelFont));
            billToCell.addElement(new Paragraph(invoice.getChain().getCompanyName(), sectionFont));
            billToCell.addElement(new Paragraph("Group: " + invoice.getChain().getGroup().getGroupName(), valueFont));
            billToCell.addElement(new Paragraph("Chain ID: #" + invoice.getChain().getChainId(), valueFont));
            billToCell.addElement(new Paragraph("GSTIN: " + invoice.getChain().getGstnNo(), valueFont));
            billToCell.addElement(new Paragraph("Recipient Email: " + invoice.getEmailId(), valueFont));
            infoTable.addCell(billToCell);

            PdfPCell serviceCell = boxCell();
            serviceCell.addElement(new Paragraph("SERVICE & DELIVERY DETAILS", labelFont));
            serviceCell.addElement(new Paragraph("Brand: " + invoice.getEstimate().getBrandName(), valueFont));
            serviceCell.addElement(new Paragraph("Zone: " + invoice.getEstimate().getZoneName(), valueFont));
            serviceCell.addElement(new Paragraph(
                    "Delivery Date: " + invoice.getDateOfService().format(DATE_FMT), valueFont));
            String deliveryText = invoice.getDeliveryDetails() == null
                    ? "Not specified"
                    : invoice.getDeliveryDetails();
            serviceCell.addElement(new Paragraph("Delivery Details: " + deliveryText, valueFont));
            infoTable.addCell(serviceCell);

            document.add(infoTable);
            document.add(spacer(18));

            // Line items table
            PdfPTable itemTable = new PdfPTable(4);
            itemTable.setWidthPercentage(100);
            itemTable.setWidths(new float[] { 46f, 14f, 20f, 20f });

            itemTable.addCell(headerCell("Service Details", tableHeaderFont, Element.ALIGN_LEFT));
            itemTable.addCell(headerCell("Quantity", tableHeaderFont, Element.ALIGN_RIGHT));
            itemTable.addCell(headerCell("Cost per Quantity", tableHeaderFont, Element.ALIGN_RIGHT));
            itemTable.addCell(headerCell("Amount Payable", tableHeaderFont, Element.ALIGN_RIGHT));

            itemTable.addCell(dataCell(invoice.getServiceDetails(), valueFont, Element.ALIGN_LEFT));
            itemTable.addCell(dataCell(String.valueOf(invoice.getQty()), valueFont, Element.ALIGN_RIGHT));
            itemTable.addCell(dataCell(formatMoney(invoice.getCostPerQty()), valueFont, Element.ALIGN_RIGHT));
            itemTable.addCell(dataCell(formatMoney(invoice.getAmountPayable()), valueFont, Element.ALIGN_RIGHT));
            document.add(itemTable);

            document.add(spacer(14));

            // Totals summary
            PdfPTable summaryTable = new PdfPTable(2);
            summaryTable.setWidthPercentage(52);
            summaryTable.setHorizontalAlignment(Element.ALIGN_RIGHT);
            summaryTable.setWidths(new float[] { 58f, 42f });

            BigDecimal amountPaid = invoice.calculateAmountPaid();
            addSummaryRow(summaryTable, "Amount Payable", formatMoney(invoice.getAmountPayable()), totalLabelFont, totalValueFont, false);
            addSummaryRow(summaryTable, "Amount Paid (Cumulative)", formatMoney(amountPaid), labelFont, valueFont, false);
            addSummaryRow(summaryTable, "Outstanding Balance", formatMoney(invoice.getBalance()), totalLabelFont, totalValueFont, true);
            document.add(summaryTable);

            // Payment history up to this invoice's payment
            if (paymentHistoryUpToInvoice != null && !paymentHistoryUpToInvoice.isEmpty()) {
                document.add(spacer(18));
                Paragraph historyHeading = new Paragraph("Payment History (Up to This Payment)", sectionFont);
                historyHeading.setSpacingAfter(6f);
                document.add(historyHeading);

                PdfPTable historyTable = new PdfPTable(3);
                historyTable.setWidthPercentage(100);
                historyTable.setWidths(new float[] { 40f, 30f, 30f });
                historyTable.addCell(headerCell("Payment Date", tableHeaderFont, Element.ALIGN_LEFT));
                historyTable.addCell(headerCell("Amount Paid", tableHeaderFont, Element.ALIGN_RIGHT));
                historyTable.addCell(headerCell("Balance After Payment", tableHeaderFont, Element.ALIGN_RIGHT));

                for (InvoicePayment payment : paymentHistoryUpToInvoice) {
                    historyTable.addCell(dataCell(
                            payment.getPaymentDate().format(DATE_TIME_FMT), valueFont, Element.ALIGN_LEFT));
                    historyTable.addCell(dataCell(
                            formatMoney(payment.getAmountPaid()), valueFont, Element.ALIGN_RIGHT));
                    historyTable.addCell(dataCell(
                            formatMoney(payment.getBalanceAfter()), valueFont, Element.ALIGN_RIGHT));
                }
                document.add(historyTable);
            }

            document.add(spacer(24));
            Paragraph note = new Paragraph(
                    "Note: GSTIN is retrieved dynamically from the associated Chain record. "
                            + "No separate tax rate has been added beyond the estimate amount.",
                    subtitleFont);
            document.add(note);

            Paragraph footer = new Paragraph(
                    "Generated by MIS and Invoicing System | Invoice #" + invoice.getInvoiceNo(),
                    subtitleFont);
            footer.setAlignment(Element.ALIGN_CENTER);
            footer.setSpacingBefore(18f);
            document.add(footer);

            document.close();
            return outputStream.toByteArray();
        } catch (DocumentException | java.io.IOException exception) {
            throw new ResponseStatusException(
                    HttpStatus.INTERNAL_SERVER_ERROR, "Could not generate invoice PDF.");
        }
    }

    public static String formatMoney(BigDecimal amount) {
        BigDecimal normalized = (amount == null ? BigDecimal.ZERO : amount).setScale(2, RoundingMode.HALF_UP);
        return "Rs. " + normalized.toPlainString();
    }

    private Paragraph spacer(float height) {
        Paragraph p = new Paragraph(" ");
        p.setSpacingAfter(height);
        return p;
    }

    private PdfPCell boxCell() {
        PdfPCell cell = new PdfPCell();
        cell.setBackgroundColor(LIGHT_BG);
        cell.setBorderColor(BORDER);
        cell.setBorderWidth(0.8f);
        cell.setPadding(10f);
        return cell;
    }

    private PdfPCell headerCell(String text, Font font, int alignment) {
        PdfPCell cell = new PdfPCell(new Phrase(text, font));
        cell.setBackgroundColor(PRIMARY);
        cell.setBorderColor(PRIMARY);
        cell.setPadding(7f);
        cell.setHorizontalAlignment(alignment);
        return cell;
    }

    private PdfPCell dataCell(String text, Font font, int alignment) {
        PdfPCell cell = new PdfPCell(new Phrase(text, font));
        cell.setBorderColor(BORDER);
        cell.setPadding(7f);
        cell.setHorizontalAlignment(alignment);
        return cell;
    }

    private void addSummaryRow(
            PdfPTable table,
            String label,
            String value,
            Font labelFont,
            Font valueFont,
            boolean highlight) {
        PdfPCell labelCell = new PdfPCell(new Phrase(label, labelFont));
        labelCell.setPadding(6f);
        labelCell.setBorderColor(BORDER);
        if (highlight) {
            labelCell.setBackgroundColor(LIGHT_BG);
        }
        table.addCell(labelCell);

        PdfPCell valueCell = new PdfPCell(new Phrase(value, valueFont));
        valueCell.setPadding(6f);
        valueCell.setBorderColor(BORDER);
        valueCell.setHorizontalAlignment(Element.ALIGN_RIGHT);
        if (highlight) {
            valueCell.setBackgroundColor(LIGHT_BG);
        }
        table.addCell(valueCell);
    }
}
