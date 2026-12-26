package com.codeb.mis.auth.passwordreset;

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
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.codeb.mis.user.User;
import com.codeb.mis.user.UserRepository;
import com.codeb.mis.auth.email.EmailDeliveryService;

@Service
public class PasswordResetService {

    private static final Logger logger = LoggerFactory.getLogger(PasswordResetService.class);
    private static final SecureRandom SECURE_RANDOM = new SecureRandom();
    private static final int BCRYPT_MAX_PASSWORD_BYTES = 72;

    private final UserRepository userRepository;
    private final PasswordResetTokenRepository tokenRepository;
    private final PasswordEncoder passwordEncoder;
    private final long expirationMinutes;
    private final boolean developmentMode;
    private final String frontendUrl;
    private final EmailDeliveryService emailDeliveryService;

    public PasswordResetService(
            UserRepository userRepository,
            PasswordResetTokenRepository tokenRepository,
            PasswordEncoder passwordEncoder,
            @Value("${app.password-reset.expiration-minutes:15}") long expirationMinutes,
            @Value("${app.password-reset.development-mode:false}") boolean developmentMode,
            @Value("${app.frontend-url:http://localhost:5173}") String frontendUrl,
            EmailDeliveryService emailDeliveryService) {
        this.userRepository = userRepository;
        this.tokenRepository = tokenRepository;
        this.passwordEncoder = passwordEncoder;
        this.expirationMinutes = expirationMinutes;
        this.developmentMode = developmentMode;
        this.frontendUrl = frontendUrl;
        this.emailDeliveryService = emailDeliveryService;
    }

    @Transactional
    public PasswordResetResponse requestReset(ForgotPasswordRequest request) {
        String email = request.email().trim().toLowerCase(Locale.ROOT);
        userRepository.findByEmailIgnoreCase(email).ifPresent(user -> {
            if (expirationMinutes <= 0) {
                throw new ResponseStatusException(
                        HttpStatus.SERVICE_UNAVAILABLE, "Password reset token expiration is misconfigured.");
            }

            String rawToken = createRawToken();
            tokenRepository.deleteAllByUser(user);
            tokenRepository.saveAndFlush(new PasswordResetToken(
                    user,
                    hashToken(rawToken),
                    Instant.now().plus(expirationMinutes, ChronoUnit.MINUTES)));
            if (developmentMode) {
                String resetLink = frontendUrl.replaceAll("/+$", "")
                        + "/reset-password?token=" + rawToken;
                logger.warn(
                        "[DEVELOPMENT ONLY] Password reset link for {}: {}",
                        user.getEmail(),
                        resetLink);
            }
            String resetLink = frontendUrl.replaceAll("/+$", "")
                    + "/reset-password?token=" + rawToken;
            emailDeliveryService.sendPasswordResetLink(
                    user.getEmail(), user.getFullName(), resetLink, developmentMode);
        });

        return new PasswordResetResponse(
                "If an account exists for that email, password reset instructions will be sent.");
    }

    @Transactional
    public PasswordResetResponse resetPassword(ResetPasswordRequest request) {
        if (!request.password().equals(request.confirmPassword())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Passwords do not match.");
        }
        if (request.password().getBytes(StandardCharsets.UTF_8).length > BCRYPT_MAX_PASSWORD_BYTES) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Password exceeds the supported length.");
        }

        PasswordResetToken token = tokenRepository.findByTokenHashAndUsedAtIsNull(hashToken(request.token()))
                .filter(candidate -> candidate.isValidAt(Instant.now()))
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.BAD_REQUEST, "Reset token is invalid or expired."));

        User user = token.getUser();
        user.updatePasswordHash(passwordEncoder.encode(request.password()));
        token.markUsedAt(Instant.now());
        tokenRepository.saveAndFlush(token);
        tokenRepository.deleteAllByUserAndTokenIdNot(user, token.getTokenId());

        return new PasswordResetResponse("Password has been reset successfully.");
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
