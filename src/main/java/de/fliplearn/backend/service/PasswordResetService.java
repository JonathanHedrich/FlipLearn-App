package de.fliplearn.backend.service;

import de.fliplearn.backend.entity.AppUser;
import de.fliplearn.backend.entity.PasswordResetToken;
import de.fliplearn.backend.exception.InvalidPasswordResetTokenException;
import de.fliplearn.backend.repository.AppUserRepository;
import de.fliplearn.backend.repository.PasswordResetTokenRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.OffsetDateTime;
import java.util.Base64;
import java.util.HexFormat;
import java.util.Locale;

@Service
public class PasswordResetService {

    private static final int TOKEN_BYTE_LENGTH = 32;
    private static final long TOKEN_VALIDITY_MINUTES = 30;

    private final AppUserRepository appUserRepository;
    private final PasswordResetTokenRepository tokenRepository;
    private final PasswordEncoder passwordEncoder;
    private final PasswordResetMailService mailService;
    private final SecureRandom secureRandom;

    public PasswordResetService(
            AppUserRepository appUserRepository,
            PasswordResetTokenRepository tokenRepository,
            PasswordEncoder passwordEncoder,
            PasswordResetMailService mailService
    ) {
        this.appUserRepository = appUserRepository;
        this.tokenRepository = tokenRepository;
        this.passwordEncoder = passwordEncoder;
        this.mailService = mailService;
        this.secureRandom = new SecureRandom();
    }

    /**
     * Absichtlich keine Information darüber zurückgeben, ob die angegebene
     * E-Mail-Adresse tatsächlich registriert ist. Dadurch kann ein Angreifer
     * keine bestehenden Konten über diesen Endpunkt ermitteln.
     */
    @Transactional
    public void requestPasswordReset(String email) {
        String normalizedEmail = normalizeEmail(email);

        AppUser user = appUserRepository
                .findByEmailIgnoreCase(normalizedEmail)
                .orElse(null);

        if (
                user == null
                        || !user.isEnabled()
                        || !user.isLocalAccount()
                        || !user.hasLocalPassword()
        ) {
            return;
        }

        OffsetDateTime now = OffsetDateTime.now();

        tokenRepository.deleteAllByExpiresAtBefore(now);
        tokenRepository.deleteAllByUser(user);

        String rawToken = generateRawToken();
        String tokenHash = hashToken(rawToken);

        PasswordResetToken resetToken = new PasswordResetToken(
                user,
                tokenHash,
                now.plusMinutes(TOKEN_VALIDITY_MINUTES)
        );

        tokenRepository.save(resetToken);

        mailService.sendPasswordResetMail(
                user.getEmail(),
                user.getDisplayName(),
                rawToken,
                TOKEN_VALIDITY_MINUTES
        );
    }

    @Transactional
    public void resetPassword(
            String rawToken,
            String newPassword
    ) {
        String normalizedToken = normalizeToken(rawToken);
        String tokenHash = hashToken(normalizedToken);

        PasswordResetToken resetToken = tokenRepository
                .findByTokenHash(tokenHash)
                .orElseThrow(InvalidPasswordResetTokenException::new);

        OffsetDateTime now = OffsetDateTime.now();

        if (!resetToken.isUsable(now)) {
            throw new InvalidPasswordResetTokenException();
        }

        AppUser user = resetToken.getUser();

        if (
                !user.isEnabled()
                        || !user.isLocalAccount()
                        || !user.hasLocalPassword()
        ) {
            throw new InvalidPasswordResetTokenException();
        }

        user.setPasswordHash(
                passwordEncoder.encode(newPassword)
        );

        resetToken.markAsUsed();

        appUserRepository.save(user);
        tokenRepository.save(resetToken);

        // Sämtliche Reset-Links dieses Benutzers nach erfolgreicher
        // Passwortänderung ungültig machen.
        tokenRepository.deleteAllByUser(user);
    }

    private String generateRawToken() {
        byte[] tokenBytes = new byte[TOKEN_BYTE_LENGTH];

        secureRandom.nextBytes(tokenBytes);

        return Base64.getUrlEncoder()
                .withoutPadding()
                .encodeToString(tokenBytes);
    }

    private String hashToken(String rawToken) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");

            byte[] hash = digest.digest(
                    rawToken.getBytes(StandardCharsets.UTF_8)
            );

            return HexFormat.of().formatHex(hash);

        } catch (NoSuchAlgorithmException exception) {
            throw new IllegalStateException(
                    "SHA-256 wird von dieser Java-Laufzeit nicht unterstützt.",
                    exception
            );
        }
    }

    private String normalizeEmail(String email) {
        if (email == null) {
            return "";
        }

        return email
                .trim()
                .toLowerCase(Locale.ROOT);
    }

    private String normalizeToken(String rawToken) {
        if (rawToken == null || rawToken.isBlank()) {
            throw new InvalidPasswordResetTokenException();
        }

        return rawToken.trim();
    }
}