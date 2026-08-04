package de.fliplearn.backend.service;

import de.fliplearn.backend.dto.ForgotPasswordRequest;
import de.fliplearn.backend.dto.ResetPasswordRequest;
import de.fliplearn.backend.entity.PasswordResetToken;
import de.fliplearn.backend.entity.AppUser;
import de.fliplearn.backend.repository.PasswordResetTokenRepository;
import de.fliplearn.backend.repository.AppUserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.Duration;
import java.time.Instant;
import java.util.Base64;
import java.util.HexFormat;

@Service
public class PasswordResetService {

    private static final Duration TOKEN_VALIDITY =
            Duration.ofMinutes(30);

    private static final SecureRandom SECURE_RANDOM =
            new SecureRandom();

    private final AppUserRepository appUserRepository;
    private final PasswordResetTokenRepository tokenRepository;
    private final MailService mailService;
    private final PasswordEncoder passwordEncoder;

    public PasswordResetService(
            AppUserRepository appUserRepository,
            PasswordResetTokenRepository tokenRepository,
            MailService mailService,
            PasswordEncoder passwordEncoder
    ) {
        this.appUserRepository = appUserRepository;
        this.tokenRepository = tokenRepository;
        this.mailService = mailService;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public void forgotPassword(ForgotPasswordRequest request) {
        String normalizedEmail =
                request.email().trim().toLowerCase();

        appUserRepository.findByEmailIgnoreCase(normalizedEmail)
                .ifPresent(user -> createAndSendToken(normalizedEmail));
    }

    private void createAndSendToken(String email) {
        /*
         * Vorhandene Reset-Tokens für diese Adresse löschen.
         * Dadurch ist immer nur der neueste Link gültig.
         */
        tokenRepository.deleteByEmailIgnoreCase(email);

        String rawToken = generateSecureToken();
        String tokenHash = hashToken(rawToken);

        PasswordResetToken resetToken =
                new PasswordResetToken(
                        email,
                        tokenHash,
                        Instant.now().plus(TOKEN_VALIDITY)
                );

        tokenRepository.save(resetToken);

        mailService.sendPasswordResetMail(
                email,
                rawToken
        );
    }

    @Transactional
    public void resetPassword(ResetPasswordRequest request) {
        String tokenHash = hashToken(request.token());

        PasswordResetToken resetToken =
                tokenRepository
                        .findByTokenHashAndUsedFalse(tokenHash)
                        .orElseThrow(() ->
                                new IllegalArgumentException(
                                        "Das Reset-Token ist ungültig."
                                )
                        );

        if (resetToken.isExpired()) {
            resetToken.markAsUsed();

            throw new IllegalArgumentException(
                    "Das Reset-Token ist abgelaufen."
            );
        }

        AppUser user = appUserRepository
                .findByEmailIgnoreCase(resetToken.getEmail())
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Das Benutzerkonto wurde nicht gefunden."
                        )
                );

        /*
         * Diese Zeile eventuell an deine User-Entity anpassen.
         *
         * Mögliche Namen:
         * user.setPassword(...)
         * user.setPasswordHash(...)
         */
        user.setPasswordHash(
                passwordEncoder.encode(request.newPassword())
        );

        resetToken.markAsUsed();

        appUserRepository.save(user);
        tokenRepository.save(resetToken);
    }

    private String generateSecureToken() {
        byte[] tokenBytes = new byte[32];
        SECURE_RANDOM.nextBytes(tokenBytes);

        return Base64.getUrlEncoder()
                .withoutPadding()
                .encodeToString(tokenBytes);
    }

    private String hashToken(String rawToken) {
        try {
            MessageDigest digest =
                    MessageDigest.getInstance("SHA-256");

            byte[] hash = digest.digest(
                    rawToken.getBytes(StandardCharsets.UTF_8)
            );

            return HexFormat.of().formatHex(hash);
        } catch (NoSuchAlgorithmException exception) {
            throw new IllegalStateException(
                    "SHA-256 ist nicht verfügbar.",
                    exception
            );
        }
    }
}