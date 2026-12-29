package com.codeb.mis.auth.email;

import java.util.Base64;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonInclude;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestClientResponseException;
import org.springframework.web.server.ResponseStatusException;

@Service
public class EmailDeliveryService {

    private static final Logger logger = LoggerFactory.getLogger(EmailDeliveryService.class);
    private static final String BREVO_EMAIL_ENDPOINT = "https://api.brevo.com/v3/smtp/email";

    private final RestClient restClient;
    private final String apiKey;
    private final String fromEmail;
    private final String fromName;

    public EmailDeliveryService(
            RestClient brevoRestClient,
            @Value("${app.brevo.api-key:}") String apiKey,
            @Value("${app.brevo.from-email:}") String fromEmail,
            @Value("${app.brevo.from-name:MIS and Invoicing System}") String fromName) {
        this.restClient = brevoRestClient;
        this.apiKey = apiKey;
        this.fromEmail = fromEmail;
        this.fromName = fromName;
    }

    public void sendPasswordResetLink(
            String recipient,
            String recipientName,
            String resetLink) {
        send(
                recipient,
                recipientName,
                "Reset your MIS and Invoicing System password",
                """
                <html><body>
                <p>Hello %s,</p>
                <p>Use this secure link to reset your MIS and Invoicing System password:
                <a href="%s">Reset your password</a></p>
                <p>This link expires soon and can be used once.</p>
                <p>If you did not request this change, ignore this email.</p>
                </body></html>
                """.formatted(escapeHtml(recipientName), escapeHtml(resetLink)),
                null);
    }

    public void sendEmailVerificationLink(
            String recipient,
            String recipientName,
            String verificationLink) {
        send(
                recipient,
                recipientName,
                "Verify your MIS and Invoicing System email address",
                """
                <html><body>
                <p>Hello %s,</p>
                <p>Verify your MIS and Invoicing System email address using this link:
                <a href="%s">Verify email address</a></p>
                <p>This link expires soon and can be used once.</p>
                </body></html>
                """.formatted(escapeHtml(recipientName), escapeHtml(verificationLink)),
                null);
    }

    public void sendInvoiceEmail(
            String recipient,
            String recipientName,
            long invoiceNo,
            String companyName,
            String serviceDetails,
            String amountPayableFormatted,
            String amountPaidFormatted,
            String balanceFormatted,
            byte[] pdfBytes,
            String filename) {
        String safeCompany = escapeHtml(companyName == null ? "Customer" : companyName);
        String safeService = escapeHtml(serviceDetails == null ? "" : serviceDetails);
        String safeName = escapeHtml(recipientName == null || recipientName.isBlank() ? safeCompany : recipientName);
        String subject = "Invoice #" + invoiceNo + " – MIS and Invoicing System";
        String htmlContent = """
                <html><body>
                <p>Hello %s,</p>
                <p>Please find attached Invoice <strong>#%d</strong> for <strong>%s</strong>.</p>
                <table style="border-collapse:collapse;margin:12px 0;">
                  <tr><td style="padding:4px 12px 4px 0;"><strong>Service:</strong></td><td style="padding:4px 0;">%s</td></tr>
                  <tr><td style="padding:4px 12px 4px 0;"><strong>Amount Payable:</strong></td><td style="padding:4px 0;">%s</td></tr>
                  <tr><td style="padding:4px 12px 4px 0;"><strong>Amount Paid:</strong></td><td style="padding:4px 0;">%s</td></tr>
                  <tr><td style="padding:4px 12px 4px 0;"><strong>Balance:</strong></td><td style="padding:4px 0;">%s</td></tr>
                </table>
                <p>The detailed invoice PDF is attached to this email.</p>
                <p>Regards,<br/>MIS and Invoicing System</p>
                </body></html>
                """.formatted(
                safeName,
                invoiceNo,
                safeCompany,
                safeService,
                escapeHtml(amountPayableFormatted),
                escapeHtml(amountPaidFormatted),
                escapeHtml(balanceFormatted));
        List<Attachment> attachments = List.of(new Attachment(
                Base64.getEncoder().encodeToString(pdfBytes),
                filename));
        send(recipient, recipientName == null || recipientName.isBlank() ? companyName : recipientName,
                subject, htmlContent, attachments);
    }

    private void send(
            String recipient,
            String recipientName,
            String subject,
            String htmlContent,
            List<Attachment> attachments) {
        if (apiKey.isBlank() || fromEmail.isBlank() || fromName.isBlank()) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "Email delivery is not configured.");
        }

        BrevoEmailRequest request = new BrevoEmailRequest(
                new Sender(fromName, fromEmail),
                List.of(new Recipient(recipient, recipientName)),
                subject,
                htmlContent,
                attachments);
        try {
            restClient.post()
                    .uri(BREVO_EMAIL_ENDPOINT)
                    .header("api-key", apiKey)
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(request)
                    .retrieve()
                    .toBodilessEntity();
        } catch (RestClientResponseException exception) {
            logger.error("Brevo email API returned HTTP status {}", exception.getStatusCode().value());
            throw new ResponseStatusException(
                    HttpStatus.SERVICE_UNAVAILABLE, "Email delivery could not be completed.");
        } catch (RestClientException exception) {
            logger.error(
                    "Brevo email API request failed ({})",
                    exception.getMostSpecificCause().getClass().getSimpleName());
            throw new ResponseStatusException(
                    HttpStatus.SERVICE_UNAVAILABLE, "Email delivery could not be completed.");
        }
    }

    private String escapeHtml(String value) {
        return value.replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;")
                .replace("'", "&#39;");
    }

    private record Sender(String name, String email) {
    }

    private record Recipient(String email, String name) {
    }

    private record Attachment(String content, String name) {
    }

    @JsonInclude(JsonInclude.Include.NON_NULL)
    private record BrevoEmailRequest(
            Sender sender,
            List<Recipient> to,
            String subject,
            String htmlContent,
            List<Attachment> attachment) {
    }
}
