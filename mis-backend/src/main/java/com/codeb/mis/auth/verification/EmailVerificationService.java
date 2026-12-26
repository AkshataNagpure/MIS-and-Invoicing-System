package com.codeb.mis.auth.verification;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Base64;
import java.util.Locale;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.codeb.mis.user.User;
import com.codeb.mis.user.UserRepository;
import com.codeb.mis.auth.email.EmailDeliveryService;

@Service
public class EmailVerificationService {

    private static final SecureRandom SECURE_RANDOM = new SecureRandom();

    private final UserRepository userRepository;
    private final EmailVerificationTokenRepository tokenRepository;
    private final long expirationMinutes;
    private final String frontendUrl;
    private final EmailDeliveryService emailDeliveryService;

    public EmailVerificationService(
            UserRepository userRepository,
            EmailVerificationTokenRepository tokenRepository,
            @Value("${app.email-verification.expiration-minutes:1440}") long expirationMinutes,
            @Value("${app.frontend-url:http://localhost:5173}") String frontendUrl,
            EmailDeliveryService emailDeliveryService) {
        this.userRepository = userRepository;
        this.tokenRepository = tokenRepository;
        this.expirationMinutes = expirationMinutes;
        this.frontendUrl = frontendUrl;
        this.emailDeliveryService = emailDeliveryService;
    }

    @Transactional
    public EmailVerificationResponse resend(ResendVerificationRequest request) {
        String email = request.email().trim().toLowerCase(Locale.ROOT);
        userRepository.findByEmailIgnoreCase(email).ifPresent(user -> {
            if (user.isEmailVerified()) {
                return;
            }
            if (expirationMinutes <= 0) {
                throw new ResponseStatusException(
                        HttpStatus.SERVICE_UNAVAILABLE,
                        "Email verification token expiration is misconfigured.");
            }
            issueToken(user);
        });
        return new EmailVerificationResponse(
                "If an unverified account exists for that email, verification instructions will be sent.");
    }

    @Transactional
    public EmailVerificationResponse verify(EmailVerificationRequest request) {
        EmailVerificationToken token = tokenRepository
                .findByTokenHashAndUsedAtIsNull(hashToken(request.token()))
                .filter(candidate -> candidate.isValidAt(Instant.now()))
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.BAD_REQUEST, "Verification token is invalid or expired."));

        User user = token.getUser();
        user.markEmailVerified();
        token.markUsedAt(Instant.now());
        tokenRepository.saveAndFlush(token);
        tokenRepository.deleteAllByUser(user);

        return new EmailVerificationResponse("Email address verified successfully.");
    }

    @Transactional
    public void issueToken(User user) {
        if (expirationMinutes <= 0) {
            throw new ResponseStatusException(
                    HttpStatus.SERVICE_UNAVAILABLE,
                    "Email verification token expiration is misconfigured.");
        }
        String rawToken = createRawToken();
        tokenRepository.deleteAllByUser(user);
        tokenRepository.saveAndFlush(new EmailVerificationToken(
                user,
                hashToken(rawToken),
                Instant.now().plus(expirationMinutes, ChronoUnit.MINUTES)));

        String verificationLink = frontendUrl.replaceAll("/+$", "")
                + "/verify-email?token=" + rawToken;
        emailDeliveryService.sendEmailVerificationLink(
                user.getEmail(), user.getFullName(), verificationLink);
    }

    private String createRawToken() {
        byte[] tokenBytes = new byte[32];
        SECURE_RANDOM.nextBytes(tokenBytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(tokenBytes);
    }

    private String hashToken(String rawToken) {
        try {
            byte[] digest = MessageDigest.getInstance("SHA-256")
                    .digest(rawToken.getBytes(StandardCharsets.UTF_8));
            return java.util.HexFormat.of().formatHex(digest);
        } catch (NoSuchAlgorithmException exception) {
            throw new IllegalStateException("SHA-256 is unavailable.", exception);
        }
    }
}
