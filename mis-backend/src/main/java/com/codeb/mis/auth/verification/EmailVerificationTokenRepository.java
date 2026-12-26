package com.codeb.mis.auth.verification;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.codeb.mis.user.User;

public interface EmailVerificationTokenRepository extends JpaRepository<EmailVerificationToken, Integer> {

    Optional<EmailVerificationToken> findByTokenHashAndUsedAtIsNull(String tokenHash);

    void deleteAllByUser(User user);
}
