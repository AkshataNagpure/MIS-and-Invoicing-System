package com.codeb.mis.auth;

import java.time.Instant;
import java.util.Base64;
import java.util.Date;

import javax.crypto.SecretKey;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.codeb.mis.user.User;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;

@Service
public class JwtService {

    private final String base64Secret;
    private final long expirationSeconds;

    public JwtService(
            @Value("${app.jwt.secret:}") String base64Secret,
            @Value("${app.jwt.expiration-seconds:3600}") long expirationSeconds) {
        this.base64Secret = base64Secret;
        this.expirationSeconds = expirationSeconds;
    }

    public String generateToken(User user) {
        SecretKey signingKey = getSigningKey();
        if (expirationSeconds <= 0) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "JWT expiration is misconfigured.");
        }

        Instant issuedAt = Instant.now();
        return Jwts.builder()
                .subject(user.getEmail())
                .claim("userId", user.getUserId())
                .claim("role", user.getRole().name())
                .issuedAt(Date.from(issuedAt))
                .expiration(Date.from(issuedAt.plusSeconds(expirationSeconds)))
                .signWith(signingKey, Jwts.SIG.HS256)
                .compact();
    }

    public long getExpirationSeconds() {
        return expirationSeconds;
    }

    public Claims parseToken(String token) {
        return Jwts.parser()
                .verifyWith(getSigningKey())
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    private SecretKey getSigningKey() {
        if (base64Secret == null || base64Secret.isBlank()) {
            throw new ResponseStatusException(
                    HttpStatus.SERVICE_UNAVAILABLE,
                    "JWT signing is not configured. Set the JWT_SECRET environment variable.");
        }

        try {
            byte[] decodedSecret = Base64.getDecoder().decode(base64Secret);
            if (decodedSecret.length < 32) {
                throw new IllegalArgumentException("JWT key is too short.");
            }
            return Keys.hmacShaKeyFor(decodedSecret);
        } catch (IllegalArgumentException exception) {
            throw new ResponseStatusException(
                    HttpStatus.SERVICE_UNAVAILABLE,
                    "JWT signing is misconfigured. JWT_SECRET must be a Base64 key with at least 32 bytes.");
        }
    }
}
