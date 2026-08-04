package de.fliplearn.backend.repository;

import de.fliplearn.backend.entity.AppUser;
import de.fliplearn.backend.entity.PasswordResetToken;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.OffsetDateTime;
import java.util.Optional;

public interface PasswordResetTokenRepository
        extends JpaRepository<PasswordResetToken, Long> {

    Optional<PasswordResetToken> findByTokenHash(String tokenHash);

    void deleteAllByUser(AppUser user);

    void deleteAllByExpiresAtBefore(OffsetDateTime timestamp);
}