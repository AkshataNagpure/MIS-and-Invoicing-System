package com.codeb.mis.auth.passwordreset;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.codeb.mis.user.User;

public interface PasswordResetTokenRepository extends JpaRepository<PasswordResetToken, Integer> {

    Optional<PasswordResetToken> findByTokenHashAndUsedAtIsNull(String tokenHash);

    void deleteAllByUser(User user);

    void deleteAllByUserAndTokenIdNot(User user, Integer tokenId);
}
