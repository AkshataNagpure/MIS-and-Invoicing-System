package com.codeb.mis.auth.verification;

import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;

@Validated
@RestController
@RequestMapping("/api/auth")
public class EmailVerificationController {

    private final EmailVerificationService emailVerificationService;

    public EmailVerificationController(EmailVerificationService emailVerificationService) {
        this.emailVerificationService = emailVerificationService;
    }

    @PostMapping("/verify-email")
    public ResponseEntity<EmailVerificationResponse> verify(
            @Valid @RequestBody EmailVerificationRequest request) {
        return ResponseEntity.ok(emailVerificationService.verify(request));
    }

    @PostMapping("/resend-verification")
    public ResponseEntity<EmailVerificationResponse> resend(
            @Valid @RequestBody ResendVerificationRequest request) {
        return ResponseEntity.accepted().body(emailVerificationService.resend(request));
    }
}
