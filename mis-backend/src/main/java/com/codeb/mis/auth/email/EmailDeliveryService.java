package com.codeb.mis.auth.email;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.mail.MailException;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class EmailDeliveryService {

    private static final Logger logger = LoggerFactory.getLogger(EmailDeliveryService.class);

    private final JavaMailSender mailSender;
    private final String smtpHost;
    private final String fromAddress;

    public EmailDeliveryService(
            JavaMailSender mailSender,
            @Value("${spring.mail.host:}") String smtpHost,
            @Value("${app.mail.from:}") String fromAddress) {
        this.mailSender = mailSender;
        this.smtpHost = smtpHost;
        this.fromAddress = fromAddress;
    }

    public void sendPasswordResetLink(
            String recipient,
            String recipientName,
            String resetLink,
            boolean developmentFallbackAllowed) {
        send(
                recipient,
                "Reset your MIS and Invoicing System password",
                """
                Hello %s,

                Use this secure link to reset your MIS and Invoicing System password:
                %s

                This link expires soon and can be used once.
                If you did not request this change, ignore this email.
                """.formatted(recipientName, resetLink),
                developmentFallbackAllowed);
    }

    public void sendEmailVerificationLink(
            String recipient,
            String recipientName,
            String verificationLink,
            boolean developmentFallbackAllowed) {
        send(
                recipient,
                "Verify your MIS and Invoicing System email address",
                """
                Hello %s,

                Verify your MIS and Invoicing System email address using this link:
                %s

                This link expires soon and can be used once.
                """.formatted(recipientName, verificationLink),
                developmentFallbackAllowed);
    }

    private void send(
            String recipient,
            String subject,
            String text,
            boolean developmentFallbackAllowed) {
        if (smtpHost.isBlank() || fromAddress.isBlank()) {
            if (developmentFallbackAllowed) {
                logger.warn(
                        "[DEVELOPMENT ONLY] SMTP is not configured; email to {} was not sent.",
                        recipient);
                return;
            }
            throw new ResponseStatusException(
                    HttpStatus.SERVICE_UNAVAILABLE,
                    "Email delivery is not configured.");
        }

        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom(fromAddress);
        message.setTo(recipient);
        message.setSubject(subject);
        message.setText(text);
        try {
            mailSender.send(message);
        } catch (MailException exception) {
            logger.error("Failed to send account email to user", exception);
            throw new ResponseStatusException(
                    HttpStatus.SERVICE_UNAVAILABLE,
                    "Email delivery could not be completed.",
                    exception);
        }
    }
}
